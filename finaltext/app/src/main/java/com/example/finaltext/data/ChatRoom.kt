package com.example.finaltext.data

data class ChatRoom(
    var roomId: String = "",
    var bookId: String = "",
    var bookTitle: String = "",
    var bookPrice: Int = 0,
    var buyerEmail: String = "",
    var sellerEmail: String = "",
    var buyerId: String = "",
    var sellerId: String = "",
    var lastMessage: String = "",
    var lastTimestamp: Long = 0L
)