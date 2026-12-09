package com.example.yeddit.campus.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedUiState(
    val isLoading: Boolean = true,
    val announcement: FeedAnnouncement? = null,
    val posts: List<FeedPost> = emptyList(),
    val openCommentsFor: Set<String> = emptySet(),
    val errorMessage: String? = null
)

class FeedViewModel(
    private val repository: FeedRepository = DemoFeedRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val feed = repository.getFeed()
                _uiState.update {
                    it.copy(isLoading = false, announcement = feed.announcement, posts = feed.posts)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Akış yüklenemedi") }
            }
        }
    }

    // Like is applied right away and rolled back if the request fails
    fun toggleLike(postId: String) {
        val post = find(postId) ?: return
        val liked = !post.isLiked
        replace(post.copy(isLiked = liked, likeCount = post.likeCount + if (liked) 1 else -1))
        run(rollback = post) { repository.setLiked(postId, liked) }
    }

    fun toggleSave(postId: String) {
        val post = find(postId) ?: return
        replace(post.copy(isSaved = !post.isSaved))
        run(rollback = post) { repository.setSaved(postId, !post.isSaved) }
    }

    fun toggleCommentSave(postId: String, commentId: String) {
        val post = find(postId) ?: return
        val comment = post.comments.firstOrNull { it.id == commentId } ?: return
        val saved = !comment.isSaved
        replace(post.copy(comments = post.comments.map { if (it.id == commentId) it.copy(isSaved = saved) else it }))
        run(rollback = post) { repository.setCommentSaved(postId, commentId, saved) }
    }

    fun toggleComments(postId: String) {
        _uiState.update {
            val open = it.openCommentsFor
            it.copy(openCommentsFor = if (postId in open) open - postId else open + postId)
        }
    }

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        val post = find(postId) ?: return
        run(rollback = post) { repository.addComment(postId, text) }
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun find(postId: String) = _uiState.value.posts.firstOrNull { it.id == postId }

    private fun replace(post: FeedPost) {
        _uiState.update { s -> s.copy(posts = s.posts.map { if (it.id == post.id) post else it }) }
    }

    private fun run(rollback: FeedPost, action: suspend () -> FeedPost) {
        viewModelScope.launch {
            try {
                replace(action())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                replace(rollback)
                _uiState.update { it.copy(errorMessage = "İşlem tamamlanamadı") }
            }
        }
    }
}
