package com.example.finaltext.data

data class ChatMessage(
    val id: String,
    val senderId: String,
    val receiverId: String,
    val bookId: String,
    val messageText: String,
    val timestamp: String,
    val isFromMe: Boolean
)
