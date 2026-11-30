package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityBookListBinding
import com.example.finaltext.databinding.DialogAddBookBinding
import com.example.finaltext.ui.adapter.BookAdapter

class BookListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBookListBinding
    private lateinit var adapter: BookAdapter
    private var selectedDepartment: String = "全部系所"
    private var searchQuery: String = ""

    private val departments = arrayOf(
        "全部系所",
        "資訊工程學系",
        "資訊管理學系",
        "應用外語學系",
        "企業管理學系",
        "數位媒體設計學系",
        "商業設計學系"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBookListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearchAndFilter()
        setupAddBookFab()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        filterBooks()
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            books = emptyList(),
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java).apply {
                    putExtra("BOOK_ID", book.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { book ->
                val isFav = BookRepository.toggleFavorite(book.id)
                val msg = if (isFav) "已將《${book.title}》加入收藏" else "已取消收藏《${book.title}》"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                filterBooks()
            }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter
    }

    private fun setupSearchAndFilter() {
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, departments)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spDepartment.adapter = spinnerAdapter

        binding.spDepartment.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedDepartment = departments[position]
                filterBooks()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                filterBooks()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterBooks() {
        val allBooks = BookRepository.getAllBooks()
        val filtered = allBooks.filter { book ->
            val matchesDept = selectedDepartment == "全部系所" || book.department == selectedDepartment
            val matchesQuery = searchQuery.isEmpty() ||
                    book.title.contains(searchQuery, ignoreCase = true) ||
                    book.author.contains(searchQuery, ignoreCase = true) ||
                    book.description.contains(searchQuery, ignoreCase = true)
            matchesDept && matchesQuery
        }
        adapter.updateList(filtered)
    }

    private fun setupAddBookFab() {
        binding.fabAddBook.setOnClickListener {
            showAddBookDialog()
        }
    }

    private fun showAddBookDialog() {
        val dialogBinding = DialogAddBookBinding.inflate(LayoutInflater.from(this))

        val deptAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, departments.filter { it != "全部系所" })
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spNewDept.adapter = deptAdapter

        AlertDialog.Builder(this)
            .setTitle("刊登二手書籍")
            .setView(dialogBinding.root)
            .setPositiveButton("確認上架") { _, _ ->
                val title = dialogBinding.etNewTitle.text?.toString()?.trim() ?: ""
                val author = dialogBinding.etNewAuthor.text?.toString()?.trim() ?: ""
                val priceStr = dialogBinding.etNewPrice.text?.toString()?.trim() ?: "0"
                val price = priceStr.toIntOrNull() ?: 0
                val dept = dialogBinding.spNewDept.selectedItem?.toString() ?: "資訊工程學系"
                val condition = dialogBinding.etNewCondition.text?.toString()?.trim()?.ifEmpty { "九成新" } ?: "九成新"
                val desc = dialogBinding.etNewDesc.text?.toString()?.trim()?.ifEmpty { "書況良好，歡迎諮詢" } ?: "書況良好，歡迎諮詢"

                if (title.isEmpty()) {
                    Toast.makeText(this, "請輸入書名", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val newBook = Book(
                    id = System.currentTimeMillis().toString(),
                    title = title,
                    author = author.ifEmpty { "銘傳學生" },
                    price = price,
                    department = dept,
                    condition = condition,
                    description = desc,
                    sellerId = BookRepository.currentUser.studentId,
                    sellerEmail = BookRepository.currentUser.email,
                    isFavorite = false,
                    isMine = true
                )

                BookRepository.addBook(newBook)
                Toast.makeText(this, "書籍上架成功！", Toast.LENGTH_SHORT).show()
                filterBooks()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavView.selectedItemId = R.id.nav_books
        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_books -> true
                R.id.nav_timer -> {
                    startActivity(Intent(this, FocusTimerActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    finish()
                    true
                }
                else -> false
            }
        }
    }
}
