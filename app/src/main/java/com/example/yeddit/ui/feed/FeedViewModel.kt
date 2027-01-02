package com.example.yeddit.ui.feed
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.yeddit.data.model.*
import com.example.yeddit.data.repository.*
import java.util.UUID
// A post that is not shared yet
data class PostDraft(
    val content: String = "",
    val tags: List<String> = emptyList(),
    val commentsEnabled: Boolean = true,
    val category: Category = Category.GENERAL,
    val imageUri: String? = null
)
class FeedViewModel : ViewModel() {
    private val postRepository = DemoRepositories.posts
    private val commentRepository = DemoRepositories.comments
    val currentUser get() = DemoRepositories.currentUser
    var uiState by mutableStateOf(FeedUiState())
        private set
    init { refreshData() }
    // Kept here so an unfinished post is still there after leaving the page
    var draft by mutableStateOf(PostDraft())
    fun selectCategory(category: Category) { uiState = uiState.copy(selectedCategory = category) }
    fun search(query: String) { uiState = uiState.copy(search = query) }
    fun toggleLike(postId: String) { postRepository.toggleLike(postId); refreshData() }
    fun toggleSave(postId: String) { postRepository.toggleSave(postId); refreshData() }
    fun toggleCommentSave(commentId: String) { commentRepository.toggleSave(commentId); refreshData() }
    fun getLikers(postId: String): Set<String> = postRepository.getLikers(postId)
    fun toggleCommentLike(commentId: String) { commentRepository.toggleLike(commentId); refreshData() }
    fun deleteComment(commentId: String) { commentRepository.deleteComment(commentId); refreshData() }
    fun reportPost(postId: String) { postRepository.reportPost(postId); refreshData() }
    fun deletePost(postId: String) { postRepository.deletePost(postId); refreshData() }
    fun isMine(author: User) = author.id == currentUser.id
    fun addComment(postId: String, content: String, imageUri: String? = null, parentId: String? = null) {
        if ((content.isBlank() && imageUri == null) || content.length > 500 || uiState.posts.none { it.id == postId && it.commentsEnabled }) return
        commentRepository.addComment(postId, currentUser, content, imageUri, parentId)
        refreshData()
    }
    fun createPost(content: String, tags: List<String>, category: Category, commentsEnabled: Boolean, imageUri: String?): Boolean {
        if ((content.isBlank() && imageUri == null) || content.length > 2000) return false
        postRepository.addPost(Post(UUID.randomUUID().toString(), currentUser, "", content.trim(),
            if (category == Category.ALL) Category.GENERAL else category, "Şimdi", tags = tags.map { it.trim().removePrefix("#") }.filter { it.isNotBlank() }.distinct().take(3), commentsEnabled = commentsEnabled, imageUri = imageUri, authorSubtitle = "Kişisel hesabım"))
        draft = PostDraft()
        uiState = uiState.copy(selectedCategory = Category.ALL, search = "")
        refreshData()
        return true
    }
    private fun withCurrentName(author: User): User =
        DemoRepositories.social.accountName(author.id)?.let { author.copy(displayName = it) } ?: author
    fun refreshData() {
        // Posts and comments show the current name of their author
        val posts = postRepository.getPosts().map { it.copy(author = withCurrentName(it.author)) }
        val comments = posts.associate { it.id to commentRepository.getComments(it.id).map { c -> c.copy(author = withCurrentName(c.author)) } }
        uiState = uiState.copy(posts = posts.map { it.copy(commentCount = comments[it.id].orEmpty().size) }, commentsByPostId = comments)
    }
}
