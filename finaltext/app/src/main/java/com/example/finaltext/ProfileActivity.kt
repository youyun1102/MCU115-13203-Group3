package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityProfileBinding
import com.example.finaltext.databinding.DialogFeedbackBinding
import com.example.finaltext.databinding.DialogLibrarySearchBinding
import com.example.finaltext.ui.adapter.BookAdapter

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var myAdapter: BookAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupProfileUI()
        setupMyListingsRecyclerView()
        setupActionButtons()
        setupBottomNavigation()
    }

    override fun onResume() {
        super.onResume()
        refreshProfileData()
    }

    private fun setupProfileUI() {
        refreshProfileData()
    }

    private fun refreshProfileData() {
        val user = BookRepository.currentUser
        binding.tvProfileName.text = user.name
        binding.tvProfileEmail.text = "學號 / MCU 信箱: ${user.email}"
        binding.tvListedCount.text = "${user.listedCount}"
        binding.tvFavoriteCount.text = "${user.favoriteCount}"

        val totalMins = user.focusTimeMinutes
        val h = totalMins / 60
        val m = totalMins % 60
        binding.tvFocusStats.text = "${h}小時 ${m}分"

        val myBooks = BookRepository.getAllBooks().filter { it.isMine }
        myAdapter.updateList(myBooks)
    }

    private fun setupMyListingsRecyclerView() {
        myAdapter = BookAdapter(
            books = emptyList(),
            onItemClick = { book ->
                val intent = Intent(this, BookDetailActivity::class.java).apply {
                    putExtra("BOOK_ID", book.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { book ->
                val isFav = BookRepository.toggleFavorite(book.id)
                val msg = if (isFav) "已將《${book.title}》加入收藏" else "已取消收藏"
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                refreshProfileData()
            }
        )

        binding.rvMyListings.layoutManager = LinearLayoutManager(this)
        binding.rvMyListings.adapter = myAdapter
    }

    private fun setupActionButtons() {
        binding.btnLibrarySearch.setOnClickListener {
            showLibrarySearchDialog()
        }

        binding.btnFeedback.setOnClickListener {
            showFeedbackDialog()
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("登出帳號")
                .setMessage("確定要登出銘傳二手書交易平台嗎？")
                .setPositiveButton("登出") { _, _ ->
                    Toast.makeText(this, "已成功登出", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun showLibrarySearchDialog() {
        val dialogBinding = DialogLibrarySearchBinding.inflate(LayoutInflater.from(this))

        dialogBinding.btnDoLibSearch.setOnClickListener {
            val q = dialogBinding.etLibQuery.text?.toString()?.trim() ?: ""
            if (q.isEmpty()) {
                dialogBinding.tvLibResult.text = "請輸入關鍵字！"
                return@setOnClickListener
            }
            dialogBinding.tvLibResult.text = """
                🔍 MCU 銘傳圖書館館藏檢索結果:
                -------------------------------------
                【書名】$q
                【台北校區圖書館】館藏 2 冊 (1 冊可借出)
                【桃園校區圖書館】館藏 1 冊 (已被借出，預計歸還日: 12/05)
                
                💡 小建議: 若圖書館已全數借出，推薦直接透過本二手書平台購買～
            """.trimIndent()
        }

        AlertDialog.Builder(this)
            .setTitle("MCU 圖書館館藏連線查詢")
            .setView(dialogBinding.root)
            .setPositiveButton("關閉", null)
            .show()
    }

    private fun showFeedbackDialog() {
        val dialogBinding = DialogFeedbackBinding.inflate(LayoutInflater.from(this))

        AlertDialog.Builder(this)
            .setTitle("意見回饋與問題申訴")
            .setView(dialogBinding.root)
            .setPositiveButton("送出回饋") { _, _ ->
                val rating = dialogBinding.ratingBar.rating
                Toast.makeText(this, "感謝您的 ${rating.toInt()} 星好評與寶貴建議！已傳送至開發團隊", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavView.selectedItemId = R.id.nav_profile
        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_books -> {
                    startActivity(Intent(this, BookListActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_timer -> {
                    startActivity(Intent(this, FocusTimerActivity::class.java))
                    finish()
                    true
                }
                R.id.nav_profile -> true
                else -> false
            }
        }
    }
}
