package com.fpsturbo.engine

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val pageBackground = Color.rgb(13, 18, 30)
    private val accent = Color.rgb(60, 190, 130)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderScreen()
    }

    private fun renderScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 42, 28, 28)
            setBackgroundColor(pageBackground)
        }
        val title = TextView(this).apply {
            text = "FPS TURBO ENGINE"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "Central de ferramentas para jogos"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 28)
        }
        root.addView(subtitle, matchWrap())

        val status = TextView(this).apply {
            text = "BASE INICIAL\nAplicativo leve • Diagnóstico • Atalhos"
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(18, 22, 18, 22)
            setBackgroundColor(Color.rgb(27, 37, 53))
        }
        root.addView(status, matchWrap())
        addGameButton(root, "ABRIR FREE FIRE", "com.dts.freefireth")
        addGameButton(root, "ABRIR FREE FIRE MAX", "com.dts.freefiremax")

        val diagnostics = TextView(this).apply {
            text = "INFORMAÇÕES DO DISPOSITIVO\n\nFabricante: ${Build.MANUFACTURER}\nModelo: ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}\nAPI: ${Build.VERSION.SDK_INT}"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(18, 24, 18, 12)
        }
        root.addView(diagnostics, matchWrap())

        val note = TextView(this).apply {
            text = "Mais recursos serão adicionados em etapas. O resultado de FPS depende do aparelho e do jogo."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun addGameButton(root: LinearLayout, label: String, packageName: String) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { launchGame(packageName) }
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 14 }
        root.addView(button, params)
    }

    private fun launchGame(packageName: String) {
        val launchIntent: Intent? = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            Toast.makeText(this, "Jogo não encontrado neste dispositivo.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(launchIntent)
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir o jogo.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )
}
