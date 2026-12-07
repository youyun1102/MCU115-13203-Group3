package com.example.finaltext.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.finaltext.data.ChatRoom
import com.example.finaltext.databinding.ItemChatRoomBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatRoomAdapter(
    private var rooms: List<ChatRoom>,
    private val currentUserEmail: String,
    private val onItemClick: (ChatRoom) -> Unit
) : RecyclerView.Adapter<ChatRoomAdapter.ChatRoomViewHolder>() {

    class ChatRoomViewHolder(val binding: ItemChatRoomBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatRoomViewHolder {
        val binding = ItemChatRoomBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ChatRoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChatRoomViewHolder, position: Int) {
        val room = rooms[position]
        val isBuyer = room.buyerEmail.trim().lowercase() == currentUserEmail.trim().lowercase()
        val tag = if (isBuyer) "[詢問賣家]" else "[買家詢問]"
        val opponentEmail = if (isBuyer) room.sellerEmail else room.buyerEmail
        val opponentName = opponentEmail.substringBefore("@")

        holder.binding.tvRoomTitle.text = "$tag ${room.bookTitle} ($opponentName)"
        holder.binding.tvRoomLastMsg.text = room.lastMessage.ifEmpty { "點擊開始對話..." }

        if (room.lastTimestamp > 0) {
            val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
            holder.binding.tvRoomTime.text = sdf.format(Date(room.lastTimestamp))
        } else {
            holder.binding.tvRoomTime.text = ""
        }

        holder.itemView.setOnClickListener {
            onItemClick(room)
        }
    }

    override fun getItemCount(): Int = rooms.size

    fun updateRooms(newRooms: List<ChatRoom>) {
        rooms = newRooms
        notifyDataSetChanged()
    }
}