package com.commu.mobile.di

import com.commu.mobile.data.datastore.UserStore
import com.commu.mobile.data.db.dao.CallDao
import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.db.dao.MessageDao
import com.commu.mobile.data.db.dao.UserDao
import com.commu.mobile.data.network.CallApi
import com.commu.mobile.data.network.ChatApi
import com.commu.mobile.data.network.MessageApi
import com.commu.mobile.data.network.UserApi
import com.commu.mobile.data.repository.call.CallRepoImpl
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.chat.ChatRepoImpl
import com.commu.mobile.data.repository.chat.ChatRepository
import com.commu.mobile.data.repository.chat.MessageRepoImpl
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.data.repository.user.UserRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Singleton
    @Provides
    fun provideMainRepo(
        chatApi: ChatApi,
        chatDao: ChatDao
    ): ChatRepository {
        return ChatRepoImpl(chatApi, chatDao)
    }

    @Singleton
    @Provides
    fun provideCallRepo(
        callDao: CallDao,
        callApi: CallApi
    ): CallRepository {
        return CallRepoImpl(callDao,callApi)
    }

    @Singleton
    @Provides
    fun provideMessageRepo(messageApi: MessageApi, messageDao: MessageDao, chatDao: ChatDao): MessageRepository {
        return MessageRepoImpl(messageApi, messageDao, chatDao)
    }

    @Singleton
    @Provides
    fun provideUserRepo(userApi: UserApi, userDao: UserDao, userStore: UserStore): UserRepository {
        return UserRepositoryImpl(userStore, userApi, userDao)
    }
}
