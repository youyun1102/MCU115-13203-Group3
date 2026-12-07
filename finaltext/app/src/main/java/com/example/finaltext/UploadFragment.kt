package com.example.finaltext

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.FragmentUploadBinding
import com.google.firebase.database.FirebaseDatabase

class UploadFragment : Fragment() {

    private var _binding: FragmentUploadBinding? = null
    private val binding get() = _binding!!

    private val departments = arrayOf(
        "通識／共同科目",
        "企業管理學系",
        "國際企業學系",
        "會計學系",
        "風險管理與保險學系",
        "財務金融學系",
        "資訊管理學系",
        "資訊工程學系",
        "電腦與通訊工程學系",
        "電子工程學系",
        "人工智慧應用學系",
        "商業設計學系",
        "商品設計學系",
        "數位媒體設計學系",
        "建築學系",
        "都市規劃與防災學系",
        "動漫文創設計學士學位學程",
        "新聞暨大眾傳播學系",
        "廣告暨策略行銷學系",
        "廣播電視學系",
        "新媒體暨傳播管理學系",
        "法律學系",
        "財金法律學系",
        "觀光事業學系",
        "餐旅管理學系",
        "休憩管理學系",
        "應用英語學系",
        "應用日語學系",
        "應用中國文學系",
        "華語文教學學系",
        "公共事務與行政管理學系",
        "犯罪防治學系",
        "諮商臨床與工商心理學系",
        "生物科技學系",
        "醫療資訊與管理學系",
        "生物醫學工程學系",
        "經濟與金融學系",
        "應用統計與資料科學學系",
        "金融科技應用學士學位學程",
        "國際企業與貿易學士學位學程",
        "新聞與大眾傳播學士學位學程",
        "資訊科技應用與管理學士學位學程",
        "旅遊與觀光學士學位學程",
        "時尚與創新管理學士學位學程"
    )
    private val conditions = arrayOf("近全新", "九成新", "八成新", "七成新")
    private var pageStartTime: Long = 0

    companion object {
        const val FIREBASE_URL = "https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUploadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val deptAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, departments)
        deptAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spNewDept.adapter = deptAdapter

        val conditionAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, conditions)
        conditionAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spNewCondition.adapter = conditionAdapter

        binding.btnSubmitBook.setOnClickListener {
            uploadBook()
        }
    }

    override fun onResume() {
        super.onResume()
        pageStartTime = System.currentTimeMillis()
    }
    
    override fun onPause() {
        super.onPause()
        val duration = (System.currentTimeMillis() - pageStartTime) / 1000
        val dbHelper = com.example.finaltext.data.DatabaseHelper(requireContext())
        dbHelper.logPageUsage("Upload_Page", duration)
    }

    private fun uploadBook() {
        val title = binding.etNewTitle.text?.toString()?.trim() ?: ""
        val author = binding.etNewAuthor.text?.toString()?.trim() ?: ""
        val priceStr = binding.etNewPrice.text?.toString()?.trim() ?: ""
        val price = priceStr.toIntOrNull() ?: 0
        val dept = binding.spNewDept.selectedItem?.toString() ?: departments[0]
        val condition = binding.spNewCondition.selectedItem?.toString() ?: "九成新"
        val desc = binding.etNewDesc.text?.toString()?.trim() ?: ""

        // 欄位檢查
        if (title.isEmpty() || priceStr.isEmpty() || price <= 0) {
            Toast.makeText(requireContext(), "請填寫完整書名與價格", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSubmitBook.text = "上架中..."
        binding.btnSubmitBook.isEnabled = false

        val firebaseUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        val email = firebaseUser?.email ?: prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw") ?: "12345678@me.mcu.edu.tw"
        val studentId = email.substringBefore("@")
        val sellerName = firebaseUser?.displayName?.ifEmpty { studentId } ?: studentId

        val bookId = System.currentTimeMillis().toString()
        val newBook = Book(
            id = bookId,
            title = title,
            author = author.ifEmpty { "銘傳學生" },
            price = price,
            department = dept,
            condition = condition,
            description = desc.ifEmpty { "書況良好，歡迎諮詢" },
            sellerId = studentId,
            sellerEmail = email,
            sellerName = sellerName,
            isFavorite = false,
            isMine = true
        )

        // 1. 本地預先加入單例 Repository (確保首頁可立即顯示新書)
        BookRepository.addBook(newBook)

        var isHandled = false
        val handler = Handler(Looper.getMainLooper())

        fun finishUploadProcess(success: Boolean, message: String) {
            if (isHandled) return
            isHandled = true
            restoreButtonState()
            clearInputs()
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

            // 自動切換回「買書」頁面
            val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavView)
            bottomNav?.selectedItemId = R.id.nav_buy
        }

        // 5 秒逾時退回本地模式，不阻擋使用者流程
        val timeoutRunnable = Runnable {
            finishUploadProcess(false, "已暫存至本地列表（雲端同步中）")
        }
        handler.postDelayed(timeoutRunnable, 5000)

        // 2. 寫入 Firebase
        try {
            val database = FirebaseDatabase.getInstance(FIREBASE_URL)
            val dbRef = database.getReference("books")

            dbRef.child(bookId).setValue(newBook)
                .addOnSuccessListener {
                    handler.removeCallbacks(timeoutRunnable)
                    finishUploadProcess(true, "書籍上架成功！")
                }
                .addOnFailureListener {
                    handler.removeCallbacks(timeoutRunnable)
                    finishUploadProcess(false, "已暫存至本地列表（雲端同步中）")
                }
        } catch (e: Exception) {
            handler.removeCallbacks(timeoutRunnable)
            finishUploadProcess(false, "已暫存至本地列表（雲端同步中）")
        }
    }

    private fun clearInputs() {
        if (_binding != null) {
            binding.etNewTitle.setText("")
            binding.etNewAuthor.setText("")
            binding.etNewPrice.setText("")
            binding.etNewDesc.setText("")
        }
    }

    private fun restoreButtonState() {
        if (_binding != null) {
            binding.btnSubmitBook.text = "確認上架"
            binding.btnSubmitBook.isEnabled = true
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}