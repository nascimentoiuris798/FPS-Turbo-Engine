package com.fpsturbo.engine

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val accent = Color.rgb(117, 240, 0)
    private val background = Color.rgb(10, 15, 25)
    private val panel = Color.rgb(22, 32, 47)
    private lateinit var shizukuStatus: TextView
    private lateinit var profileStatus: TextView
    private lateinit var recommendation: TextView
    private var selectedProfile = "Desempenho"

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == SHIZUKU_REQUEST_CODE) {
            refreshShizukuStatus()
            Toast.makeText(this, if (grantResult == PackageManager.PERMISSION_GRANTED) "Permissão Shizuku concedida." else "Permissão não concedida.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedProfile = getPreferences(MODE_PRIVATE).getString(KEY_PROFILE, "Desempenho") ?: "Desempenho"
        Shizuku.addRequestPermissionResultListener(permissionListener)
        renderScreen()
    }

    override fun onResume() {
        super.onResume()
        if (::shizukuStatus.isInitialized) refreshShizukuStatus()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }

    private fun renderScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 28)
            setBackgroundColor(Color.rgb(10, 15, 25))
        }
        val scroll = ScrollView(this).apply { addView(root) }

        root.addView(TextView(this).apply {
            text = "FPS TURBO ENGINE"
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "CONTROLE • DESEMPENHO • GAMING"
            textSize = 11f
            letterSpacing = 0.16f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setPadding(0, 7, 0, 22)
        }, matchWrap())

        addSection(root, "PERFIL DE DESEMPENHO")
        profileStatus = TextView(this).apply {
            textSize = 17f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 8)
            setBackgroundColor(panel)
        }
        root.addView(profileStatus, matchWrap())
        recommendation = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(16, 4, 16, 16)
            setBackgroundColor(panel)
        }
        root.addView(recommendation, matchWrap())
        addButton(root, "⚡  ALTO DESEMPENHO", Color.rgb(45, 105, 55)) { selectProfile("Desempenho") }
        addButton(root, "◈  EQUILIBRADO", Color.rgb(42, 78, 112)) { selectProfile("Equilibrado") }
        addButton(root, "♧  ECONOMIA DE ENERGIA", Color.rgb(75, 76, 83)) { selectProfile("Economia") }
        addButton(root, "PREPARAR SESSÃO DE JOGO", accent) {
            getPreferences(MODE_PRIVATE).edit().putString(KEY_PROFILE, selectedProfile).apply()
            Toast.makeText(this, "Perfil $selectedProfile selecionado para esta sessão.", Toast.LENGTH_LONG).show()
            updateProfileView()
        }

        addSection(root, "SHIZUKU • AUTORIZAÇÃO")
        shizukuStatus = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(panel)
        }
        root.addView(shizukuStatus, matchWrap())
        addButton(root, "VERIFICAR CONEXÃO", Color.rgb(42, 78, 112)) { refreshShizukuStatus() }
        addButton(root, "CONCEDER PERMISSÃO SHIZUKU", accent) { requestShizukuPermission() }

        addSection(root, "MONITOR DO APARELHO")
        val diagnostics = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(panel)
        }
        root.addView(diagnostics, matchWrap())
        addButton(root, "ATUALIZAR MONITOR", Color.rgb(42, 78, 112)) { diagnostics.text = buildDiagnostics() }
        diagnostics.text = buildDiagnostics()

        addSection(root, "INICIAR JOGO")
        addButton(root, "ABRIR FREE FIRE", accent) { launchGame("com.dts.freefireth") }
        addButton(root, "ABRIR FREE FIRE MAX", accent) { launchGame("com.dts.freefiremax") }

        root.addView(TextView(this).apply {
            text = "Os perfis organizam recomendações e a preparação da sessão dentro do app. Eles não alteram automaticamente limites térmicos, CPU/GPU ou configurações do jogo. O FPS real depende do aparelho e do próprio jogo."
            textSize = 11f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 0)
        }, matchWrap())
        setContentView(scroll)
        updateProfileView()
        refreshShizukuStatus()
    }

    private fun selectProfile(profile: String) {
        selectedProfile = profile
        updateProfileView()
        getPreferences(MODE_PRIVATE).edit().putString(KEY_PROFILE, profile).apply()
    }

    private fun updateProfileView() {
        if (!::profileStatus.isInitialized) return
        profileStatus.text = "PERFIL ATUAL: $selectedProfile"
        recommendation.text = when (selectedProfile) {
            "Desempenho" -> "Priorize gráficos suaves, feche apps que não usa e evite jogar com o aparelho muito quente. Use o modo de jogo do fabricante, se disponível."
            "Equilibrado" -> "Boa opção para sessões longas: mantenha qualidade gráfica moderada e acompanhe o aquecimento e a bateria."
            else -> "Reduza brilho e qualidade gráfica, encerre apps em segundo plano e faça pausas para preservar a bateria."
        }
    }

    private fun addSection(root: LinearLayout, label: String) {
        root.addView(TextView(this).apply {
            text = label
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accent)
            setPadding(2, 24, 2, 10)
        }, matchWrap())
    }

    private fun addButton(root: LinearLayout, label: String, color: Int, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 14f
            setTextColor(if (color == accent) Color.BLACK else Color.WHITE)
            setBackgroundColor(color)
            setOnClickListener { action() }
        }
        root.addView(button, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 8 })
    }

    private fun refreshShizukuStatus() {
        val installed = try {
            packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        } catch (_: Exception) { false }
        val connected = try { Shizuku.pingBinder() } catch (_: Exception) { false }
        val granted = try {
            connected && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) { false }
        shizukuStatus.text = when {
            !installed -> "Shizuku não instalado. Instale o app oficial e inicie o serviço."
            !connected -> "Shizuku instalado, mas o serviço não está ativo."
            granted -> "● CONECTADO E AUTORIZADO"
            else -> "Serviço conectado. Falta autorizar este aplicativo."
        }
    }

    private fun requestShizukuPermission() {
        try {
            if (!Shizuku.pingBinder()) {
                Toast.makeText(this, "Inicie o serviço no aplicativo Shizuku primeiro.", Toast.LENGTH_LONG).show()
                refreshShizukuStatus()
                return
            }
            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "O aplicativo já está autorizado.", Toast.LENGTH_SHORT).show()
                refreshShizukuStatus()
                return
            }
            Shizuku.requestPermission(SHIZUKU_REQUEST_CODE)
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível solicitar a permissão. Verifique o Shizuku.", Toast.LENGTH_LONG).show()
        }
    }

    private fun buildDiagnostics(): String {
        val memory = ActivityManager.MemoryInfo()
        (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(memory)
        val power = getSystemService(POWER_SERVICE) as PowerManager
        val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (power.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> "Normal"
                PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
                PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
                PowerManager.THERMAL_STATUS_SEVERE -> "Alto"
                PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
                PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergência"
                else -> "Desconhecido"
            }
        } else "Não disponível nesta versão do Android"
        val refresh = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) display?.refreshRate ?: 0f else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.refreshRate
        }
        return "Modelo: ${Build.MANUFACTURER} ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}\nRAM livre: ${memory.availMem / (1024 * 1024)} MB\nMemória sob pressão: ${memory.lowMemory}\nTela: ${"%.0f".format(refresh)} Hz\nEstado térmico: $thermal"
    }

    private fun launchGame(packageName: String) {
        val launchIntent: Intent? = packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent == null) {
            Toast.makeText(this, "Jogo não encontrado neste dispositivo.", Toast.LENGTH_SHORT).show()
            return
        }
        try { startActivity(launchIntent) }
        catch (_: Exception) { Toast.makeText(this, "Não foi possível abrir o jogo.", Toast.LENGTH_SHORT).show() }
    }

    private fun matchWrap() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

    companion object {
        private const val SHIZUKU_REQUEST_CODE = 4102
        private const val KEY_PROFILE = "performance_profile"
    }
}
