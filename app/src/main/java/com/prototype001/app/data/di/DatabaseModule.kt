package com.prototype001.app.data.di

import android.content.Context
import androidx.room.Room
import com.prototype001.app.data.local.AppDatabase
import com.prototype001.app.data.local.dao.PrototypeDao
import com.prototype001.app.data.repository.OfflinePrototypeRepository
import com.prototype001.app.domain.repository.PrototypeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.prototype001.app.data.local.dao.BookKnowledgeDao

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "prototype001_db"
        ).build()
    }

    @Provides
    fun providePrototypeDao(database: AppDatabase): PrototypeDao {
        return database.prototypeDao()
    }

    @Provides
    fun provideBookKnowledgeDao(database: AppDatabase): BookKnowledgeDao {
        return database.bookKnowledgeDao()
    }

    @Singleton
    fun providePrototypeRepository(dao: PrototypeDao): PrototypeRepository {
        return OfflinePrototypeRepository(dao)
    }
}