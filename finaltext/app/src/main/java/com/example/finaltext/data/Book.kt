package com.example.finaltext.data

data class Book(
    val id: String = "",
    val title: String = "",
    val author: String = "",
    val price: Int = 0,
    val department: String = "",
    val condition: String = "",
    val description: String = "",
    val sellerId: String = "",
    val sellerEmail: String = "",
    val sellerName: String = "",
    var isFavorite: Boolean = false,
    val isMine: Boolean = false
)