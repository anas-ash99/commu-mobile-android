package com.commu.mobile.di

import android.content.Context
import androidx.room.Room
import com.commu.mobile.data.Constants.HOST
import com.commu.mobile.data.data_store.UserStore
import com.commu.mobile.data.db.AppDatabase
import com.commu.mobile.data.db.dao.CallDao
import com.commu.mobile.data.db.dao.ChatDao
import com.commu.mobile.data.db.dao.MessageDao
import com.commu.mobile.data.db.dao.UserDao
import com.commu.mobile.data.network.CallApi
import com.commu.mobile.data.network.ChatApi
import com.commu.mobile.data.network.MessageApi
import com.commu.mobile.data.network.UserApi
import com.commu.mobile.data.network.WebSocketClient
import com.commu.mobile.data.repository.call.CallRepoImpl
import com.commu.mobile.data.repository.call.CallRepository
import com.commu.mobile.data.repository.chat.ChatRepoImpl
import com.commu.mobile.data.repository.chat.ChatRepository
import com.commu.mobile.data.repository.chat.MessageRepoImpl
import com.commu.mobile.data.repository.chat.MessageRepository
import com.commu.mobile.data.repository.user.UserRepository
import com.commu.mobile.data.repository.user.UserRepositoryImpl
import com.commu.mobile.utils.SharedPreferencesHelper
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun provideRetrofit(): Retrofit {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS) // Increase connect timeout
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
        val baseUrlLocalRealDevice = "http://$HOST"
        return Retrofit.Builder()
            .baseUrl(baseUrlLocalRealDevice)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()
    }

    @Provides
    @Singleton
    fun provideWsClient(): OkHttpClient{
        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS) // Time to wait for initial connection
            .readTimeout(0, TimeUnit.MILLISECONDS) // 0 means no timeout (crucial for WebSockets!)
            .build()
    }

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "app_database"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideChatDao(database: AppDatabase): ChatDao {
        return database.chatDao()
    }
    @Provides
    fun provideCallDao(database: AppDatabase): CallDao {
        return database.callDao()
    }

    @Provides
    fun provideMessageDao(database: AppDatabase): MessageDao {
        return database.messageDao()
    }

    @Provides
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao()
    }

    @Singleton
    @Provides
    fun provideChatApi(retrofit: Retrofit): ChatApi {
        return retrofit.create(ChatApi::class.java)
    }

    @Singleton
    @Provides
    fun provideCallApi(retrofit: Retrofit): CallApi {
        return retrofit.create(CallApi::class.java)
    }

    @Singleton
    @Provides
    fun provideMessageApi(retrofit: Retrofit): MessageApi {
        return retrofit.create(MessageApi::class.java)
    }

    @Singleton
    @Provides
    fun provideUserApi(retrofit: Retrofit): UserApi {
        return retrofit.create(UserApi::class.java)
    }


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

    @Singleton
    @Provides
    fun provideSharedPreferencesHelper(@ApplicationContext context: Context): SharedPreferencesHelper {
        return SharedPreferencesHelper(context);
    }


}

