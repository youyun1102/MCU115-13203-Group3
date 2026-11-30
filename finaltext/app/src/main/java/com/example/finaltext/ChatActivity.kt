package com.example.finaltext

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityChatBinding
import com.example.finaltext.ui.adapter.ChatAdapter

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var adapter: ChatAdapter
    private var bookId: String = "1"
    private var sellerId: String = "銘傳40036"
    private var bookTitle: String = "Database System Concepts"
    private var bookPrice: Int = 450

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        bookId = intent.getStringExtra("BOOK_ID") ?: "1"
        sellerId = intent.getStringExtra("SELLER_ID") ?: "銘傳40036"
        bookTitle = intent.getStringExtra("BOOK_TITLE") ?: "Database System Concepts"
        bookPrice = intent.getIntExtra("PRICE", 450)

        setupUI()
        setupRecyclerView()
        setupListeners()
    }

    private fun setupUI() {
        binding.tvSellerTitle.text = "專屬聊天室 - $sellerId"
        binding.tvRefBookTitle.text = bookTitle
        binding.tvRefBookPrice.text = "NT$$bookPrice"
    }

    private fun setupRecyclerView() {
        val messages = BookRepository.getChatMessages(bookId)
        adapter = ChatAdapter(messages)
        binding.rvChatMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvChatMessages.adapter = adapter
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etMessageInput.text?.toString()?.trim() ?: ""
            if (text.isEmpty()) {
                return@setOnClickListener
            }

            // Add user message
            BookRepository.addChatMessage(bookId, text, isFromMe = true)
            binding.etMessageInput.setText("")
            refreshMessages()

            // Simulate instant reply from seller
            Handler(Looper.getMainLooper()).postDelayed({
                val autoReply = when {
                    text.contains("面交") || text.contains("校區") -> "好的！可以在台北校區大樓或桃園校區圖書館前面交～"
                    text.contains("價") || text.contains("便宜") -> "價格已經很划算囉，近全新內頁無筆跡！"
                    else -> "好的，請問您方便什麼時間約在校區看書呢？"
                }
                BookRepository.addChatMessage(bookId, autoReply, isFromMe = false)
                refreshMessages()
                Toast.makeText(this, "收到賣家新訊息 notification", Toast.LENGTH_SHORT).show()
            }, 1200)
        }
    }

    private fun refreshMessages() {
        val newMsgs = BookRepository.getChatMessages(bookId)
        adapter.updateMessages(newMsgs)
        if (newMsgs.isNotEmpty()) {
            binding.rvChatMessages.smoothScrollToPosition(newMsgs.size - 1)
        }
    }
}
