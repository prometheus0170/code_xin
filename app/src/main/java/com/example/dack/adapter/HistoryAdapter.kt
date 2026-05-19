package com.example.dack.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dack.databinding.ItemHistoryBinding
import com.example.dack.model.ChatMessage

class HistoryAdapter(private var messages: List<ChatMessage>) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HistoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        holder.bind(messages[position])
    }

    override fun getItemCount(): Int = messages.size

    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    fun getCurrentList(): List<ChatMessage> = messages

    inner class HistoryViewHolder(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(msg: ChatMessage) {
            binding.textQuestion.text = msg.question
            binding.textAnswerPreview.text = msg.answer.take(100) + "..."
            binding.textCategory.text = msg.category
            binding.textTimestamp.text = android.text.format.DateFormat.format("dd/MM/yyyy HH:mm", msg.timestamp)
        }
    }
}