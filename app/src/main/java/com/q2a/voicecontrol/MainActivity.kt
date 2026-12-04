package com.q2a.voicecontrol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private var secretTapCount = 0
    private var lastTapTime = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Giao diện ngụy trang tối giản kiểu sổ ghi chú nền tối
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#07090D"))
            setPadding(48, 72, 48, 48)
        }

        val headerTitle = TextView(this).apply {
            text = "Ghi chú nhanh"
            setTextColor(Color.parseColor("#64748B"))
            textSize = 16f
            setOnClickListener {
                val now = System.currentTimeMillis()
                if (now - lastTapTime < 1500) {
                    secretTapCount++
                } else {
                    secretTapCount = 1
                }
                lastTapTime = now
                if (secretTapCount >= 3) {
                    secretTapCount = 0
                    toggleControlPanel(findViewById(1001))
                }
            }
        }

        val fakeNoteInput = EditText(this).apply {
            hint = "Nhập ghi chú..."
            setHintTextColor(Color.parseColor("#334155"))
            setTextColor(Color.parseColor("#94A3B8"))
            setBackgroundColor(Color.parseColor("#0E131B"))
            setPadding(32, 32, 32, 32)
            minLines = 5
            gravity = Gravity.TOP
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 32
                bottomMargin = 32
            }
            layoutParams = lp
        }

        // Bảng điều khiển quyền & khởi chạy dịch vụ ẩn (chạm 3 lần vào tiêu đề để ẩn/hiện)
        val controlPanel = LinearLayout(this).apply {
            id = 1001
            orientation = LinearLayout.VERTICAL
            visibility = View.VISIBLE
        }

        val btnPerm = createDarkButton("1. Cấp quyền Micro & Thông báo") {
            val perms = mutableListOf(Manifest.permission.RECORD_AUDIO)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            ActivityCompat.requestPermissions(this, perms.toTypedArray(), 1)
        }

        val btnAcc = createDarkButton("2. Bật quyền Trợ năng (Accessibility)") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        val btnStart = createDarkButton("3. Kích hoạt dịch vụ chạy ẩn") {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(this, "Vui lòng cấp quyền Micro trước", Toast.LENGTH_SHORT).show()
                return@createDarkButton
            }
            val serviceIntent = Intent(this, VoiceAssistantService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
            Toast.makeText(this, "Đã kích hoạt chạy ẩn", Toast.LENGTH_SHORT).show()
        }

        val hintText = TextView(this).apply {
            text = "Mẹo: Chạm 3 lần vào chữ 'Ghi chú nhanh' phía trên để ẩn/hiện bảng cài đặt này."
            setTextColor(Color.parseColor("#475569"))
            textSize = 12f
            setPadding(0, 24, 0, 0)
        }

        controlPanel.addView(btnPerm)
        controlPanel.addView(btnAcc)
        controlPanel.addView(btnStart)
        controlPanel.addView(hintText)

        rootLayout.addView(headerTitle)
        rootLayout.addView(fakeNoteInput)
        rootLayout.addView(controlPanel)

        setContentView(rootLayout)
    }

    private fun toggleControlPanel(panel: View?) {
        panel ?: return
        panel.visibility = if (panel.visibility == View.VISIBLE) View.GONE else View.VISIBLE
    }

    private fun createDarkButton(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.parseColor("#CBD5E1"))
            setBackgroundColor(Color.parseColor("#1E293B"))
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 16
            }
            layoutParams = lp
            setOnClickListener { onClick() }
        }
    }
}
