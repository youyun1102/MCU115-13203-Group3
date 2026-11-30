package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityBookDetailBinding

class BookDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookDetailBinding
    private var currentBook: Book? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val bookId = intent.getStringExtra("BOOK_ID") ?: "1"
        currentBook = BookRepository.getBookById(bookId) ?: BookRepository.getAllBooks().firstOrNull()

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
        binding.tvSellerName.text = "賣家名稱: ${book.sellerId}"
        binding.tvSellerEmail.text = "${book.sellerEmail} (MCU 校園驗證)"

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
            val msg = if (isFav) "已加入我的收藏！" else "已取消收藏"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }

        binding.btnChatSeller.setOnClickListener {
            val book = currentBook ?: return@setOnClickListener
            val intent = Intent(this, ChatActivity::class.java).apply {
                putExtra("BOOK_ID", book.id)
                putExtra("BOOK_TITLE", book.title)
                putExtra("SELLER_ID", book.sellerId)
                putExtra("PRICE", book.price)
            }
            startActivity(intent)
        }
    }
}
