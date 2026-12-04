package com.example.jarvis

import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.content.Intent
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private lateinit var tts: TextToSpeech
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 60, 32, 32)
            setBackgroundColor(0xFF071526.toInt())
        }

        val title = TextView(this).apply {
            text = "CHAVEZ AI"
            textSize = 30f
            setTextColor(0xFF00D9FF.toInt())
        }

        status = TextView(this).apply {
            text = "Hello! I am Chavez."
            textSize = 18f
            setTextColor(-1)
        }

        val input = EditText(this).apply {
            hint = "Type your command..."
            setTextColor(-1)
            setHintTextColor(0xFFAAAAAA.toInt())
        }

        val ask = Button(this).apply {
            text = "ASK CHAVEZ"
            setOnClickListener {
                respond(input.text.toString())
            }
        }

        val voice = Button(this).apply {
            text = "🎙 SPEAK"
            setOnClickListener {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                intent.putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE,
                    "hi-IN"
                )
                try {
                    startActivityForResult(intent, 100)
                } catch (e: Exception) {
                    speak("Voice recognition is unavailable")
                }
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(input)
        layout.addView(ask)
        layout.addView(voice)

        setContentView(layout)
    }

    private fun respond(command: String) {
        val answer = when {
            command.isBlank() -> "Bolo, main sun raha hoon."
            command.contains("hello", true) ||
            command.contains("hi", true) ->
                "Hello! Main Chavez hoon."
            command.contains("time", true) ||
            command.contains("समय") ->
                "Abhi ka samay ${java.text.SimpleDateFormat("hh:mm a", Locale.getDefault()).format(java.util.Date())} hai."
            command.contains("youtube", true) ->
                "YouTube khol raha hoon."
            else ->
                "Main Chavez hoon. Is command ke liye AI connection abhi configure karna baaki hai."
        }

        status.text = answer
        speak(answer)

        if (command.contains("youtube", true)) {
            val intent = packageManager.getLaunchIntentForPackage("com.google.android.youtube")
            if (intent != null) startActivity(intent)
        }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chavez")
    }

    override fun onInit(statusCode: Int) {
        if (statusCode == TextToSpeech.SUCCESS) {
            tts.language = Locale("hi", "IN")
        }
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 100 && resultCode == RESULT_OK) {
            val result = data?.getStringArrayListExtra(
                RecognizerIntent.EXTRA_RESULTS
            )
            respond(result?.firstOrNull() ?: "")
        }
    }

    override fun onDestroy() {
        tts.stop()
        tts.shutdown()
        super.onDestroy()
    }
}
