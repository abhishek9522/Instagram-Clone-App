package com.instagram.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.instagram.datastore.UserPreferences
import com.instagram.repository.UserPreferenceSerializer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class UserPreferencesModule {
    companion object{
        private const val USER_PREFERENCES_NAME = "user_preferences"
        private const val DATA_STORE_FILE_NAME = "user_pref.pb"
    }

    @Provides
    @Singleton
    fun provideProtoDatastore(@ApplicationContext context: Context): DataStore<UserPreferences> {
        return DataStoreFactory.create(
            serializer = UserPreferenceSerializer as Serializer<UserPreferences>,
            produceFile = {context.dataStoreFile(DATA_STORE_FILE_NAME)},
            corruptionHandler = ReplaceFileCorruptionHandler(
                produceNewData = { UserPreferences.getDefaultInstance()}
            ),
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        )

    }
}