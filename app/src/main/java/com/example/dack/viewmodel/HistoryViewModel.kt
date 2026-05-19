package com.example.dack.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope


import com.example.dack.model.ChatMessage
import com.example.dack.repository.Repository
import kotlinx.coroutines.launch

class HistoryViewModel(private val repository: Repository) : ViewModel() {
    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _deleteSuccess = MutableLiveData(false)
    val deleteSuccess: LiveData<Boolean> = _deleteSuccess

    fun loadMessages() {
        viewModelScope.launch {
            repository.getAllMessages().collect { list ->
                _messages.value = list
            }
        }
    }

    fun deleteMessage(message: ChatMessage) {
        viewModelScope.launch {
            repository.deleteMessage(message)
            loadMessages()
            _deleteSuccess.value = true
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            loadMessages()
            _deleteSuccess.value = true
        }
    }
}