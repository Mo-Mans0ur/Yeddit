package com.example.yeddit.ui.feed

import com.example.yeddit.data.model.*

data class FeedUiState(
    val posts: List<Post> = emptyList(),
    val selectedCategory: Category = Category.ALL,
    val commentsByPostId: Map<String, List<Comment>> = emptyMap(),
    val search: String = ""
) {
    val visiblePosts: List<Post>
        get() = posts.filter { post ->
            (selectedCategory == Category.ALL || post.category == selectedCategory) &&
                    (search.isBlank() || listOf(
                        post.title,
                        post.content,
                        post.author.displayName,
                        post.category.displayName,
                        post.tags.joinToString(" ")
                    ).any { it.contains(search.trim().removePrefix("#"), ignoreCase = true) })
        }
}
