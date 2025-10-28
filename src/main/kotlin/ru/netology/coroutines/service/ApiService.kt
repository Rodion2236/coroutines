package ru.netology.coroutines.service

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import ru.netology.coroutines.dto.Author
import ru.netology.coroutines.dto.Comment
import ru.netology.coroutines.model.CommentWithAuthor
import ru.netology.coroutines.dto.Post
import ru.netology.coroutines.model.PostWithDetails
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

class ApiService private constructor() {
    private val gson = Gson()
    private val baseUrl = "http://127.0.0.1:9999"
    private val client = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor(::println).apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun getPostsAndAuthorsWithComments(): List<PostWithDetails> {
        val posts = getPosts()

        return withContext(Dispatchers.Default) {
            posts.map { post ->
                async {
                    val author = getAuthor(post.authorId)
                    val comments = getComments(post.id)
                    val commentsWithAuthors = comments.map { comment ->
                        async {
                            val commentAuthor = getAuthor(comment.authorId)
                            CommentWithAuthor(comment, commentAuthor)
                        }
                    }.awaitAll()

                    PostWithDetails(post, author, commentsWithAuthors, post.attachment)
                }
            }.awaitAll()
        }
    }

    private suspend fun getPosts(): List<Post> =
        makeRequest("$baseUrl/api/posts", object : TypeToken<List<Post>>() {})

    private suspend fun getComments(postId: Long): List<Comment> =
        makeRequest("$baseUrl/api/posts/$postId/comments", object : TypeToken<List<Comment>>() {})

    private suspend fun getAuthor(authorId: Long): Author =
        makeRequest("$baseUrl/api/authors/$authorId", object : TypeToken<Author>() {})

    private suspend fun <T> makeRequest(url: String, typeToken: TypeToken<T>): T =
        suspendCoroutine { resumeWith ->
            val request = Request.Builder().url(url).build()
            client.newCall(request).enqueue(object : Callback {
                override fun onResponse(call: Call, response: Response) {
                    if (response.isSuccessful) {
                        val body = response.body.string()
                        try {
                            val result = gson.fromJson<T>(body, typeToken.type)
                            resumeWith.resume(result)
                        } catch (e: Exception) {
                            resumeWith.resumeWithException(e)
                        }
                    } else {
                        response.close()
                        resumeWith.resumeWithException(RuntimeException("HTTP ${response.code}: ${response.message}"))
                    }
                }

                override fun onFailure(call: Call, e: IOException) {
                    resumeWith.resumeWithException(e)
                }
            })
        }

    companion object {
        val INSTANCE = ApiService()
    }
}