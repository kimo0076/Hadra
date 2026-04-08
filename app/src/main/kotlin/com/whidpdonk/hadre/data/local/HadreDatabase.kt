package com.whidpdonk.hadre.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.whidpdonk.hadre.data.local.dao.ConversationDao
import com.whidpdonk.hadre.data.local.dao.MessageDao
import com.whidpdonk.hadre.data.local.dao.UserDao
import com.whidpdonk.hadre.data.local.entity.ConversationEntity
import com.whidpdonk.hadre.data.local.entity.MessageEntity
import com.whidpdonk.hadre.data.local.entity.UserEntity

@Database(
    entities = [
        MessageEntity::class,
        ConversationEntity::class,
        UserEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class HadreDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun conversationDao(): ConversationDao
    abstract fun userDao(): UserDao

    companion object {
        const val DATABASE_NAME = "hadre_cache.db"
    }
}
