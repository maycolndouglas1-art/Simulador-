package com.amigoai.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {
    private var selectedAvatar = "Lucas"
    private var selectedLanguage = "🇧🇷 Português brasileiro"
    private var targetCode = "pt"
    private lateinit var status: TextView
    private lateinit var heardText: TextView
    private lateinit var translatedText: TextView
    private lateinit var previewView: PreviewView
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var translator: Translator? = null

    private val permissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.CAMERA] == true) startCamera()
        if (result[Manifest.permission.RECORD_AUDIO] == true) status.text = "Microfone autorizado. Toque em FALAR."
        if (result[Manifest.permission.CAMERA] != true) status.text = "Autorize a câmera nas permissões do Android."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 12, 35)
        window.navigationBarColor = Color.rgb(18, 12, 35)
        tts = TextToSpeech(this, this)
        setContentView(buildScreen())
        permissionRequest.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    private fun buildScreen(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(18, 24, 18, 20)
            setBackgroundColor(Color.rgb(18, 12, 35))
        }
        root.addView(text("AMIGO AI", 30f, Color.WHITE, true))
        root.addView(text("Avatar: $selectedAvatar", 16f, Color.WHITE, true))
        val avatarRow = LinearLayout(this).apply { gravity = Gravity.CENTER }
        listOf("Lucas", "Alex", "Fernanda", "Patrícia").forEach { name ->
            avatarRow.addView(button(name) {
                selectedAvatar = name
                status.text = "Avatar selecionado: $name (avatar animado será integrado depois)"
            }, LinearLayout.LayoutParams(0, 48, 1f))
        }
        root.addView(avatarRow)
        root.addView(text("IDIOMA DE DESTINO", 13f, Color.rgb(190, 150, 255), true))
        listOf(
            "🇧🇷 Português brasileiro" to "pt",
            "🇵🇹 Português europeu" to "pt",
            "🇨🇳 Mandarim" to "zh",
            "🇨🇦 Inglês canadense" to "en",
            "🇬🇧 Inglês britânico" to "en"
        ).forEach { (label, code) ->
            root.addView(button(label) {
                selectedLanguage = label
                targetCode = code
                closeTranslator()
                status.text = "Destino: $label. O modelo será baixado quando necessário."
            }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 44))
        }

        previewView = PreviewView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 220
            ).apply { setMargins(0, 10, 0, 8) }
        }
        root.addView(previewView)
        root.addView(button("ATIVAR CÂMERA") { ensurePermissions(); startCamera() })
        root.addView(button("🎙 FALAR EM PORTUGUÊS") { startListening() })
        heardText = text("Você disse: —", 14f, Color.WHITE, false)
        translatedText = text("Tradução: —", 16f, Color.rgb(210, 190, 255), true)
        root.addView(heardText)
        root.addView(translatedText)
        root.addView(button("🔊 OUVIR TRADUÇÃO") {
            val phrase = translatedText.text.toString().removePrefix("Tradução: ").trim()
            if (phrase.isNotBlank() && phrase != "—") speak(phrase)
        })
        status = text("Preparando câmera e microfone…", 12f, Color.LTGRAY, false)
        root.addView(status)
        root.addView(text(
            "Protótipo: a fala é reconhecida em português e traduzida para o idioma selecionado. A tradução inversa e o uso sobre outros apps ainda não estão implementados.",
            11f, Color.LTGRAY, false
        ))
        return root
    }

    private fun ensurePermissions() {
        val missing = arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            .filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) permissionRequest.launch(missing.toTypedArray())
    }

    private fun startCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ensurePermissions(); return
        }
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview)
                status.text = "Câmera frontal ativa."
            } catch (e: Exception) {
                status.text = "Não foi possível iniciar a câmera: ${e.localizedMessage}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun startListening() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ensurePermissions(); return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            status.text = "Reconhecimento de voz não disponível neste aparelho."; return
        }
        speechRecognizer?.destroy()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) { status.text = "Pode falar em português…" }
                override fun onBeginningOfSpeech() { status.text = "Ouvindo…" }
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { status.text = "Processando sua fala…" }
                override fun onError(error: Int) { status.text = "Não consegui reconhecer. Tente novamente. Código: $error" }
                override fun onResults(results: Bundle?) {
                    val phrase = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                    heardText.text = "Você disse: $phrase"
                    translate(phrase)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "pt-BR")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "pt-BR")
            }
            startListening(intent)
        }
    }

    private fun translate(phrase: String) {
        if (phrase.isBlank()) return
        if (targetCode == "pt") {
            translatedText.text = "Tradução: $phrase"
            status.text = "O idioma escolhido já é português."
            return
        }
        val options = TranslatorOptions.Builder()
            .setSourceLanguage("pt")
            .setTargetLanguage(targetCode)
            .build()
        translator?.close()
        translator = Translation.getClient(options)
        status.text = "Baixando/preparando modelo de tradução…"
        translator?.downloadModelIfNeeded()
            ?.addOnSuccessListener {
                translator?.translate(phrase)
                    ?.addOnSuccessListener { translated ->
                        translatedText.text = "Tradução: $translated"
                        status.text = "Tradução concluída para $selectedLanguage."
                    }
                    ?.addOnFailureListener { status.text = "Falha na tradução: ${it.localizedMessage}" }
            }
            ?.addOnFailureListener { status.text = "Não foi possível baixar o modelo. Verifique a internet." }
    }

    private fun speak(phrase: String) {
        val locale = when (targetCode) {
            "zh" -> Locale.SIMPLIFIED_CHINESE
            "en" -> if (selectedLanguage.contains("canadense")) Locale.CANADA else Locale.UK
            else -> if (selectedLanguage.contains("europeu")) Locale("pt", "PT") else Locale("pt", "BR")
        }
        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            status.text = "Voz desse idioma não instalada ou não suportada neste aparelho."
            return
        }
        tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "amigo-ai-translation")
    }

    override fun onInit(result: Int) {
        if (result == TextToSpeech.SUCCESS) statusSafe("Voz pronta.")
    }

    private fun statusSafe(message: String) {
        if (::status.isInitialized) status.text = message
    }

    private fun closeTranslator() {
        translator?.close()
        translator = null
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(4, 6, 4, 6)
        }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply { text = label; isAllCaps = false; setOnClickListener { action() } }

    override fun onDestroy() {
        speechRecognizer?.destroy()
        translator?.close()
        tts?.shutdown()
        super.onDestroy()
    }
}
