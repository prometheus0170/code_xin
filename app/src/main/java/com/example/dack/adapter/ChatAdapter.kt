package com.example.dack.adapter

import android.content.ClipboardManager
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.dack.R
import com.example.dack.databinding.ItemChatAiBinding
import com.example.dack.databinding.ItemChatUserBinding
import com.example.dack.model.ChatMessage
import io.noties.markwon.Markwon

class ChatAdapter(
    private var messages: List<ChatMessage>,
    private val onAnswerClickListener: ((String) -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun getItemCount(): Int = messages.size * 2

    override fun getItemViewType(position: Int): Int = if (position % 2 == 0) 1 else 2

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == 1) {
            val binding = ItemChatUserBinding.inflate(inflater, parent, false)
            UserViewHolder(binding)
        } else {
            val binding = ItemChatAiBinding.inflate(inflater, parent, false)
            AIViewHolder(binding, onAnswerClickListener)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val msg = messages[position / 2]
        when (holder) {
            is UserViewHolder -> holder.bind(msg.question)
            is AIViewHolder -> holder.bind(msg.answer, holder.itemView.context)
        }
        holder.itemView.startAnimation(AnimationUtils.loadAnimation(holder.itemView.context, R.anim.chat_fade_in))
    }

    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }

    class UserViewHolder(private val binding: ItemChatUserBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(question: String) {
            binding.textUserMessage.text = question
        }
    }

    class AIViewHolder(
        private val binding: ItemChatAiBinding,
        private val clickListener: ((String) -> Unit)?
    ) : RecyclerView.ViewHolder(binding.root) {
        private var markwon: Markwon? = null

        fun bind(answer: String, context: Context) {
            if (markwon == null) {
                // Tạo Markwon với context – không cần plugin
                markwon = Markwon.create(context)
            }
            markwon?.setMarkdown(binding.textAiMessage, answer)

            binding.btnReadAnswer.setOnClickListener { clickListener?.invoke(answer) }
            binding.btnCopyAnswer.setOnClickListener {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = android.content.ClipData.newPlainText("AI Answer", answer)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Đã sao chép", Toast.LENGTH_SHORT).show()
            }
        }
    }
}