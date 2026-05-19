package com.example.dack.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dack.model.ChatMessage

import com.example.dack.repository.Repository
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: Repository) : ViewModel() {
    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    fun sendQuestion(question: String, category: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val answer = repository.sendMessage(question, category)
                repository.saveMessage(question, answer, category)
                loadMessages()
            } catch (e: Exception) {
                _error.value = e.localizedMessage
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMessages() {
        viewModelScope.launch {
            repository.getAllMessages().collect { list ->
                _messages.value = list
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            loadMessages()
        }
    }
}