package com.sameja.assistant

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.os.Build
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.core.app.NotificationCompat
import java.util.Locale

class VoiceService : Service(), RecognitionListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ready = false
    private var torchOn = false
    private val channelId = "sameja_voice"

    override fun onCreate() {
        super.onCreate()
        createChannel()
        startForeground(1, notification("Sameja آواز سننے کے لیے تیار ہے"))
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val ur = tts?.setLanguage(Locale("ur", "PK"))
                ready = ur != TextToSpeech.LANG_MISSING_DATA && ur != TextToSpeech.LANG_NOT_SUPPORTED
            }
        }
        if (SpeechRecognizer.isRecognitionAvailable(this)) {
            recognizer = SpeechRecognizer.createSpeechRecognizer(this).apply { setRecognitionListener(this@VoiceService) }
            listen()
        } else speak("اس موبائل میں وائس ریکگنیشن دستیاب نہیں")
    }

    private fun listen() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
        }
        try { recognizer?.startListening(intent) } catch (e: Exception) { Log.e("Sameja", "listen failed", e) }
    }

    override fun onResults(results: Bundle?) {
        val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.lowercase(Locale("ur", "PK")) ?: ""
        Log.d("Sameja", "Heard: $words")
        // Wake word: Say "Sameja" first, then the command.
        if (words.contains("sameja") || words.contains("سمیجا") || words.contains("سیمجا")) {
            val command = words.replace("sameja", "").replace("سمیجا", "").replace("سیمجا", "").trim()
            if (command.isBlank()) speak("جی، حکم کریں") else handleCommand(command)
        }
        listen()
    }

    private fun handleCommand(command: String) {
        when {
            command.contains("یوٹیوب") || command.contains("youtube") -> {
                speak("جی، یوٹیوب کھول رہا ہوں")
                openApp("com.google.android.youtube")
            }
            command.contains("واٹس ایپ") || command.contains("whatsapp") -> {
                speak("جی، واٹس ایپ کھول رہا ہوں")
                openApp("com.whatsapp")
            }
            command.contains("ٹارچ") || command.contains("فلیش") -> toggleTorch()
            command.contains("بند") || command.contains("سو جاؤ") -> speak("اس ورژن میں سننا بند کرنے کے لیے ایپ سے سروس روکیں")
            else -> speak("معاف کیجیے، یہ حکم ابھی سیکھا نہیں")
        }
    }

    private fun openApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch) }
        else speak("یہ ایپ موبائل میں انسٹال نہیں")
    }

    private fun toggleTorch() {
        try {
            val camera = getSystemService(CAMERA_SERVICE) as CameraManager
            val id = camera.cameraIdList.first()
            torchOn = !torchOn
            camera.setTorchMode(id, torchOn)
            speak(if (torchOn) "ٹارچ آن کر دی" else "ٹارچ بند کر دی")
        } catch (e: Exception) { speak("ٹارچ نہیں چل سکی") }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sameja_reply")
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(channelId, "Sameja Voice Assistant", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }
    private fun notification(text: String): Notification {
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, channelId).setContentTitle("Sameja AI Assistant")
            .setContentText(text).setSmallIcon(android.R.drawable.ic_btn_speak_now).setContentIntent(pi).build()
    }

    override fun onError(error: Int) { Log.w("Sameja", "recognition error $error"); listen() }
    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() {}
    override fun onPartialResults(partialResults: Bundle?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}
    override fun onDestroy() { recognizer?.destroy(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
}
