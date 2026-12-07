package com.example.finaltext

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.BookRepository
import com.example.finaltext.data.ChatMessage
import com.example.finaltext.databinding.ActivityChatBinding
import com.example.finaltext.ui.adapter.ChatAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private lateinit var adapter: ChatAdapter
    private var bookId: String = "1"
    private var sellerId: String = "銘傳40036"
    private var sellerEmail: String = ""
    private var bookTitle: String = "Database System Concepts"
    private var bookPrice: Int = 450
    private lateinit var currentUserEmail: String
    private lateinit var currentUserId: String
    private lateinit var roomId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        currentUserEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw"))?.trim()?.lowercase() ?: "12345678@me.mcu.edu.tw"
        currentUserId = currentUserEmail.substringBefore("@")

        bookId = intent.getStringExtra("BOOK_ID") ?: "1"
        sellerId = intent.getStringExtra("SELLER_ID") ?: "銘傳40036"
        sellerEmail = intent.getStringExtra("SELLER_EMAIL") ?: ""
        bookTitle = intent.getStringExtra("BOOK_TITLE") ?: "Database System Concepts"
        bookPrice = intent.getIntExtra("PRICE", 450)

        roomId = intent.getStringExtra("ROOM_ID") ?: run {
            val buyerSafe = currentUserEmail.replace(".", "_")
            val sellerSafe = if (sellerEmail.isNotEmpty()) sellerEmail.replace(".", "_") else sellerId
            "${bookId}_${buyerSafe}_${sellerSafe}"
        }

        val prefillMsg = intent.getStringExtra("PREFILL_MSG")
        if (!prefillMsg.isNullOrEmpty() && binding.etMessageInput.text.isNullOrEmpty()) {
            binding.etMessageInput.setText(prefillMsg)
        }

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
        adapter = ChatAdapter(emptyList())
        binding.rvChatMessages.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        binding.rvChatMessages.adapter = adapter
        
        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            val dbRef = db.getReference("chat_messages").child(roomId)
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val messages = mutableListOf<ChatMessage>()
                    for (child in snapshot.children) {
                        val msg = child.getValue(ChatMessage::class.java)
                        if (msg != null) {
                            msg.isFromMe = msg.senderEmail.trim().lowercase() == currentUserEmail || msg.senderId == currentUserId
                            messages.add(msg)
                        }
                    }
                    if (messages.isNotEmpty()) {
                        adapter.updateMessages(messages)
                        binding.rvChatMessages.smoothScrollToPosition(messages.size - 1)
                    } else {
                        val localMsgs = BookRepository.getChatMessages(bookId)
                        adapter.updateMessages(localMsgs)
                    }
                }
                override fun onCancelled(error: DatabaseError) {
                    val localMsgs = BookRepository.getChatMessages(bookId)
                    adapter.updateMessages(localMsgs)
                }
            })
        } catch (e: Exception) {
            val messages = BookRepository.getChatMessages(bookId)
            adapter.updateMessages(messages)
        }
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

            try {
                val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
                val msgRef = db.getReference("chat_messages").child(roomId).push()
                val chatMsg = ChatMessage(
                    id = msgRef.key ?: System.currentTimeMillis().toString(),
                    senderEmail = currentUserEmail,
                    senderId = currentUserId,
                    receiverId = sellerId,
                    bookId = bookId,
                    messageText = text,
                    text = text,
                    timestamp = System.currentTimeMillis(),
                    isFromMe = true
                )
                msgRef.setValue(chatMsg)

                // Update chat room lastMessage
                val roomUpdates = mapOf(
                    "roomId" to roomId,
                    "bookId" to bookId,
                    "bookTitle" to bookTitle,
                    "bookPrice" to bookPrice,
                    "buyerEmail" to currentUserEmail,
                    "sellerEmail" to if (sellerEmail.isNotEmpty()) sellerEmail else "$sellerId@me.mcu.edu.tw",
                    "lastMessage" to text,
                    "lastTimestamp" to System.currentTimeMillis()
                )
                db.getReference("chat_rooms").child(roomId).updateChildren(roomUpdates)

                binding.etMessageInput.setText("")
            } catch (e: Exception) {
                Toast.makeText(this, "傳送失敗: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}