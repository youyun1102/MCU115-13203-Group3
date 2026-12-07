package com.example.finaltext.ui.adapter

import android.graphics.Color
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.finaltext.R
import com.example.finaltext.data.ChatMessage
import com.example.finaltext.databinding.ItemChatMessageBinding

class ChatAdapter(
    private var messages: List<ChatMessage>
) : RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    class ChatViewHolder(val binding: ItemChatMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val binding = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val msg = messages[position]
        holder.binding.tvMessageText.text = msg.messageText
        val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        holder.binding.tvTimestamp.text = sdf.format(java.util.Date(msg.timestamp))

        val layoutParams = holder.binding.bubbleLayout.layoutParams as LinearLayout.LayoutParams
        if (msg.isFromMe) {
            holder.binding.msgContainer.gravity = Gravity.END
            holder.binding.bubbleLayout.setBackgroundResource(R.drawable.bg_chat_sent)
            holder.binding.tvMessageText.setTextColor(Color.WHITE)
            holder.binding.tvTimestamp.setTextColor(Color.parseColor("#E0E0E0"))
        } else {
            holder.binding.msgContainer.gravity = Gravity.START
            holder.binding.bubbleLayout.setBackgroundResource(R.drawable.bg_chat_recv)
            holder.binding.tvMessageText.setTextColor(Color.parseColor("#1A1D1E"))
            holder.binding.tvTimestamp.setTextColor(Color.parseColor("#757575"))
        }
        holder.binding.bubbleLayout.layoutParams = layoutParams
    }

    override fun getItemCount(): Int = messages.size

    fun updateMessages(newMessages: List<ChatMessage>) {
        messages = newMessages
        notifyDataSetChanged()
    }
}
