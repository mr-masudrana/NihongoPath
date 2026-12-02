package com.nihongo.jlpt.di

import android.content.Context
import androidx.room.Room
import com.nihongo.jlpt.data.db.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // No fallbackToDestructiveMigration on purpose: it would wipe the learner's progress.
    // Write a Migration whenever the schema version changes.
    @Provides @Singleton
    fun provideDb(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, AppDatabase.NAME).build()

    @Provides fun lessonDao(db: AppDatabase): LessonDao = db.lessonDao()
    @Provides fun vocabDao(db: AppDatabase): VocabDao = db.vocabDao()
    @Provides fun grammarDao(db: AppDatabase): GrammarDao = db.grammarDao()
    @Provides fun kanjiDao(db: AppDatabase): KanjiDao = db.kanjiDao()
    @Provides fun progressDao(db: AppDatabase): ProgressDao = db.progressDao()
    @Provides fun srsDao(db: AppDatabase): SrsDao = db.srsDao()
}
