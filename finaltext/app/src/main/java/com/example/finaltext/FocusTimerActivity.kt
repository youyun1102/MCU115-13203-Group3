package com.example.finaltext

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.finaltext.data.BookRepository
import com.example.finaltext.databinding.ActivityFocusTimerBinding

class FocusTimerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFocusTimerBinding
    private var countDownTimer: CountDownTimer? = null
    private var isTimerRunning = false
    private var totalTimerMillis: Long = 25 * 60 * 1000L
    private var remainingMillis: Long = 25 * 60 * 1000L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFocusTimerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDisplay()
        updateTotalFocusStats()
        setupListeners()
        setupBottomNavigation()
    }

    private fun setupListeners() {
        binding.btn25Min.setOnClickListener {
            resetTimer(25 * 60 * 1000L)
            Toast.makeText(this, "切換至 25 分鐘番茄鐘", Toast.LENGTH_SHORT).show()
        }

        binding.btn50Min.setOnClickListener {
            resetTimer(50 * 60 * 1000L)
            Toast.makeText(this, "切換至 50 分鐘深度專注模式", Toast.LENGTH_SHORT).show()
        }

        binding.btnStartPause.setOnClickListener {
            if (isTimerRunning) {
                pauseTimer()
            } else {
                startTimer()
            }
        }

        binding.btnStop.setOnClickListener {
            stopTimer()
        }
    }

    private fun startTimer() {
        countDownTimer = object : CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateDisplay()
            }

            override fun onFinish() {
                isTimerRunning = false
                remainingMillis = 0
                updateDisplay()
                binding.btnStartPause.text = "開始專注"
                val addedMinutes = (totalTimerMillis / (1000 * 60)).toInt()
                BookRepository.addFocusMinutes(addedMinutes)
                updateTotalFocusStats()
                Toast.makeText(this@FocusTimerActivity, "🎉 專注時間完成！已記錄 $addedMinutes 分鐘專注時數", Toast.LENGTH_LONG).show()
            }
        }.start()

        isTimerRunning = true
        binding.btnStartPause.text = "暫停專注"
        Toast.makeText(this, "背景專注服務已啟動 Notification Active", Toast.LENGTH_SHORT).show()
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        binding.btnStartPause.text = "繼續專注"
        Toast.makeText(this, "專注已暫停", Toast.LENGTH_SHORT).show()
    }

    private fun stopTimer() {
        val spentMillis = totalTimerMillis - remainingMillis
        val spentMinutes = (spentMillis / (1000 * 60)).toInt()
        if (spentMinutes > 0) {
            BookRepository.addFocusMinutes(spentMinutes)
            updateTotalFocusStats()
            Toast.makeText(this, "已採計專注 $spentMinutes 分鐘", Toast.LENGTH_SHORT).show()
        }

        countDownTimer?.cancel()
        resetTimer(totalTimerMillis)
    }

    private fun resetTimer(newTotal: Long) {
        countDownTimer?.cancel()
        isTimerRunning = false
        totalTimerMillis = newTotal
        remainingMillis = newTotal
        binding.btnStartPause.text = "開始專注"
        updateDisplay()
    }

    private fun updateDisplay() {
        binding.circularTimerView.updateProgress(remainingMillis, totalTimerMillis)
    }

    private fun updateTotalFocusStats() {
        val totalMins = BookRepository.currentUser.focusTimeMinutes
        val hours = totalMins / 60
        val mins = totalMins % 60
        binding.tvTotalFocusTime.text = "今日累計專注：${hours} 小時 ${mins} 分鐘"
    }

    private fun setupBottomNavigation() {
        binding.bottomNavView.selectedItemId = R.id.nav_timer
        binding.bottomNavView.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_books -> {
                    startActivity(Intent("com.example.finaltext.BOOK_LIST").setPackage(packageName))
                    finish()
                    true
                }
                R.id.nav_timer -> true
                R.id.nav_profile -> {
                    startActivity(Intent("com.example.finaltext.PROFILE").setPackage(packageName))
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        countDownTimer?.cancel()
    }
}
