package com.example.finaltext.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object BookRepository {
    var currentUser: User = User(
        studentId = "銘傳40036",
        email = "s1110036@mcu.edu.tw",
        name = "銘傳40036",
        focusTimeMinutes = 75,
        listedCount = 3,
        favoriteCount = 1
    )

    private val booksList = mutableListOf(
        Book(
            id = "1",
            title = "Database System Concepts",
            author = "Silberschatz / Korth",
            price = 450,
            department = "資訊工程學系",
            condition = "九成新",
            description = "中原副頁未劃記，重現經典概念與對應問題，奧斯蒙教學團隊，獨家讀者刷題資訊。",
            sellerId = "銘傳40036",
            sellerEmail = "s1110036@mcu.edu.tw",
            isFavorite = true,
            isMine = true
        ),
        Book(
            id = "2",
            title = "Data Structures and Algorithms",
            author = "Mark Allen Weiss",
            price = 500,
            department = "資訊工程學系",
            condition = "八成新",
            description = "封面略有折痕，內頁少量重點劃記，適合資工系必修課程。",
            sellerId = "銘傳40037",
            sellerEmail = "s1110037@mcu.edu.tw",
            isFavorite = false,
            isMine = false
        ),
        Book(
            id = "3",
            title = "Object-Oriented Java Programming",
            author = "Deitel & Deitel",
            price = 380,
            department = "資訊管理學系",
            condition = "近全新",
            description = "無筆跡無折頁，幾乎全新，附範例光盤與線上解答資源。",
            sellerId = "銘傳40038",
            sellerEmail = "s1110038@mcu.edu.tw",
            isFavorite = false,
            isMine = false
        ),
        Book(
            id = "4",
            title = "Computer Networks: A Top-Down Approach",
            author = "Kurose & Ross",
            price = 420,
            department = "資訊工程學系",
            condition = "九成新",
            description = "經典電腦網路教科書，內頁乾淨，印刷清晰。",
            sellerId = "銘傳40039",
            sellerEmail = "s1110039@mcu.edu.tw",
            isFavorite = false,
            isMine = false
        ),
        Book(
            id = "5",
            title = "Financial Accounting Basics",
            author = "Weygandt / Kimmel",
            price = 350,
            department = "企業管理學系",
            condition = "七成新",
            description = "企管系必修，課本有部分隨堂練習做題記錄。",
            sellerId = "銘傳40040",
            sellerEmail = "s1110040@mcu.edu.tw",
            isFavorite = false,
            isMine = false
        )
    )

    private val chatMessagesMap = mutableMapOf<String, MutableList<ChatMessage>>()

    init {
        // Initial mock message for Database System Concepts
        chatMessagesMap["1"] = mutableListOf(
            ChatMessage(
                id = "m1",
                senderId = "銘傳40036",
                receiverId = "buyer",
                bookId = "1",
                messageText = "請問這本書還在嗎？",
                timestamp = System.currentTimeMillis() - 120000, // 2 mins ago
                isFromMe = false
            ),
            ChatMessage(
                id = "m2",
                senderId = "buyer",
                receiverId = "銘傳40036",
                bookId = "1",
                messageText = "在的，約明天面交嗎？",
                timestamp = System.currentTimeMillis(),
                isFromMe = true
            )
        )
    }

    fun getAllBooks(): List<Book> = booksList.toList()

    fun getBookById(id: String): Book? = booksList.find { it.id == id }

    fun addBook(book: Book) {
        booksList.add(0, book)
        if (book.isMine) {
            currentUser.listedCount++
        }
    }

    fun deleteBook(id: String) {
        booksList.removeAll { it.id == id }
    }

    fun removeBook(id: String) {
        val b = getBookById(id)
        if (b != null && b.isMine) {
            currentUser.listedCount = (currentUser.listedCount - 1).coerceAtLeast(0)
        }
        booksList.removeAll { it.id == id }
    }

    fun toggleFavorite(id: String): Boolean {
        val book = getBookById(id) ?: return false
        book.isFavorite = !book.isFavorite
        val favCount = booksList.count { it.isFavorite }
        currentUser.favoriteCount = favCount
        return book.isFavorite
    }

    fun getChatMessages(bookId: String): List<ChatMessage> {
        return chatMessagesMap[bookId] ?: emptyList()
    }

    fun addChatMessage(bookId: String, text: String, isFromMe: Boolean): ChatMessage {
        val list = chatMessagesMap.getOrPut(bookId) { mutableListOf() }
        val msg = ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderId = if (isFromMe) currentUser.studentId else "賣家",
            receiverId = if (isFromMe) "賣家" else currentUser.studentId,
            bookId = bookId,
            messageText = text,
            timestamp = System.currentTimeMillis(),
            isFromMe = isFromMe
        )
        list.add(msg)
        return msg
    }

    fun addFocusMinutes(minutes: Int) {
        currentUser.focusTimeMinutes += minutes
    }
}
