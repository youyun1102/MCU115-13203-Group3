package com.example.finaltext

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityLoginBinding
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private val PREFS_NAME = "CampusBookPrefs"
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        // 檢查是否已登入：若 SharedPreferences 標記已登入，或 Firebase currentUser 存在且已驗證信箱，直接進入主畫面
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("isLoggedIn", false)
        val currentUser = auth.currentUser

        if (isLoggedIn || (currentUser != null && currentUser.isEmailVerified)) {
            val email = prefs.getString("currentUserEmail", currentUser?.email ?: "12345678@me.mcu.edu.tw") ?: "12345678@me.mcu.edu.tw"
            setupCurrentUser(email)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        setupTabToggle()
        setupButtons()
    }

    private fun setupTabToggle() {
        binding.btnTabLogin.setOnClickListener {
            if (isRegisterMode) {
                isRegisterMode = false
                binding.tvModeTitle.text = "登入帳號"
                binding.btnSubmit.text = "登入 (Login)"
                binding.tlName.visibility = View.GONE
            }
        }

        binding.btnTabRegister.setOnClickListener {
            if (!isRegisterMode) {
                isRegisterMode = true
                binding.tvModeTitle.text = "註冊帳號"
                binding.btnSubmit.text = "註冊 (Register)"
                binding.tlName.visibility = View.VISIBLE
            }
        }
    }

    private fun setupButtons() {
        binding.btnSubmit.setOnClickListener {
            val email = binding.etEmail.text?.toString()?.trim() ?: ""
            val password = binding.etPassword.text?.toString()?.trim() ?: ""

            if (email.isEmpty()) {
                binding.tlEmail.error = "請輸入學號信箱"
                return@setOnClickListener
            }

            if (!email.endsWith("@me.mcu.edu.tw", ignoreCase = true)) {
                binding.tlEmail.error = "僅限使用 @me.mcu.edu.tw 銘傳校園信箱"
                Toast.makeText(this, "僅限使用 @me.mcu.edu.tw 銘傳校園信箱", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            binding.tlEmail.error = null

            if (password.isEmpty() || password.length < 6) {
                binding.tlPassword.error = "密碼不能為空且至少 6 個字元"
                return@setOnClickListener
            }

            binding.tlPassword.error = null

            if (isRegisterMode) {
                // 註冊邏輯
                auth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            auth.currentUser?.sendEmailVerification()?.addOnCompleteListener { verificationTask ->
                                if (verificationTask.isSuccessful) {
                                    Toast.makeText(this, "驗證信已寄至您的銘傳信箱，請點擊信中連結後再登入！", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(this, "驗證信發送失敗：${verificationTask.exception?.message}", Toast.LENGTH_LONG).show()
                                }
                                auth.signOut()
                                binding.btnTabLogin.performClick()
                                binding.etPassword.setText("")
                            }
                        } else {
                            Toast.makeText(this, "註冊失敗：${task.exception?.message}", Toast.LENGTH_LONG).show()
                        }
                    }
            } else {
                // 登入邏輯
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            val user = auth.currentUser
                            if (user != null && user.isEmailVerified) {
                                val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                                prefs.edit()
                                    .putBoolean("isLoggedIn", true)
                                    .putString("currentUserEmail", email)
                                    .putString("userEmail", email)
                                    .apply()

                                setupCurrentUser(email)
                                Toast.makeText(this, "歡迎回來！登入成功", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                auth.signOut()
                                Toast.makeText(this, "信箱尚未驗證！請先至銘傳信箱點擊驗證連結", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            Toast.makeText(this, "登入失敗：帳號或密碼錯誤（${task.exception?.message}）", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        }
<<<<<<< HEAD
=======

        binding.btnGuest.setOnClickListener {
            Toast.makeText(this, "以銘傳校園快捷身份體驗平台(測試)", Toast.LENGTH_SHORT).show()
            simulateFirebaseLoginForNow()
        }
    }

    private fun simulateFirebaseLoginForNow() {
        val email = "12345678@me.mcu.edu.tw"
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("isLoggedIn", true)
            .putString("currentUserEmail", email)
            .putString("userEmail", email)
            .apply()

        setupCurrentUser(email)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
>>>>>>> origin/master
    }

    private fun setupCurrentUser(email: String) {
        val studentId = email.substringBefore("@")
        BookRepository.currentUser = BookRepository.currentUser.copy(
            studentId = studentId,
            email = email,
            name = studentId
        )
    }
}