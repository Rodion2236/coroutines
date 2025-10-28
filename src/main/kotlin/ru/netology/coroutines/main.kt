package ru.netology.coroutines

import kotlinx.coroutines.runBlocking
import ru.netology.coroutines.model.PostWithDetails
import ru.netology.coroutines.service.ApiService

fun main() = runBlocking {
    try {
        val apiService = ApiService.INSTANCE
        val postsWithDetails: List<PostWithDetails> = apiService.getPostsAndAuthorsWithComments()

        for (item in postsWithDetails) {
            println("Post(id=${item.post.id}, author=${item.author.name})")
            println("  Content: ${item.post.content}")
            println("  Comments:")
            for (comment in item.comments) {
                println("    - ${comment.author.name}: ${comment.comment.content}")
            }
            println("----------------------------------")
        }
    } catch (e: Exception) {
        println("Ошибка: ${e.message}")
        e.printStackTrace()
    }
}