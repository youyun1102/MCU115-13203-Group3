package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.data.DatabaseHelper
import com.example.finaltext.databinding.DialogFeedbackBinding
import com.example.finaltext.databinding.FragmentProfileBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var studentId: String
    private var pageStartTime: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        val email = prefs.getString("currentUserEmail", "s1110036@mcu.edu.tw") ?: "s1110036@mcu.edu.tw"
        studentId = email.substringBefore("@")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        loadProfileData()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        pageStartTime = System.currentTimeMillis()
        loadProfileData()
    }
    
    override fun onPause() {
        super.onPause()
        val duration = (System.currentTimeMillis() - pageStartTime) / 1000
        dbHelper.logPageUsage("Profile_Page", duration)
    }

    private fun loadProfileData() {
        val firebaseUser = FirebaseAuth.getInstance().currentUser
        val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        val currentUserEmail = (firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw"))?.trim()?.lowercase() ?: ""
        studentId = currentUserEmail.substringBefore("@")
        
        binding.tvStudentId.text = studentId
        binding.tvEmail.text = currentUserEmail

        // 本地初步計算
        val localCount = BookRepository.getAllBooks().count {
            val sellerEmail = it.sellerEmail.trim().lowercase()
            (currentUserEmail.isNotEmpty() && sellerEmail == currentUserEmail) ||
                    (studentId.isNotEmpty() && it.sellerId == studentId)
        }
        binding.tvMyBooksCount.text = localCount.toString()

        // 雲端即時讀取統計數量
        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            db.getReference("books").addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    var count = 0
                    for (child in snapshot.children) {
                        val book = child.getValue(Book::class.java)
                        if (book != null) {
                            val sellerEmail = book.sellerEmail.trim().lowercase()
                            if ((currentUserEmail.isNotEmpty() && sellerEmail == currentUserEmail) ||
                                (studentId.isNotEmpty() && book.sellerId == studentId)) {
                                count++
                            }
                        }
                    }
                    if (_binding != null) {
                        binding.tvMyBooksCount.text = count.toString()
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })
        } catch (_: Exception) {}

        val totalMins = dbHelper.getTotalFocusMinutes(studentId)
        val hours = totalMins / 60
        val mins = totalMins % 60
        binding.tvFocusTotal.text = "${hours}h ${mins}m"
        
        // Update Usage Logs
        val usages = dbHelper.getPageUsages()
        val formattedUsages = usages.entries.joinToString("\n") { "${it.key}: ${it.value}s" }
        binding.tvUsageTotal.text = if (formattedUsages.isNotEmpty()) formattedUsages else "0s"
    }

    private fun setupListeners() {
        binding.cardMyBooks.setOnClickListener {
            startActivity(Intent(requireContext(), MyBooksActivity::class.java))
        }

        binding.btnMyFavorites.setOnClickListener {
            startActivity(Intent(requireContext(), MyFavoritesActivity::class.java))
        }

        binding.btnLibrarySearch.setOnClickListener {
            showLibrarySearchDialog()
        }

        binding.btnFeedback.setOnClickListener {
            showFeedbackDialog()
        }

        binding.btnLogout.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("isLoggedIn", false).apply()
            
            Toast.makeText(requireContext(), "已登出", Toast.LENGTH_SHORT).show()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    private fun showLibrarySearchDialog() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://library.mcu.edu.tw/"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "無法開啟網頁瀏覽器", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showFeedbackDialog() {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://forms.gle/XPXL4nvQizgAUNb97"))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "無法開啟網頁，請檢查瀏覽器設定", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}