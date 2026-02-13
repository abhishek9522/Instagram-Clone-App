package com.instagram.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.DocumentSnapshot
import com.instagram.data.mapper.PostMapper.toPost
import com.instagram.domain.models.Post
import com.instagram.repository.PostRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val postRepository: PostRepository
) : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts = _posts.asStateFlow()

    private var lastDocument: DocumentSnapshot? = null
    private var loading = false

    init {
        loadFeed()
    }

    fun loadFeed() {
        if (loading) return
        loading = true

        viewModelScope.launch {
            postRepository
                .getPostsPaginated(
                    limit = 10,
                    lastDocumentSnapshot = lastDocument
                )
                .collect { result ->
                    result.onSuccess { pair ->
                        val newPosts = pair.first
                            .filterNotNull()
                            .map { it.toPost() }

                        lastDocument = pair.second
                        _posts.update { it + newPosts }
                        loading = false
                    }.onFailure {
                        loading = false
                    }
                }
        }
    }
}
