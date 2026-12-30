package com.fpsturbo.engine

import android.app.Activity
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val accent = Color.rgb(60, 190, 130)
    private lateinit var shizukuStatus: TextView

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
        if (requestCode == SHIZUKU_REQUEST_CODE) {
            refreshShizukuStatus()
            Toast.makeText(this, if (grantResult == PackageManager.PERMISSION_GRANTED) "Permissão Shizuku concedida." else "Permissão não concedida.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
            setPadding(24, 30, 24, 26)
            setBackgroundColor(Color.rgb(13, 18, 30))
        }
        val scroll = ScrollView(this).apply { addView(root) }
        root.addView(TextView(this).apply {
            text = "FPS TURBO ENGINE"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }, matchWrap())
        root.addView(TextView(this).apply {
            text = "Painel de desempenho e ferramentas para jogos"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 24)
        }, matchWrap())

        addSection(root, "SHIZUKU")
        shizukuStatus = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.rgb(27, 37, 53))
        }
        root.addView(shizukuStatus, matchWrap())
        addButton(root, "VERIFICAR SHIZUKU", accent) { refreshShizukuStatus() }
        addButton(root, "CONCEDER PERMISSÃO SHIZUKU", Color.rgb(48, 112, 190)) { requestShizukuPermission() }

        addSection(root, "DIAGNÓSTICO DO APARELHO")
        val diagnostics = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(Color.rgb(27, 37, 53))
        }
        root.addView(diagnostics, matchWrap())
        addButton(root, "ATUALIZAR DIAGNÓSTICO", accent) { diagnostics.text = buildDiagnostics() }
        diagnostics.text = buildDiagnostics()

        addSection(root, "ABRIR JOGO")
        addButton(root, "ABRIR FREE FIRE", accent) { launchGame("com.dts.freefireth") }
        addButton(root, "ABRIR FREE FIRE MAX", accent) { launchGame("com.dts.freefiremax") }

        root.addView(TextView(this).apply {
            text = "Esta versão verifica a conexão Shizuku e mostra dados do aparelho. Ainda não executa ajustes de sistema nem altera o jogo. Nenhum aumento de FPS é garantido."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 0)
        }, matchWrap())
        setContentView(scroll)
        refreshShizukuStatus()
    }

    private fun addSection(root: LinearLayout, label: String) {
        root.addView(TextView(this).apply {
            text = label
            textSize = 13f
            setTextColor(accent)
            setPadding(2, 24, 2, 10)
        }, matchWrap())
    }

    private fun addButton(root: LinearLayout, label: String, color: Int, action: () -> Unit) {
        val button = Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(color)
            setOnClickListener { action() }
        }
        root.addView(button, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 9 })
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
            !installed -> "Shizuku não está instalado. Instale o aplicativo oficial e inicie o serviço."
            !connected -> "Shizuku instalado, mas o serviço não está ativo. Inicie-o pelo Shizuku."
            granted -> "Conectado e autorizado. Integração pronta para a próxima etapa."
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
        val refresh = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            display?.refreshRate ?: 0f
        } else {
            @Suppress("DEPRECATION")
            windowManager.defaultDisplay.refreshRate
        }
        return "Fabricante: ${Build.MANUFACTURER}\nModelo: ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}\nMemória livre: ${memory.availMem / (1024 * 1024)} MB\nMemória baixa: ${memory.lowMemory}\nTela: ${"%.0f".format(refresh)} Hz\nTemperatura/estado térmico: $thermal"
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

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    companion object { private const val SHIZUKU_REQUEST_CODE = 4102 }
}
