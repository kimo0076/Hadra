package com.whidpdonk.hadre.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.whidpdonk.hadre.data.local.HadreDatabase
import com.whidpdonk.hadre.data.local.dao.ConversationDao
import com.whidpdonk.hadre.data.local.dao.MessageDao
import com.whidpdonk.hadre.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore {
        val db = FirebaseFirestore.getInstance()
        val cacheSettings = PersistentCacheSettings.newBuilder()
            .setSizeBytes(100L * 1024 * 1024) // 100 MB
            .build()
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(cacheSettings)
            .build()
        db.firestoreSettings = settings
        return db
    }
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): HadreDatabase =
        Room.databaseBuilder(
            context,
            HadreDatabase::class.java,
            HadreDatabase.DATABASE_NAME
        )
        .fallbackToDestructiveMigration()
        .build()

    @Provides fun provideMessageDao(db: HadreDatabase): MessageDao = db.messageDao()
    @Provides fun provideConversationDao(db: HadreDatabase): ConversationDao = db.conversationDao()
    @Provides fun provideUserDao(db: HadreDatabase): UserDao = db.userDao()
}
