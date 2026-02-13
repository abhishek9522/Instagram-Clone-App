package com.instagram.data.mapper

import com.google.firebase.auth.FirebaseUser
import com.instagram.data.model.UserDto
import com.instagram.domain.models.User
import java.time.ZoneId

object UserMapper {

    fun UserDto.toDomainUser(): User {
        return User(
            name = name,
            username = username,
            userId = id,
            posts = posts,
            friends = friends,
            bio = bio,
            profilePic = profilePic,
            email = email,
            createdAt = createdAt
                ?.toDate()
                ?.toInstant()
                ?.atZone(ZoneId.systemDefault())
                ?.toLocalDateTime()
        )
    }

    fun FirebaseUser.toDomainUser(): User {
        return User(
            userId = uid,
            email = email ?: ""
        )
    }

    fun User.toUserDto(): UserDto {
        return UserDto(
            name = name,
            username = username,
            posts = posts,
            friends = friends,
            bio = bio,
            profilePic = profilePic,
            email = email
        )
    }
}
