package com.instagram.data.mapper

import com.instagram.data.model.PostDto
import com.instagram.domain.models.Post
import com.instagram.presentation.components.posts.Media
import com.instagram.presentation.components.posts.MediaType
import java.time.ZoneId

object PostMapper {
    fun PostDto.toPost(): Post {
        return Post(
            id = this.id,
            username = this.username,
            userId = this.userId,
            profilePic = this.profilePic,
            caption = this.caption,
            media = this.media.map { it -> it.toMedia() },
            likesCount = this.likesCount,
            commentsCount = this.commentsCount,
            createdAt = this.createdAt?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())
                ?.toLocalDateTime()
        )
    }


    fun PostDto.MediaDto.toMedia(): Media {
        return Media(
            id = this.id.toIntOrNull() ?: 0,
            url = this.url,
            type = MediaType.Companion.fromType(this.type) ?: MediaType.IMAGE
        )
    }
}