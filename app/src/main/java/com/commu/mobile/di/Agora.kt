package com.commu.mobile.di

import android.content.Context
import com.commu.mobile.data.reposotiry.AgoraRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object Agora {

    @Singleton
    @Provides
    fun provideSAgoraRepo(@ApplicationContext context: Context): AgoraRepository {
        return AgoraRepository(context)
    }
}