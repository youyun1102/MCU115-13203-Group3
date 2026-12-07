package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityMyBooksBinding
import com.example.finaltext.ui.adapter.BookAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyBooksActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyBooksBinding
    private lateinit var adapter: BookAdapter
    private lateinit var currentUserEmail: String
    private lateinit var currentStudentId: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyBooksBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        currentUserEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw"))?.trim()?.lowercase() ?: ""
        currentStudentId = currentUserEmail.substringBefore("@")

        setupUI()
        loadMyBooks()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        adapter = BookAdapter(
            books = emptyList(),
            hideFavorite = true,
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java).apply {
                    putExtra("BOOK_ID", book.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { book ->
                // 對於自己的書籍，提供直接下架功能的快速按鈕
                AlertDialog.Builder(this)
                    .setTitle("確認下架")
                    .setMessage("確定要下架《${book.title}》嗎？")
                    .setPositiveButton("確定下架") { _, _ ->
                        deleteBook(book.id)
                    }
                    .setNegativeButton("取消", null)
                    .show()
            }
        )

        binding.rvMyBooks.layoutManager = LinearLayoutManager(this)
        binding.rvMyBooks.adapter = adapter
    }

    private fun loadMyBooks() {
        // 先顯示本地過濾資料
        val localMyBooks = BookRepository.getAllBooks().filter { isMyBook(it) }
        updateBookList(localMyBooks)

        // 雲端讀取並同步過濾
        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            val dbRef = db.getReference("books")

            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val myBooks = mutableListOf<Book>()
                    for (child in snapshot.children) {
                        try {
                            val book = child.getValue(Book::class.java)
                            if (book != null && isMyBook(book)) {
                                myBooks.add(book)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    // 合併本地與雲端資料 (依 ID 去重)
                    val combinedMap = LinkedHashMap<String, Book>()
                    for (b in localMyBooks) {
                        combinedMap[b.id] = b
                    }
                    for (b in myBooks) {
                        combinedMap[b.id] = b
                    }

                    updateBookList(combinedMap.values.toList())
                }

                override fun onCancelled(error: DatabaseError) {
                    updateBookList(localMyBooks)
                }
            })
        } catch (e: Exception) {
            updateBookList(localMyBooks)
        }
    }

    private fun isMyBook(book: Book): Boolean {
        val sellerEmail = book.sellerEmail.trim().lowercase()
        return (currentUserEmail.isNotEmpty() && sellerEmail == currentUserEmail) ||
                (currentStudentId.isNotEmpty() && book.sellerId == currentStudentId)
    }

    private fun updateBookList(books: List<Book>) {
        adapter.updateList(books)
        if (books.isEmpty()) {
            binding.tvMyBooksEmpty.visibility = View.VISIBLE
            binding.rvMyBooks.visibility = View.GONE
        } else {
            binding.tvMyBooksEmpty.visibility = View.GONE
            binding.rvMyBooks.visibility = View.VISIBLE
        }
    }

    private fun deleteBook(bookId: String) {
        // 本地刪除
        BookRepository.deleteBook(bookId)

        // 雲端刪除
        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            db.getReference("books").child(bookId).removeValue()
        } catch (_: Exception) {}

        Toast.makeText(this, "書籍已下架！", Toast.LENGTH_SHORT).show()
        loadMyBooks()
    }
}