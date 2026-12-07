package com.example.finaltext

import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.finaltext.data.DatabaseHelper
import com.example.finaltext.databinding.FragmentFocusTimerBinding

class FocusTimerFragment : Fragment() {

    private var _binding: FragmentFocusTimerBinding? = null
    private val binding get() = _binding!!
    private var countDownTimer: CountDownTimer? = null
    private var isTimerRunning = false
    private var totalTimerMillis: Long = 25 * 60 * 1000L
    private var remainingMillis: Long = 25 * 60 * 1000L
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var studentId: String
    private var pageStartTime: Long = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFocusTimerBinding.inflate(inflater, container, false)
        dbHelper = DatabaseHelper(requireContext())
        val prefs = requireActivity().getSharedPreferences("CampusBookPrefs", Context.MODE_PRIVATE)
        val email = prefs.getString("currentUserEmail", "12345678@me.mcu.edu.tw") ?: "12345678@me.mcu.edu.tw"
        studentId = email.substringBefore("@")
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateDisplay()
        updateTotalFocusStats()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        pageStartTime = System.currentTimeMillis()
    }
    
    override fun onPause() {
        super.onPause()
        val duration = (System.currentTimeMillis() - pageStartTime) / 1000
        dbHelper.logPageUsage("Timer_Page", duration)
    }

    private fun setupListeners() {
        binding.btn15Min.setOnClickListener {
            resetTimer(15 * 60 * 1000L)
            Toast.makeText(requireContext(), "切換至 15 分鐘專注", Toast.LENGTH_SHORT).show()
        }

        binding.btn25Min.setOnClickListener {
            resetTimer(25 * 60 * 1000L)
            Toast.makeText(requireContext(), "切換至 25 分鐘番茄鐘", Toast.LENGTH_SHORT).show()
        }

        binding.btn45Min.setOnClickListener {
            resetTimer(45 * 60 * 1000L)
            Toast.makeText(requireContext(), "切換至 45 分鐘專注", Toast.LENGTH_SHORT).show()
        }

        binding.btnCustomMin.setOnClickListener {
            showCustomTimeDialog()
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

    private fun showCustomTimeDialog() {
        val input = EditText(requireContext()).apply {
            hint = "請輸入分鐘數 (1 - 180)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        AlertDialog.Builder(requireContext())
            .setTitle("自訂專注時間")
            .setView(input)
            .setPositiveButton("確定") { _, _ ->
                val text = input.text.toString().trim()
                val mins = text.toIntOrNull() ?: 25
                val clampedMins = mins.coerceIn(1, 180)
                resetTimer(clampedMins * 60 * 1000L)
                Toast.makeText(requireContext(), "已設定為 $clampedMins 分鐘", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("取消", null)
            .show()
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
                
                // 寫入本地 SQLite
                dbHelper.addFocusRecord(studentId, addedMinutes)
                updateTotalFocusStats()

                // 播放音效與震動
                playAlarmAndVibrate()

                // 彈出提示對話框
                AlertDialog.Builder(requireContext())
                    .setTitle("專注時間結束！")
                    .setMessage("恭喜完成！已累計 $addedMinutes 分鐘專注時數至個人中心。")
                    .setPositiveButton("確定", null)
                    .show()
            }
        }.start()

        isTimerRunning = true
        binding.btnStartPause.text = "暫停專注"
        Toast.makeText(requireContext(), "專注計時已開始", Toast.LENGTH_SHORT).show()
    }

    private fun playAlarmAndVibrate() {
        try {
            val notification = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val r = RingtoneManager.getRingtone(requireContext(), notification)
            r.play()
        } catch (_: Exception) {}

        try {
            val vibrator = requireContext().getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(2000, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(2000)
            }
        } catch (_: Exception) {}
    }

    private fun pauseTimer() {
        countDownTimer?.cancel()
        isTimerRunning = false
        binding.btnStartPause.text = "繼續專注"
        Toast.makeText(requireContext(), "專注已暫停", Toast.LENGTH_SHORT).show()
    }

    private fun stopTimer() {
        val spentMillis = totalTimerMillis - remainingMillis
        val spentMinutes = (spentMillis / (1000 * 60)).toInt()
        if (spentMinutes > 0) {
            dbHelper.addFocusRecord(studentId, spentMinutes)
            updateTotalFocusStats()
            Toast.makeText(requireContext(), "已採計專注 $spentMinutes 分鐘", Toast.LENGTH_SHORT).show()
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
        val totalMins = dbHelper.getTotalFocusMinutes(studentId)
        val hours = totalMins / 60
        val mins = totalMins % 60
        binding.tvTotalFocusTime.text = "今日累計專注：${hours} 小時 ${mins} 分鐘"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        _binding = null
    }
}