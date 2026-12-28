package com.otimizador.app

import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.Gravity
import android.view.View
import android.widget.*
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var keyInput: EditText
    private lateinit var output: TextView
    private lateinit var grupoReplay: LinearLayout
    private val botoesAcao = mutableListOf<Button>()

    // Telas: principal e terminal estilo Brevent
    private lateinit var telaPrincipal: FrameLayout
    private lateinit var telaTerminal: FrameLayout
    private lateinit var terminalCmd: TextView
    private lateinit var terminalSaida: TextView
    private var ultimoCmdTerminal = ""
    private var ultimoNomeTerminal = "Max"
    private var terminalRodando = false

    // Pastas dos replays
    private val PASTA_MAX = "/sdcard/Android/data/com.dts.freefiremax/files/MReplays"
    private val PASTA_NORMAL = "/sdcard/Android/data/com.dts.freefireth/files/MReplays"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val raiz = FrameLayout(this)

        // ---------- Tela principal ----------
        telaPrincipal = FrameLayout(this)

        // Fundo: foto se existir, senão fundo escuro em degradê.
        // Usa getIdentifier para o build NÃO quebrar se bg.jpg ainda não estiver no repo.
        val bgId = resources.getIdentifier("bg", "drawable", packageName)
        if (bgId != 0) {
            val fundo = ImageView(this).apply {
                setImageResource(bgId)
                scaleType = ImageView.ScaleType.CENTER_CROP
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            val escuro = View(this).apply {
                // Preto com 65% de opacidade: a foto aparece, mas o texto fica legível
                setBackgroundColor(Color.parseColor("#A6000000"))
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            telaPrincipal.addView(fundo)
            telaPrincipal.addView(escuro)
        } else {
            val fundoEscuro = View(this).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(Color.parseColor("#232323"), Color.parseColor("#000000"))
                )
                layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            }
            telaPrincipal.addView(fundoEscuro)
        }

        val rolagem = ScrollView(this).apply {
            isFillViewport = true
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        val conteudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24), dp(36), dp(24), dp(36))
        }

        // ---------- Título ----------
        val titulo = TextView(this).apply {
            text = "PASSER"
            textSize = 38f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            letterSpacing = 0.18f
        }
        val subtitulo = TextView(this).apply {
            text = "Passer de replay  •  Free Fire"
            textSize = 15f
            setTextColor(Color.parseColor("#DDDDDD"))
        }
        val linha = View(this).apply {
            setBackgroundColor(Color.parseColor("#C62828"))
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(4)).apply {
                topMargin = dp(12)
                bottomMargin = dp(22)
            }
        }

        // ---------- Status ----------
        status = TextView(this).apply {
            text = "Coloca a key pra liberar"
            textSize = 15f
            setTextColor(Color.WHITE)
            background = fundoArredondado("#CC1E1E1E", 16f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        // ---------- Key ----------
        val rotuloKey = TextView(this).apply {
            text = "Key de acesso"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.parseColor("#EEEEEE"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(22) }
        }
        keyInput = EditText(this).apply {
            hint = "Digite a key"
            setHintTextColor(Color.parseColor("#999999"))
            setTextColor(Color.WHITE)
            textSize = 16f
            background = fundoArredondado("#CC222222", 16f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(8) }
        }
        val btnEntrar = criarBotao("Entrar", "#C62828", Color.WHITE).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply { topMargin = dp(14) }
        }

        // ---------- Grupo escondido até a key dar certo ----------
        grupoReplay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(10) }
        }

        val tituloPassar = TextView(this).apply {
            text = "Passar replay"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(14); bottomMargin = dp(10) }
        }

        val btnMax = criarBotao("Max  →  Normal", "#C62828", Color.WHITE)
        val btnNormal = criarBotao("Normal  →  Max", "#C62828", Color.WHITE)

        val tituloVer = TextView(this).apply {
            text = "Ver replays"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(16); bottomMargin = dp(10) }
        }

        val btnVerMax = criarBotao("Ver replays Max", "#2B2B2B", Color.WHITE)
        val btnVerNormal = criarBotao("Ver replays Normal", "#2B2B2B", Color.WHITE)
        val btnTerminal = criarBotao("Ver terminal", "#2B2B2B", Color.WHITE)

        val tituloSaida = TextView(this).apply {
            text = "Saída dos comandos"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(16); bottomMargin = dp(10) }
        }

        output = TextView(this).apply {
            text = "A saída dos comandos vai aparecer aqui."
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#E8E8E8"))
            background = fundoArredondado("#CC000000", 16f)
            setPadding(dp(14), dp(14), dp(14), dp(14))
            movementMethod = ScrollingMovementMethod()
            isVerticalScrollBarEnabled = true
            gravity = Gravity.TOP
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(260)
            )
        }

        grupoReplay.addView(tituloPassar)
        grupoReplay.addView(btnMax)
        grupoReplay.addView(btnNormal)
        grupoReplay.addView(tituloVer)
        grupoReplay.addView(btnVerMax)
        grupoReplay.addView(btnVerNormal)
        grupoReplay.addView(btnTerminal)
        grupoReplay.addView(tituloSaida)
        grupoReplay.addView(output)

        botoesAcao.addAll(listOf(btnMax, btnNormal, btnVerMax, btnVerNormal, btnTerminal))

        conteudo.addView(titulo)
        conteudo.addView(subtitulo)
        conteudo.addView(linha)
        conteudo.addView(status)
        conteudo.addView(rotuloKey)
        conteudo.addView(keyInput)
        conteudo.addView(btnEntrar)
        conteudo.addView(grupoReplay)

        rolagem.addView(conteudo)
        telaPrincipal.addView(rolagem)

        // ---------- Tela terminal estilo Brevent ----------
        telaTerminal = montarTerminal()
        telaTerminal.visibility = View.GONE

        raiz.addView(telaPrincipal)
        raiz.addView(telaTerminal)
        setContentView(raiz)

        // ---------- Ações ----------
        btnEntrar.setOnClickListener {
            if (keyInput.text.toString().trim() == "Replay") {
                pedirShizuku()
            } else {
                status.text = "Key errada"
            }
        }

        btnMax.setOnClickListener {
            // Origem: Max — Destino: Normal
            passarReplay(PASTA_MAX, PASTA_NORMAL, "Max → Normal")
        }
        btnNormal.setOnClickListener {
            // Origem: Normal — Destino: Max
            passarReplay(PASTA_NORMAL, PASTA_MAX, "Normal → Max")
        }

        btnVerMax.setOnClickListener {
            mostrarTerminal(
                "ls -lh $PASTA_MAX/; head -c 600 $PASTA_MAX/*.json; echo",
                "Max"
            )
        }
        btnVerNormal.setOnClickListener {
            mostrarTerminal(
                "ls -lh $PASTA_NORMAL/; head -c 600 $PASTA_NORMAL/*.json; echo",
                "Normal"
            )
        }
        btnTerminal.setOnClickListener {
            if (ultimoCmdTerminal.isNotEmpty()) {
                mostrarTerminal(ultimoCmdTerminal, ultimoNomeTerminal)
            } else {
                mostrarTerminal(
                    "ls -lh $PASTA_MAX/; head -c 600 $PASTA_MAX/*.json; echo",
                    "Max"
                )
            }
        }
    }

    // ---------- Telinha terminal estilo Brevent ----------
    // Barra superior "← Voltar | Executar comando", campo com o comando
    // e botão ▶, e abaixo um terminal preto com texto branco monospace.
    private fun montarTerminal(): FrameLayout {
        val tela = FrameLayout(this)
        tela.setBackgroundColor(Color.BLACK)

        val coluna = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        }

        // Barra superior
        val barra = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1A1A1A"))
            setPadding(dp(8), dp(10), dp(8), dp(10))
        }
        val btnVoltar = Button(this).apply {
            text = "←"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(dp(8), dp(4), dp(8), dp(4))
            setOnClickListener { voltarParaPrincipal() }
        }
        val tituloTerminal = TextView(this).apply {
            text = "Executar comando"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { leftMargin = dp(8) }
        }
        barra.addView(btnVoltar)
        barra.addView(tituloTerminal)

        // Linha do comando + botão play
        val linhaCmd = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#222222"))
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        terminalCmd = TextView(this).apply {
            text = ""
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.WHITE)
            layoutParams = LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.WRAP_CONTENT,
                1f
            )
        }
        val btnPlay = Button(this).apply {
            text = "▶"
            textSize = 18f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.TRANSPARENT)
            setPadding(dp(12), dp(4), dp(4), dp(4))
            setOnClickListener {
                if (ultimoCmdTerminal.isNotEmpty()) {
                    mostrarTerminal(ultimoCmdTerminal, ultimoNomeTerminal)
                }
            }
        }
        linhaCmd.addView(terminalCmd)
        linhaCmd.addView(btnPlay)

        // Terminal: texto branco, monospace, rolável
        terminalSaida = TextView(this).apply {
            text = ""
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.parseColor("#E8E8E8"))
            setBackgroundColor(Color.BLACK)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            movementMethod = ScrollingMovementMethod()
            isVerticalScrollBarEnabled = true
            gravity = Gravity.TOP
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val rodape = TextView(this).apply {
            text = "Toque em ← para voltar"
            textSize = 12f
            setTextColor(Color.parseColor("#888888"))
            setBackgroundColor(Color.BLACK)
            setPadding(dp(12), dp(8), dp(12), dp(12))
        }

        coluna.addView(barra)
        coluna.addView(linhaCmd)
        coluna.addView(terminalSaida)
        coluna.addView(rodape)
        tela.addView(coluna)
        return tela
    }

    private fun voltarParaPrincipal() {
        telaTerminal.visibility = View.GONE
        telaPrincipal.visibility = View.VISIBLE
    }

    // Abre a telinha terminal e roda o comando nela.
    private fun mostrarTerminal(cmd: String, nome: String) {
        if (terminalRodando) return
        ultimoCmdTerminal = cmd
        ultimoNomeTerminal = nome
        runOnUiThread {
            terminalCmd.text = cmd
            terminalSaida.text = ""
            telaPrincipal.visibility = View.GONE
            telaTerminal.visibility = View.VISIBLE
        }
        terminalRodando = true
        Thread {
            try {
                val r = executarComando(cmd)
                val texto = (r.second + r.third).trim()
                runOnUiThread {
                    if (texto.isEmpty()) {
                        terminalSaida.append("Pasta vazia ou sem arquivos.\n")
                    } else {
                        terminalSaida.append("$texto\n")
                    }
                    terminalSaida.append("[shproc] Process hasExited=true, exitcode=${r.first}\n")
                    rolarTerminalParaBaixo()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    terminalSaida.append("✗ Erro: ${e.message}\n")
                    terminalSaida.append("[shproc] Process hasExited=true, exitcode=1\n")
                    rolarTerminalParaBaixo()
                }
            } finally {
                terminalRodando = false
            }
        }.start()
    }

    private fun rolarTerminalParaBaixo() {
        terminalSaida.post {
            val topo = terminalSaida.layout?.getLineTop(terminalSaida.lineCount) ?: 0
            if (topo > 0) terminalSaida.scrollTo(0, topo)
        }
    }

    private fun pedirShizuku() {
        if (!Shizuku.pingBinder()) {
            status.text = "Shizuku nao ta ligado"
            return
        }
        if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) liberar()
        else Shizuku.requestPermission(0)
    }

    private val listener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
        runOnUiThread {
            if (grantResult == PackageManager.PERMISSION_GRANTED) liberar()
            else status.text = "Permissao do Shizuku negada"
        }
    }

    override fun onStart() {
        super.onStart()
        Shizuku.addRequestPermissionResultListener(listener)
    }

    override fun onStop() {
        super.onStop()
        Shizuku.removeRequestPermissionResultListener(listener)
    }

    private fun liberar() {
        status.text = "Liberado, escolhe pra onde passar"
        grupoReplay.visibility = View.VISIBLE
    }

    // ---------- Roda um comando e devolve (código, saída, erro) ----------
    // Lê a saída e o erro em paralelo, para não travar.
    private fun executarComando(cmd: String): Triple<Int, String, String> {
        val method = Shizuku::class.java.getDeclaredMethod(
            "newProcess",
            Array<String>::class.java,
            Array<String>::class.java,
            String::class.java
        )
        method.isAccessible = true
        val processo = method.invoke(null, arrayOf("sh", "-c", cmd), null, null) as java.lang.Process

        val saida = StringBuilder()
        val erro = StringBuilder()

        val tSaida = Thread {
            try {
                BufferedReader(InputStreamReader(processo.inputStream)).use { leitor ->
                    synchronized(saida) { saida.append(leitor.readText()) }
                }
            } catch (_: Exception) {
            }
        }
        val tErro = Thread {
            try {
                BufferedReader(InputStreamReader(processo.errorStream)).use { leitor ->
                    synchronized(erro) { erro.append(leitor.readText()) }
                }
            } catch (_: Exception) {
            }
        }
        tSaida.start()
        tErro.start()
        val codigo = processo.waitFor()
        tSaida.join()
        tErro.join()
        return Triple(codigo, saida.toString(), erro.toString())
    }

    private fun passarReplay(origem: String, destino: String, nome: String) {
        mostrarStatus("Passando...")
        limparSaida()
        mostrarSaida("▶ Passando replay: $nome\n")
        mostrarSaida("De: $origem\nPara: $destino\n\n")
        travarBotoes(true)
        Thread {
            try {
                // 1) A pasta de origem existe e tem alguma coisa?
                val check = executarComando("ls -A \"$origem\" 2>&1")
                if (check.first != 0) {
                    val detalhe = (check.second + check.third).trim()
                    mostrarSaida("✗ Pasta de origem não encontrada:\n$origem\n$detalhe\n")
                    mostrarStatus("Não passou: pasta de origem não encontrada.")
                    return@Thread
                }
                if (check.second.trim().isEmpty()) {
                    mostrarSaida("✗ Pasta de origem vazia, não tem replay para passar:\n$origem\n")
                    mostrarStatus("Não passou: pasta de origem vazia.")
                    return@Thread
                }

                // 2) Copia de verdade
                val cmdCp = "mkdir -p \"$destino\" && cp -r \"$origem/.\" \"$destino/\" && echo OK"
                val copia = executarComando(cmdCp)
                val textoCopia = (copia.second + copia.third).trim()
                if (textoCopia.isNotEmpty()) mostrarSaida("$textoCopia\n")

                if (copia.first != 0) {
                    mostrarSaida("✗ A cópia falhou (código ${copia.first}).\n")
                    mostrarStatus("Não passou. Veja o erro na caixa abaixo.")
                    return@Thread
                }

                // 3) Confere se chegou alguma coisa no destino — só aí diz que passou
                val ver = executarComando("ls -1 \"$destino\" 2>&1 | wc -l")
                val qtd = ver.second.trim().toIntOrNull() ?: 0
                if (qtd > 0 && copia.second.contains("OK")) {
                    mostrarSaida("\n✓ Replay passado! $qtd arquivo(s) no destino.\n")
                    mostrarStatus("Replay passado!")
                    // 4) Deu certo: abre a telinha terminal com o diagnóstico da pasta de DESTINO
                    val cmdDestino = "ls -lh \"$destino\"/; head -c 600 \"$destino\"/*.json; echo"
                    val nomeDestino = if (destino == PASTA_MAX) "Max" else "Normal"
                    runOnUiThread { mostrarTerminal(cmdDestino, nomeDestino) }
                } else {
                    mostrarSaida("\n✗ Não chegou nenhum arquivo no destino.\n")
                    mostrarStatus("Não passou. Veja o erro na caixa abaixo.")
                }
            } catch (e: Exception) {
                mostrarSaida("✗ Erro: ${e.message}\n")
                mostrarStatus("Erro: ${e.message}")
            } finally {
                travarBotoes(false)
            }
        }.start()
    }

    // Atalho antigo: agora "Ver replays" abre a telinha terminal.
    private fun verReplays(cmd: String, nome: String) {
        mostrarStatus("Procurando replays $nome...")
        mostrarTerminal(cmd, nome)
    }

    // ---------- Utilidades de tela ----------
    private fun mostrarStatus(texto: String) {
        runOnUiThread { status.text = texto }
    }

    private fun limparSaida() {
        runOnUiThread { output.text = "" }
    }

    private fun mostrarSaida(texto: String) {
        runOnUiThread {
            output.append(texto)
            if (!texto.endsWith("\n")) output.append("\n")
            output.post {
                val topo = output.layout?.getLineTop(output.lineCount) ?: 0
                if (topo > 0) output.scrollTo(0, topo)
            }
        }
    }

    private fun travarBotoes(travar: Boolean) {
        runOnUiThread { botoesAcao.forEach { it.isEnabled = !travar } }
    }

    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }

    private fun fundoArredondado(corHex: String, raio: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(raio.toInt()).toFloat()
            setColor(Color.parseColor(corHex))
        }
    }

    private fun criarBotao(texto: String, corFundoHex: String, corTexto: Int): Button {
        return Button(this).apply {
            this.text = texto
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            isAllCaps = false
            setTextColor(corTexto)
            background = fundoArredondado(corFundoHex, 16f)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(56)
            ).apply { topMargin = dp(10) }
        }
    }
}
