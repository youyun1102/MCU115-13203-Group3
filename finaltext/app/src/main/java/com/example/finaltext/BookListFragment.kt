package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.finaltext.data.Book
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.FragmentBookListBinding
import com.example.finaltext.ui.adapter.BookAdapter
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BookListFragment : Fragment() {

    private var _binding: FragmentBookListBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: BookAdapter
    private var selectedDepartment: String = "全部系所"
    private var searchQuery: String = ""
    private var pageStartTime: Long = 0

    private val departments = arrayOf(
        "全部系所",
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearchAndFilter()
    }

    override fun onResume() {
        super.onResume()
        pageStartTime = System.currentTimeMillis()
        loadBooksFromFirebase()
    }
    
    override fun onPause() {
        super.onPause()
        val duration = (System.currentTimeMillis() - pageStartTime) / 1000
        val dbHelper = com.example.finaltext.data.DatabaseHelper(requireContext())
        dbHelper.logPageUsage("Buy_Page", duration)
    }

    private fun setupRecyclerView() {
        adapter = BookAdapter(
            books = emptyList(),
            hideFavorite = false,
            onItemClick = { book ->
                val intent = Intent(requireContext(), BookDetailActivity::class.java).apply {
                    putExtra("BOOK_ID", book.id)
                }
                startActivity(intent)
            },
            onFavoriteClick = { book ->
                val isFav = BookRepository.toggleFavorite(book.id)
                val msg = if (isFav) "已將《${book.title}》加入收藏" else "已取消收藏《${book.title}》"
                Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                loadBooksFromFirebase()
            }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBooks.adapter = adapter
    }

    private fun setupSearchAndFilter() {
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, departments)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spDepartment.adapter = spinnerAdapter

        binding.spDepartment.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedDepartment = departments[position]
                loadBooksFromFirebase()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString()?.trim() ?: ""
                loadBooksFromFirebase()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadBooksFromFirebase() {
        // 先載入本地 Repository 確保新上架書籍立即顯示
        val localBooks = BookRepository.getAllBooks()
        filterAndDisplayBooks(localBooks)

        try {
            val db = FirebaseDatabase.getInstance("https://studyloop-ef7be-default-rtdb.asia-southeast1.firebasedatabase.app")
            val dbRef = db.getReference("books")
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val books = mutableListOf<Book>()
                    for (child in snapshot.children) {
                        try {
                            val book = child.getValue(Book::class.java)
                            if (book != null) {
                                books.add(book)
                            }
                        } catch (e: Exception) {
                            // 單筆資料格式解析異常時捕獲例外，避免整個 App 閃退
                            e.printStackTrace()
                        }
                    }
                    // 合併雲端與本地書籍 (依 ID 去重)
                    val combinedMap = LinkedHashMap<String, Book>()
                    for (b in localBooks) {
                        combinedMap[b.id] = b
                    }
                    for (b in books) {
                        combinedMap[b.id] = b
                    }
                    filterAndDisplayBooks(combinedMap.values.toList())
                }
                override fun onCancelled(error: DatabaseError) {
                    filterAndDisplayBooks(BookRepository.getAllBooks())
                }
            })
        } catch (e: Exception) {
            filterAndDisplayBooks(BookRepository.getAllBooks())
        }
    }

    private fun filterAndDisplayBooks(allBooks: List<com.example.finaltext.data.Book>) {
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}