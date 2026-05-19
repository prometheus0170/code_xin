package com.example.dack.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.dack.R

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val question: String,
    val answer: String,
    val category: String,
    val timestamp: Long = System.currentTimeMillis()
)