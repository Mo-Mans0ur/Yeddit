package com.example.yeddit.data.repository
import com.example.yeddit.data.model.*
import java.util.UUID
class InMemoryCommentRepository : CommentRepository {
    private val comments = mutableListOf(
        Comment("c1", "p1", User("u2", "Ece"), "Ben genelde ikinci katta çalışıyorum.", "10 dk."),
        Comment("c2", "p1", User("u3", "Zeynep Kaya"), "Priz olan masalar sabah daha boş oluyor.", "5 dk.", savedByMe = true),
        Comment("c3", "p2", User("u1", "Ahmet Faruk Aydın"), "Çok güzel bir fotoğraf!", "30 dk.")
    )
    override fun getComments(postId: String) = comments.filter { it.postId == postId }
    override fun addComment(postId: String, author: User, content: String) {
        if (content.isNotBlank()) comments.add(Comment(UUID.randomUUID().toString(), postId, author, content.trim(), "Şimdi"))
    }
    override fun toggleSave(commentId: String) {
        val i = comments.indexOfFirst { it.id == commentId }
        if (i >= 0) comments[i] = comments[i].copy(savedByMe = !comments[i].savedByMe)
    }
}
