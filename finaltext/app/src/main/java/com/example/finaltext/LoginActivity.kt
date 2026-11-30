package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityLoginBinding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
                binding.btnTabLogin.setCardBackgroundColorOrVariant(true)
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

            if (!email.endsWith("@mcu.edu.tw")) {
                binding.tlEmail.error = "請使用 MCU 校園信箱 (@mcu.edu.tw)"
                Toast.makeText(this, "帳號驗證失敗：非 @mcu.edu.tw 校園信箱", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            binding.tlEmail.error = null

            if (password.length < 4) {
                binding.tlPassword.error = "密碼長度不可小於 4 位"
                return@setOnClickListener
            }

            binding.tlPassword.error = null

            val name = if (isRegisterMode) {
                binding.etName.text?.toString()?.trim()?.ifEmpty { "銘傳40036" } ?: "銘傳40036"
            } else {
                "銘傳40036"
            }

            BookRepository.currentUser = BookRepository.currentUser.copy(
                studentId = name,
                email = email,
                name = name
            )

            Toast.makeText(this, if (isRegisterMode) "註冊成功！已自動登入" else "校園信箱驗證通過，登入成功！", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, BookListActivity::class.java))
            finish()
        }

        binding.btnGuest.setOnClickListener {
            Toast.makeText(this, "以銘傳校園快捷身份體驗平台", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, BookListActivity::class.java))
            finish()
        }
    }

    private fun View.setCardBackgroundColorOrVariant(isLogin: Boolean) {
        // Aesthetic toggle hint helper
    }
}
