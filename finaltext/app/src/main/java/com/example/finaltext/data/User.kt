package com.example.finaltext.data

data class User(
    val studentId: String,
    val email: String,
    val name: String,
    var focusTimeMinutes: Int = 75,
    var listedCount: Int = 3,
    var favoriteCount: Int = 5
)
