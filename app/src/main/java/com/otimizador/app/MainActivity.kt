package com.otimizador.app

import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var keyInput: EditText
    private lateinit var btnMax: Button
    private lateinit var btnNormal: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        status = TextView(this).apply { text = "Coloca a key pra liberar" }
        keyInput = EditText(this).apply { hint = "Key" }
        val btnKey = Button(this).apply { text = "Entrar" }
        btnMax = Button(this).apply { text = "Passar replay Free Fire Max"; isEnabled = false }
        btnNormal = Button(this).apply { text = "Passar replay Free Fire Normal"; isEnabled = false }

        layout.addView(status); layout.addView(keyInput); layout.addView(btnKey)
        layout.addView(btnMax); layout.addView(btnNormal)
        setContentView(layout)

        btnKey.setOnClickListener {
            if (keyInput.text.toString().trim() == "Replay") {
                pedirShizuku()
            } else status.text = "Key errada"
        }
        btnMax.setOnClickListener {
            rodar("mkdir -p /sdcard/Android/data/com.dts.freefireth/files/MReplays/ && cp -r /sdcard/Android/data/com.dts.freefiremax/files/MReplays/. /sdcard/Android/data/com.dts.freefireth/files/MReplays/ && echo OK")
        }
        btnNormal.setOnClickListener {
            rodar("mkdir -p /sdcard/Android/data/com.dts.freefiremax/files/MReplays/ && cp -r /sdcard/Android/data/com.dts.freefireth/files/MReplays/. /sdcard/Android/data/com.dts.freefiremax/files/MReplays/ && echo OK")
        }
    }

    private fun pedirShizuku() {
        if (!Shizuku.pingBinder()) { status.text = "Shizuku nao ta ligado"; return }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) liberar()
        else Shizuku.requestPermission(0)
    }

    private val listener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        runOnUiThread {
            if (grantResult == PackageManager.PERMISSION_GRANTED) liberar()
            else status.text = "Permissao do Shizuku negada"
        }
    }

    override fun onStart() { super.onStart(); Shizuku.addRequestPermissionResultListener(listener) }
    override fun onStop() { super.onStop(); Shizuku.removeRequestPermissionResultListener(listener) }

    private fun liberar() {
        status.text = "Liberado, escolhe pra onde passar"
        btnMax.isEnabled = true
        btnNormal.isEnabled = true
    }

    private fun rodar(cmd: String) {
        status.text = "Passando..."
        Thread {
            try {
                val method = Shizuku::class.java.getDeclaredMethod(
                    "newProcess",
                    Array<String>::class.java,
                    Array<String>::class.java,
                    String::class.java
                )
                method.isAccessible = true
                val p = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as java.lang.Process
                val out = BufferedReader(InputStreamReader(p.inputStream)).readText()
                val err = BufferedReader(InputStreamReader(p.errorStream)).readText()
                p.waitFor()
                runOnUiThread { status.text = if (out.contains("OK")) "Replay passado!" else "Erro: $err $out" }
            } catch (e: Exception) {
                runOnUiThread { status.text = "Erro: ${e.message}" }
            }
        }.start()
    }
}
