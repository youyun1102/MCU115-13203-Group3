package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.ChatRoom
import com.example.finaltext.databinding.FragmentChatListBinding
import com.example.finaltext.ui.adapter.ChatRoomAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ChatListFragment : Fragment() {

    private var _binding: FragmentChatListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: ChatRoomAdapter
    private lateinit var currentUserEmail: String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChatListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        currentUserEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw"))?.trim()?.lowercase() ?: ""

        setupRecyclerView()
<<<<<<< HEAD
=======
        setupListeners()
>>>>>>> origin/master
        loadChatRooms()
    }

    private fun setupRecyclerView() {
        adapter = ChatRoomAdapter(
            rooms = emptyList(),
            currentUserEmail = currentUserEmail,
            onItemClick = { room ->
                val intent = Intent(requireContext(), ChatActivity::class.java).apply {
                    putExtra("ROOM_ID", room.roomId)
                    putExtra("BOOK_ID", room.bookId)
                    putExtra("BOOK_TITLE", room.bookTitle)
                    putExtra("PRICE", room.bookPrice)
                    putExtra("SELLER_EMAIL", room.sellerEmail)
                    putExtra("SELLER_ID", room.sellerEmail.substringBefore("@"))
                }
                startActivity(intent)
            }
        )

        binding.rvChatRooms.layoutManager = LinearLayoutManager(requireContext())
        binding.rvChatRooms.adapter = adapter
    }

<<<<<<< HEAD
=======
    private fun setupListeners() {
        binding.btnSimulateBuyer.setOnClickListener {
            simulateBuyerMessage()
        }
    }

    private fun simulateBuyerMessage() {
        val virtualBuyerEmail = "buyer_test@me.mcu.edu.tw"
        val virtualBuyerId = "buyer_test"
        val bookTitle = "統計學"
        val bookId = "sim_book_stats"
        val bookPrice = 400

        val buyerSafe = virtualBuyerEmail.replace(".", "_")
        val sellerSafe = currentUserEmail.replace(".", "_")
        val roomId = "${bookId}_${buyerSafe}_${sellerSafe}"

        val chatRoom = ChatRoom(
            roomId = roomId,
            bookId = bookId,
            bookTitle = bookTitle,
            bookPrice = bookPrice,
            buyerEmail = virtualBuyerEmail,
            sellerEmail = currentUserEmail,
            buyerId = virtualBuyerId,
            sellerId = currentUserEmail.substringBefore("@"),
            lastMessage = "同學你好，請問《統計學》還有嗎？明天方便在資訊大樓面交嗎？",
            lastTimestamp = System.currentTimeMillis()
        )

        val chatMsg = com.example.finaltext.data.ChatMessage(
            id = System.currentTimeMillis().toString(),
            senderEmail = virtualBuyerEmail,
            senderId = virtualBuyerId,
            receiverId = currentUserEmail.substringBefore("@"),
            bookId = bookId,
            messageText = "同學你好，請問《統計學》還有嗎？明天方便在資訊大樓面交嗎？",
            text = "同學你好，請問《統計學》還有嗎？明天方便在資訊大樓面交嗎？",
            timestamp = System.currentTimeMillis(),
            isFromMe = false
        )

        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            db.getReference("chat_rooms").child(roomId).setValue(chatRoom)
            db.getReference("chat_messages").child(roomId).push().setValue(chatMsg)
            Toast.makeText(requireContext(), "已成功模擬買家私訊，請查看聊天室列表！", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "模擬失敗: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

>>>>>>> origin/master
    private fun loadChatRooms() {
        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            val dbRef = db.getReference("chat_rooms")

            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val rooms = mutableListOf<ChatRoom>()
                    for (child in snapshot.children) {
                        try {
                            val room = child.getValue(ChatRoom::class.java)
                            if (room != null) {
                                val buyer = room.buyerEmail.trim().lowercase()
                                val seller = room.sellerEmail.trim().lowercase()
                                if (currentUserEmail.isNotEmpty() && (buyer == currentUserEmail || seller == currentUserEmail)) {
                                    rooms.add(room)
                                }
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    // 依最後訊息時間由新到舊排序
                    rooms.sortByDescending { it.lastTimestamp }

                    if (_binding != null) {
                        adapter.updateRooms(rooms)
                        if (rooms.isEmpty()) {
                            binding.tvEmptyState.visibility = View.VISIBLE
                            binding.rvChatRooms.visibility = View.GONE
                        } else {
                            binding.tvEmptyState.visibility = View.GONE
                            binding.rvChatRooms.visibility = View.VISIBLE
                        }
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    Toast.makeText(requireContext(), "讀取聊天室失敗: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            })
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "連線聊天室失敗: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}