package ru.netology.coroutines.model

import ru.netology.coroutines.dto.Attachment
import ru.netology.coroutines.dto.Author
import ru.netology.coroutines.dto.Comment
import ru.netology.coroutines.dto.Post

data class PostWithDetails(
    val post: Post,
    val author: Author,
    val comments: List<CommentWithAuthor>,
    val attachment: Attachment? = null,
)

data class CommentWithAuthor(
    val comment: Comment,
    val author: Author,
)