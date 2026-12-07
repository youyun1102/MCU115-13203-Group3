package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityMyFavoritesBinding
import com.example.finaltext.ui.adapter.BookAdapter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyFavoritesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyFavoritesBinding
    private lateinit var adapter: BookAdapter
    private lateinit var currentUserEmailSafe: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyFavoritesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        val email = (firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw")) ?: "12345678@me.mcu.edu.tw"
        currentUserEmailSafe = email.replace(".", "_")

        setupUI()
        loadFavorites()
    }

    private fun setupUI() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        adapter = BookAdapter(
            books = emptyList(),
            hideFavorite = false,
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java).apply {
                    putExtra("BOOK_ID", book.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { book ->
                val isFav = BookRepository.toggleFavorite(book.id)
                // 取消收藏時從 Firebase 刪除紀錄
                try {
                    val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
                    val favRef = db.getReference("favorites").child(currentUserEmailSafe).child(book.id)
                    if (isFav) {
                        favRef.setValue(book)
                    } else {
                        favRef.removeValue()
                    }
                } catch (_: Exception) {}

                Toast.makeText(this, if (isFav) "已收藏" else "已取消收藏", Toast.LENGTH_SHORT).show()
                loadFavorites()
            }
        )

        binding.rvFavorites.layoutManager = LinearLayoutManager(this)
        binding.rvFavorites.adapter = adapter
    }

    private fun loadFavorites() {
        val localFavs = BookRepository.getAllBooks().filter { it.isFavorite }
        updateList(localFavs)

        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            val favRef = db.getReference("favorites").child(currentUserEmailSafe)

            favRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val favBooks = mutableListOf<Book>()
                    for (child in snapshot.children) {
                        try {
                            val book = child.getValue(Book::class.java)
                            if (book != null) {
                                book.isFavorite = true
                                favBooks.add(book)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }

                    val combinedMap = LinkedHashMap<String, Book>()
                    for (b in localFavs) {
                        combinedMap[b.id] = b
                    }
                    for (b in favBooks) {
                        combinedMap[b.id] = b
                    }

                    updateList(combinedMap.values.toList())
                }

                override fun onCancelled(error: DatabaseError) {
                    updateList(localFavs)
                }
            })
        } catch (e: Exception) {
            updateList(localFavs)
        }
    }

    private fun updateList(books: List<Book>) {
        adapter.updateList(books)
        if (books.isEmpty()) {
            binding.tvFavoritesEmpty.visibility = View.VISIBLE
            binding.rvFavorites.visibility = View.GONE
        } else {
            binding.tvFavoritesEmpty.visibility = View.GONE
            binding.rvFavorites.visibility = View.VISIBLE
        }
    }
}