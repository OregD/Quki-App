package com.prototype001.app.data.di

import android.content.Context
import androidx.room.Room
import com.prototype001.app.data.local.AppDatabase
import com.prototype001.app.data.local.MIGRATION_2_3
import com.prototype001.app.data.local.MIGRATION_3_4
import com.prototype001.app.data.local.dao.*
import com.prototype001.app.data.remote.*
import com.prototype001.app.data.remote.mock.*
import com.prototype001.app.data.repository.*
import com.prototype001.app.domain.repository.*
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
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "prototype001_db"
        )
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }

    @Provides
    fun providePrototypeDao(database: AppDatabase): PrototypeDao {
        return database.prototypeDao()
    }

    @Provides
    fun provideBookKnowledgeDao(database: AppDatabase): BookKnowledgeDao {
        return database.bookKnowledgeDao()
    }

    @Provides
    fun provideQukiUserDao(database: AppDatabase): QukiUserDao {
        return database.qukiUserDao()
    }

    @Provides
    fun provideQukiQuizSessionDao(database: AppDatabase): QukiQuizSessionDao {
        return database.qukiQuizSessionDao()
    }

    @Provides
    fun provideQukiLearningProgressDao(database: AppDatabase): QukiLearningProgressDao {
        return database.qukiLearningProgressDao()
    }

    @Provides
    fun provideQukiAuthDao(database: AppDatabase): QukiAuthDao {
        return database.qukiAuthDao()
    }

    @Provides
    @Singleton
    fun providePrototypeRepository(dao: PrototypeDao): PrototypeRepository {
        return OfflinePrototypeRepository(dao)
    }

    @Provides
    @Singleton
    fun provideUserRepository(impl: LocalUserRepository): UserRepository = impl

    @Provides
    @Singleton
    fun provideChildProfileRepository(impl: LocalChildProfileRepository): ChildProfileRepository = impl

    @Provides
    @Singleton
    fun provideQuizRepository(impl: LocalQuizRepository): QuizRepository = impl

    @Provides
    @Singleton
    fun provideLearningProgressRepository(impl: LocalLearningProgressRepository): LearningProgressRepository = impl

    @Provides
    @Singleton
    fun provideGamificationRepository(impl: LocalGamificationRepository): GamificationRepository = impl

    @Provides
    @Singleton
    fun provideQuestionRepository(impl: LocalQuestionRepository): QuestionRepository = impl

    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides
    @Singleton
    fun provideRemoteUserDataSource(impl: MockRemoteUserDataSource): RemoteUserDataSource = impl

    @Provides
    @Singleton
    fun provideRemoteChildProfileDataSource(impl: MockRemoteChildProfileDataSource): RemoteChildProfileDataSource = impl

    @Provides
    @Singleton
    fun provideRemoteQuizDataSource(impl: MockRemoteQuizDataSource): RemoteQuizDataSource = impl

    @Provides
    @Singleton
    fun provideRemoteLearningProgressDataSource(impl: MockRemoteLearningProgressDataSource): RemoteLearningProgressDataSource = impl

    @Provides
    @Singleton
    fun provideRemoteGamificationDataSource(impl: MockRemoteGamificationDataSource): RemoteGamificationDataSource = impl

    @Provides
    @Singleton
    fun provideRemoteContentDataSource(impl: MockRemoteContentDataSource): RemoteContentDataSource = impl
}