package com.instagram.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.instagram.data.UserDatastoreRepository
import com.instagram.data.remote.IAuthService
import com.instagram.data.remote.IFriendRequestService
import com.instagram.data.remote.IPostService
import com.instagram.data.remote.IUserService
import com.instagram.data.remote.firebase.AuthService
import com.instagram.data.remote.firebase.FriendRequestService
import com.instagram.data.remote.firebase.PostService
import com.instagram.data.remote.firebase.UserService
import com.instagram.data.repository.AuthRepository
import com.instagram.data.repository.UserRepository
import com.instagram.domain.repository.IAuthRepository
import com.instagram.domain.repository.IUserRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAuthService(firebaseAuth: FirebaseAuth): IAuthService {
        return AuthService(firebaseAuth)
    }

    @Provides
    @Singleton
    fun provideUserService(firestore: FirebaseFirestore): IUserService {
        return UserService(firestore)
    }

    @Provides
    @Singleton
    fun provideFriendRequestService(firestore: FirebaseFirestore): IFriendRequestService {
        return FriendRequestService(firestore)
    }

    @Provides
    @Singleton
    fun providePostService(firestore: FirebaseFirestore): IPostService {
        return PostService(firestore)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(authService: IAuthService): IAuthRepository {
        return AuthRepository(authService)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        userService: IUserService,
        userDatastoreRepository: UserDatastoreRepository,
        postService: IPostService
    ): IUserRepository {
        return UserRepository(userService, postService, userDatastoreRepository)
    }


}