package com.amigoai.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private var selectedAvatar = "Lucas"
    private var selectedLanguage = "🇧🇷 Português brasileiro"
    private lateinit var avatarStatus: TextView
    private lateinit var languageStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 12, 35)
        window.navigationBarColor = Color.rgb(18, 12, 35)
        setContentView(buildScreen())
    }

    private fun buildScreen(): LinearLayout {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(18, 12, 35))
        }

        root.addView(text("AMIGO AI", 32f, Color.WHITE, true))
        root.addView(text("Converse com o mundo", 17f, Color.LTGRAY, false))
        root.addView(text("ESCOLHA SEU AVATAR", 14f, Color.rgb(190, 150, 255), true))

        avatarStatus = text("Avatar: $selectedAvatar", 18f, Color.WHITE, true)
        root.addView(avatarStatus)

        val avatarRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("Lucas", "Alex", "Fernanda", "Patrícia").forEach { name ->
            avatarRow.addView(button(name) {
                selectedAvatar = name
                avatarStatus.text = "Avatar: $selectedAvatar"
            }, LinearLayout.LayoutParams(0, 52, 1f).apply {
                setMargins(3, 8, 3, 8)
            })
        }
        root.addView(avatarRow)

        root.addView(text("ESCOLHA O IDIOMA", 14f, Color.rgb(190, 150, 255), true))
        languageStatus = text(selectedLanguage, 17f, Color.WHITE, true)
        root.addView(languageStatus)

        listOf(
            "🇧🇷 Português brasileiro",
            "🇵🇹 Português europeu",
            "🇨🇳 Mandarim",
            "🇨🇦 Inglês canadense",
            "🇬🇧 Inglês britânico"
        ).forEach { language ->
            root.addView(button(language) {
                selectedLanguage = language
                languageStatus.text = selectedLanguage
            }, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 50
            ).apply { setMargins(0, 4, 0, 4) })
        }

        root.addView(button("CONTINUAR") {
            languageStatus.text = "$selectedAvatar • $selectedLanguage"
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 56
        ).apply { setMargins(0, 22, 0, 8) })

        root.addView(text(
            "Protótipo inicial • câmera, tradução e voz serão integradas nas próximas etapas.",
            12f, Color.LTGRAY, false
        ))
        return root
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(4, 10, 4, 10)
        }

    private fun button(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            setOnClickListener { action() }
        }
}
