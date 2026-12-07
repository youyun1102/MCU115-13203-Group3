package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityBookDetailBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class BookDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookDetailBinding
    private var currentBook: Book? = null
    private var currentUserEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val bookId = intent.getStringExtra("BOOK_ID") ?: "1"
        val title = intent.getStringExtra("BOOK_TITLE") ?: ""
        val author = intent.getStringExtra("BOOK_AUTHOR") ?: ""
        val price = intent.getIntExtra("BOOK_PRICE", 0)
        val dept = intent.getStringExtra("BOOK_DEPT") ?: ""
        val condition = intent.getStringExtra("BOOK_CONDITION") ?: ""
        val desc = intent.getStringExtra("BOOK_DESC") ?: ""
        val sellerId = intent.getStringExtra("BOOK_SELLER_ID") ?: ""
        val sellerEmail = intent.getStringExtra("BOOK_SELLER_EMAIL") ?: ""

        currentBook = BookRepository.getBookById(bookId) ?: if (title.isNotEmpty()) {
            Book(
                id = bookId,
                title = title,
                author = author,
                price = price,
                department = dept,
                condition = condition,
                description = desc,
                sellerId = sellerId,
                sellerEmail = sellerEmail
            )
        } else {
            BookRepository.getAllBooks().firstOrNull()
        }

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        val book = currentBook ?: return
        binding.tvDetailTitle.text = book.title
        binding.tvDetailPrice.text = "NT$${book.price}"
        binding.tvDetailDept.text = book.department
        binding.tvDetailAuthor.text = "作者: ${book.author}"
        binding.tvDetailCondition.text = book.condition
        binding.tvDetailDescription.text = book.description
        
        val displayName = if (book.sellerName.isNotEmpty()) book.sellerName else book.sellerId
        binding.tvSellerName.text = "賣家名稱: $displayName"
        binding.tvSellerEmail.text = "${book.sellerEmail} (MCU 校園驗證)"

        // 判斷是否為賣家本人
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        currentUserEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", ""))?.trim()?.lowercase() ?: ""
        val currentStudentId = currentUserEmail.substringBefore("@")

        val bookSellerEmail = book.sellerEmail.trim().lowercase()
        val isSeller = currentUserEmail.isNotEmpty() && (currentUserEmail == bookSellerEmail || (currentStudentId.isNotEmpty() && currentStudentId == book.sellerId))

        if (isSeller) {
            // 賣家本人瀏覽自己的書
            binding.btnFavoriteDetail.visibility = View.GONE
            binding.btnChatSeller.visibility = View.GONE
            binding.tvOwnerNotice.visibility = View.VISIBLE
            binding.btnDeleteBook.visibility = View.VISIBLE
        } else {
            // 買家瀏覽別人的書
            binding.btnFavoriteDetail.visibility = View.VISIBLE
            binding.btnChatSeller.visibility = View.VISIBLE
            binding.tvOwnerNotice.visibility = View.GONE
            binding.btnDeleteBook.visibility = View.GONE
        }

        updateFavoriteButton(book.isFavorite)
    }

    private fun updateFavoriteButton(isFav: Boolean) {
        if (isFav) {
            binding.btnFavoriteDetail.text = "已收藏"
            binding.btnFavoriteDetail.setIconResource(R.drawable.ic_favorite)
        } else {
            binding.btnFavoriteDetail.text = "加入收藏"
            binding.btnFavoriteDetail.setIconResource(R.drawable.ic_favorite_border)
        }
    }

    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnFavoriteDetail.setOnClickListener {
            val book = currentBook ?: return@setOnClickListener
            val isFav = BookRepository.toggleFavorite(book.id)
            updateFavoriteButton(isFav)

            // 同步寫入 / 刪除 Firebase "favorites/{currentUserEmailSafe}/{bookId}"
            try {
                val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
                val currentUserEmailSafe = currentUserEmail.replace(".", "_")
                val favRef = db.getReference("favorites").child(currentUserEmailSafe).child(book.id)
                if (isFav) {
                    favRef.setValue(book)
                } else {
                    favRef.removeValue()
                }
            } catch (_: Exception) {}

            val msg = if (isFav) "已加入我的收藏！" else "已取消收藏"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnChatSeller.setOnClickListener {
            val book = currentBook ?: return@setOnClickListener
            if (book.sellerEmail.isEmpty() && book.sellerId.isEmpty()) {
                Toast.makeText(this, "無法私訊：賣家資訊不完整", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val firebaseUser = FirebaseAuth.getInstance().currentUser
            val prefs = getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
            val buyerEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", ""))?.trim()?.lowercase() ?: ""
            val sellerEmail = book.sellerEmail.trim().lowercase()

            val buyerEmailSafe = buyerEmail.replace(".", "_")
            val sellerEmailSafe = sellerEmail.replace(".", "_")
            val roomId = "${book.id}_${buyerEmailSafe}_${sellerEmailSafe}"

            val chatRoom = com.example.finaltext.data.ChatRoom(
                roomId = roomId,
                bookId = book.id,
                bookTitle = book.title,
                bookPrice = book.price,
                buyerEmail = buyerEmail,
                sellerEmail = sellerEmail,
                buyerId = buyerEmail.substringBefore("@"),
                sellerId = sellerEmail.substringBefore("@"),
                lastMessage = "開啟專屬對話諮詢",
                lastTimestamp = System.currentTimeMillis()
            )

            try {
                val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
                db.getReference("chat_rooms").child(roomId).setValue(chatRoom)
            } catch (_: Exception) {}

            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("ROOM_ID", roomId)
                putExtra("BOOK_ID", book.id)
                putExtra("BOOK_TITLE", book.title)
                putExtra("SELLER_ID", if (book.sellerName.isNotEmpty()) book.sellerName else book.sellerId)
                putExtra("SELLER_EMAIL", book.sellerEmail)
                putExtra("PRICE", book.price)
                putExtra("PREFILL_MSG", "你好，我想詢問《${book.title}》！")
            }
            startActivity(intent)
        }

        binding.btnDeleteBook.setOnClickListener {
            val book = currentBook ?: return@setOnClickListener
            AlertDialog.Builder(this)
                .setTitle("確認下架")
                .setMessage("確定要下架《${book.title}》嗎？此動作會從資料庫中移除。")
                .setPositiveButton("確定下架") { _, _ ->
                    // 刪除本地
                    BookRepository.deleteBook(book.id)

                    // 刪除 Firebase 雲端資料
                    try {
                        val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
                        db.getReference("books").child(book.id).removeValue()
                    } catch (_: Exception) {}

                    Toast.makeText(this, "書籍已下架！", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }
}