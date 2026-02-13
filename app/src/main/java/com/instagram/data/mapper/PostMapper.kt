package com.instagram.data.mapper

import com.instagram.data.model.PostDto
import com.instagram.domain.models.Post
import com.instagram.presentation.components.posts.Media
import com.instagram.presentation.components.posts.MediaType
import java.time.ZoneId

object PostMapper {

    fun PostDto.toPost(): Post {
        return Post(
            id = id,
            username = username,
            userId = userId,
            profilePic = profilePic,
            caption = caption,
            media = media.map { it.toMedia() },
            likesCount = likesCount,
            commentsCount = commentsCount,
            createdAt = createdAt
                ?.toDate()
                ?.toInstant()
                ?.atZone(ZoneId.systemDefault())
                ?.toLocalDateTime()
        )
    }

    fun PostDto.MediaDto.toMedia(): Media {
        return Media(
            id = id.hashCode(),   // ✅ safe & stable for UI
            url = url,
            type = MediaType.fromType(type) ?: MediaType.IMAGE
        )
    }
}
