package com.devsstream.cafpos.core.database

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CafPosDatabase =
        Room.databaseBuilder(
            context,
            CafPosDatabase::class.java,
            "cafpos.db"
        ).build()

    @Provides
    @Singleton
    fun provideCafPosDao(db: CafPosDatabase): CafPosDao = db.cafPosDao()
}
