package com.example.finaltext.data

data class ChatMessage(
    var id: String = "",
    var senderEmail: String = "",
    var senderId: String = "",
    var receiverId: String = "",
    var bookId: String = "",
    var messageText: String = "",
    var text: String = "",
    var timestamp: Long = 0L,
    var isFromMe: Boolean = false
)