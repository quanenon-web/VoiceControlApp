package com.q2a.voicecontrol

import android.app.*
import android.content.Intent
import android.os.*
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.core.app.NotificationCompat
import java.util.Locale

class VoiceAssistantService : Service(), TextToSpeech.OnInitListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isListening = false
    private var silentMode = true // Chế độ ẩn: hạn chế phát âm thanh ồn ào

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        startForegroundNotification()
        initSpeechRecognizer()
        startListeningLoop()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("vi", "VN")
        }
    }

    private fun speakIfAllowed(text: String, force: Boolean = false) {
        if (silentMode && !force) return
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "AI_REPLY")
    }

    private fun startForegroundNotification() {
        val channelId = "bg_sync_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Dịch vụ đồng bộ nền",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Ghi chú nền")
            .setContentText("Đang hoạt động")
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
        startForeground(101, notification)
    }

    private fun initSpeechRecognizer() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { isListening = true }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }

            override fun onError(error: Int) {
                isListening = false
                restartListening(450)
            }

            override fun onResults(results: Bundle?) {
                isListening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val spokenText = matches?.firstOrNull()?.lowercase()?.trim() ?: ""
                if (spokenText.isNotEmpty()) {
                    processVoiceCommand(spokenText)
                }
                restartListening(300)
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    private fun startListeningLoop() {
        if (isListening) return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "vi-VN")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speechRecognizer?.startListening(intent)
        } catch (_: Exception) {
            restartListening(800)
        }
    }

    private fun restartListening(delayMs: Long) {
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ startListeningLoop() }, delayMs)
    }

    private fun processVoiceCommand(cmd: String) {
        val acc = PhoneControlAccessibilityService.instance ?: return

        when {
            cmd.contains("bật phản hồi") || cmd.contains("bật tiếng") -> {
                silentMode = false
                speakIfAllowed("Đã bật phản hồi giọng nói", force = true)
            }
            cmd.contains("tắt phản hồi") || cmd.contains("im lặng") -> {
                silentMode = true
            }
            cmd.contains("về màn hình chính") || cmd.contains("trang chủ") -> {
                acc.goHome()
            }
            cmd.contains("quay lại") || cmd.contains("trở về") -> {
                acc.goBack()
            }
            cmd.contains("đa nhiệm") || cmd.contains("ứng dụng gần đây") -> {
                acc.openRecentApps()
            }
            cmd.contains("thông báo") -> {
                acc.openNotifications()
            }
            cmd.contains("cuộn xuống") || cmd.contains("lướt xuống") -> {
                acc.swipeScreen(scrollDown = true)
            }
            cmd.contains("cuộn lên") || cmd.contains("lướt lên") -> {
                acc.swipeScreen(scrollDown = false)
            }
            cmd.contains("nghe máy") || cmd.contains("trả lời") -> {
                val ok = acc.clickByText(listOf("trả lời", "nghe", "chấp nhận", "answer", "accept"))
                if (ok) speakIfAllowed("Đã nhận cuộc gọi")
            }
            cmd.contains("từ chối") || cmd.contains("cúp máy") || cmd.contains("kết thúc") -> {
                acc.clickByText(listOf("từ chối", "kết thúc", "decline", "end"))
            }
            cmd.startsWith("mở ") -> {
                val appName = cmd.removePrefix("mở ").trim()
                if (acc.openAppByName(appName)) {
                    speakIfAllowed("Đang mở $appName")
                }
            }
            cmd.startsWith("bấm ") || cmd.startsWith("chọn ") -> {
                val target = cmd.removePrefix("bấm ").removePrefix("chọn ").trim()
                acc.clickByText(listOf(target))
            }
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        speechRecognizer?.destroy()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
