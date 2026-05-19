package com.example.dack.database
import com.example.dack.R

import android.content.Context
import androidx.room.Database
import androidx.room.RoomDatabase
// Nếu bạn có dùng TypeConverters
import androidx.room.TypeConverters
import com.example.dack.model.ChatMessage
import androidx.room.Room
import com.example.dack.database.ChatMessageDao

@Database(entities = [ChatMessage::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        @Volatile
        private var INSTANCE: ChatDatabase? = null

        fun getDatabase(context: Context): ChatDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ChatDatabase::class.java,
                    "chat_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}