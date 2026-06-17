package com.example.dack.repository

import android.content.Context
import com.example.dack.database.ChatDatabase
import com.example.dack.model.ChatMessage
import com.google.ai.client.generativeai.GenerativeModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class Repository(context: Context) {
    private val dao = ChatDatabase.getDatabase(context).chatMessageDao()
    private val generativeModel = GenerativeModel(
        modelName = "gemini-3.5-flash",
        apiKey = "AQ.Ab8RN6JWX2cpYYxSLYjGbs9aTSHO7mql3iodqseI0W5F3D5jCA"
    )

    suspend fun sendMessage(question: String, category: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val prompt = "Bạn là một gia sư AI,là thầy. Hãy trả lời câu hỏi sau thuộc chủ đề $category. Câu hỏi: $question"
                val response = generativeModel.generateContent(prompt)
                response.text ?: "Xin lỗi, tôi chưa có câu trả lời."
            } catch (e: Exception) {
                "Lỗi: ${e.localizedMessage}"
            }
        }
    }

    suspend fun saveMessage(question: String, answer: String, category: String) {
        dao.insert(ChatMessage(question = question, answer = answer, category = category))
    }

    fun getAllMessages(): Flow<List<ChatMessage>> = dao.getAllMessages()

    suspend fun clearHistory() {
        dao.deleteAll()
    }

    suspend fun deleteMessage(message: ChatMessage) {
        dao.delete(message)
    }
}