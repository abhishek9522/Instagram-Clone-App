package com.instagram.data.repository

import com.instagram.data.UserDatastoreRepository
import com.instagram.data.mapper.PostMapper.toPost
import com.instagram.data.mapper.UserMapper.toDomainUser
import com.instagram.data.mapper.UserMapper.toUserDto
import com.instagram.data.model.PostDto
import com.instagram.data.remote.IPostService
import com.instagram.data.remote.IUserService
import com.instagram.domain.models.Post
import com.instagram.domain.models.User
import com.instagram.domain.repository.IUserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.collections.map
import kotlin.map

@Singleton
class UserRepository @Inject constructor(
    private val userService: IUserService,
    private val postService: IPostService,
    private val userDatastoreRepository: UserDatastoreRepository
) : IUserRepository {

    private val _user = MutableStateFlow(User())
    private val _posts = MutableStateFlow<List<Post?>>(emptyList())
    val user = _user.asStateFlow()
    val posts = _posts.asStateFlow()

    override suspend fun observeUserById(uid: String): Flow<Result<User?>> {
        val userFlow = userService.observeUser(uid)
        return userFlow.map { result ->
            result.map { userDto ->
                userDto?.toDomainUser()
            }.onSuccess { user ->
                if (user != null) {
                    _user.value = user
                }
            }
        }
    }

    override suspend fun getUserById(uid: String): Result<User?> {
        return userService.getUserByUid(uid).map {
            it?.toDomainUser()
        }.onSuccess { user ->
            if (user != null) {
                _user.value = user
                userDatastoreRepository.saveUser(
                    user.userId, user.name, user.username,
                    user.profilePic
                )
            }
        }.onFailure {
            Timber.e(it.localizedMessage)
        }
    }

    override suspend fun createUser(uid: String, user: User): Result<Unit> {
        return runCatching {
            userService.createNewUser(uid, user.toUserDto())
        }
    }


    override suspend fun createPost(
        urls: List<String>,
        typeString: String,
        captionString: String,
    ): Result<Unit> {
        return runCatching {
            val mediaList = toPostMediaDto(urls, typeString)
            val postDto = PostDto(
                username = _user.value.username,
                userId = _user.value.userId,
                profilePic = _user.value.profilePic,
                caption = captionString,
                media = mediaList,
            )
            postService.createPost(postDto).onSuccess {
                _user.update { it.copy(posts = it.posts + 1) }
            }
        }
    }

    override suspend fun getUserPosts(userId: String): Result<List<Post?>> {
        return postService.getPosts(userId).map { it ->
            it.map { dto ->
                dto?.toPost()
            }
        }.onSuccess { posts ->
            _posts.update{posts}
        }.onFailure {
            Timber.e(it.localizedMessage)
        }

    }

    override fun clearUser() {
        _user.value = User()
    }


    fun toPostMediaDto(list: List<String>, type: String): List<PostDto.MediaDto> {
        return list.mapIndexed { index, url ->
            PostDto.MediaDto(index.toString(), url, type)
        }
    }
}
