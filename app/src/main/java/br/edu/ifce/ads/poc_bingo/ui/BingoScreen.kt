package br.edu.ifce.ads.poc_bingo.ui

import android.app.Activity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.edu.ifce.ads.poc_bingo.domain.BingoBoard
import br.edu.ifce.ads.poc_bingo.domain.BingoOwnedSheet
import br.edu.ifce.ads.poc_bingo.domain.BingoSheet
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoApi
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.BingoSseClient
import br.edu.ifce.ads.poc_bingo.infra.gateways.network.StreamSignal
import br.edu.ifce.ads.poc_bingo.ui.theme.XpBlack
import br.edu.ifce.ads.poc_bingo.ui.theme.XpError
import br.edu.ifce.ads.poc_bingo.ui.theme.XpFace
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWell
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private const val DefaultApi = "http://localhost:8080"

@Composable
fun BingoScreen(modifier: Modifier = Modifier) {
    val api = remember { BingoApi() }
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current as? Activity

    var gameId by rememberSaveable { mutableStateOf("") }
    var sheetsRaw by rememberSaveable { mutableStateOf("") }
    var drawnRaw by rememberSaveable { mutableStateOf("") }
    var lastNumber by rememberSaveable { mutableStateOf(-1) }
    var hasWinner by rememberSaveable { mutableStateOf(false) }
    var connection by rememberSaveable { mutableStateOf("Sem jogo") }
    var error by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf<String?>(null) }
    var announce by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf<String?>(null) }
    var about by remember { mutableStateOf(false) }
    var showOwnerDialog by rememberSaveable { mutableStateOf(false) }
    var ownerName by rememberSaveable { mutableStateOf("") }

    val sheets = remember(sheetsRaw) { sheetsRaw.toOwnedSheets() }
    val drawn = remember(drawnRaw) { drawnRaw.toIntSet() }
    val winningSheets = sheets.filter { BingoBoard.isWinning(it.sheet, drawn) }
    val shownNumber = lastNumber.takeIf { it > 0 }
    val roundOpen = gameId.isNotBlank() && !hasWinner

    LaunchedEffect(gameId) {
        if (gameId.isBlank()) {
            connection = "Sem jogo"
            return@LaunchedEffect
        }
        val url = "${DefaultApi.trim().trimEnd('/')}/api/v1/games/$gameId/events"
        while (true) {
            connection = "Conectando"
            try {
                BingoSseClient.observer(url).collect { signal ->
                    when (signal) {
                        StreamSignal.Open -> connection = "Ao vivo"
                        is StreamSignal.Failure -> connection = "Reconectando"
                        is StreamSignal.Event -> {
                            when (signal.eventName()) {
                                "sorted-number" -> {
                                    val json = JSONObject(signal.data)
                                    if (json.has("number")) lastNumber = json.getInt("number")
                                    if (json.has("numbers")) {
                                        drawnRaw = json.getJSONArray("numbers").toCsv()
                                    }
                                }
                                "winner-declared" -> {
                                    hasWinner = true
                                    announce = true
                                    connection = "Encerrado"
                                }
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                connection = "Reconectando"
            }
            delay(1_500)
        }
    }

    fun runAction(name: String, block: suspend () -> Unit) {
        if (busy != null) return
        busy = name
        error = null
        scope.launch {
            try {
                block()
            } catch (exception: Exception) {
                error = exception.friendlyMessage()
            } finally {
                busy = null
            }
        }
    }

    fun newGame() {
        runAction("game") {
            val id = withContext(Dispatchers.IO) { api.createGame(DefaultApi) }
            gameId = id
            sheetsRaw = ""
            drawnRaw = ""
            lastNumber = -1
            hasWinner = false
            announce = false
        }
    }

    fun newSheet(owner: String) {
        runAction("sheet") {
            val created = withContext(Dispatchers.IO) {
                api.createSheet(DefaultApi, gameId)
            }
            sheetsRaw = (sheets + BingoOwnedSheet(owner, created)).toRaw()
        }
    }

    fun draw() {
        runAction("draw") {
            withContext(Dispatchers.IO) { api.drawNumber(DefaultApi, gameId) }
        }
    }

    val status = when {
        hasWinner || connection == "Encerrado" -> "Jogo encerrado"
        connection == "Ao vivo" -> "Conectado"
        connection == "Conectando" -> "Conectando…"
        connection == "Reconectando" -> "Reconectando…"
        else -> "Pronto"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .drawBehind { drawRect(XpFace) },
    ) {
        XpTitleBar(
            title = "Bingo",
            onMinimize = { activity?.moveTaskToBack(true) },
            onClose = { activity?.finish() },
        )
        XpMenuBar {
            XpMenu(
                label = "Jogo",
                expanded = menu == "jogo",
                onExpand = { menu = if (menu == "jogo") null else "jogo" },
                onDismiss = { menu = null },
            ) {
                XpMenuItem("Novo jogo", enabled = busy == null) {
                    menu = null
                    newGame()
                }
                XpMenuItem("Adicionar cartela", enabled = busy == null && roundOpen) {
                    menu = null
                    ownerName = ""
                    showOwnerDialog = true
                }
                XpMenuItem("Sortear", enabled = busy == null && roundOpen) {
                    menu = null
                    draw()
                }
                XpMenuSeparator()
                XpMenuItem("Sair") {
                    menu = null
                    activity?.finish()
                }
            }
            XpMenu(
                label = "Ajuda",
                expanded = menu == "ajuda",
                onExpand = { menu = if (menu == "ajuda") null else "ajuda" },
                onDismiss = { menu = null },
            ) {
                XpMenuItem("Sobre o Bingo") {
                    menu = null
                    about = true
                }
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            XpGroupBox("Sorteio") {
                DrawBall(
                    number = shownNumber,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (winningSheets.isNotEmpty() && !hasWinner) {
                Text(
                    text = "Bingo: ${winningSheets.joinToString { it.ownerName }}. Aguardando a confirmação do jogo.",
                    color = XpBlack,
                    fontFamily = XpFont,
                    fontSize = 13.sp,
                )
            }
            error?.let { message ->
                Text(
                    text = message,
                    color = XpError,
                    fontFamily = XpFont,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .drawBehind { drawSunken(XpWell) }
                        .padding(8.dp),
                )
            }
            XpGroupBox("Comandos") {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    XpButton(
                        label = "Novo jogo",
                        loading = busy == "game",
                        primary = !roundOpen,
                        onClick = ::newGame,
                        modifier = Modifier.weight(1f),
                    )
                    XpButton(
                        label = "Nova cartela",
                        loading = busy == "sheet",
                        enabled = roundOpen,
                        onClick = {
                            ownerName = ""
                            showOwnerDialog = true
                        },
                        modifier = Modifier.weight(1f),
                    )
                    XpButton(
                        label = "Sortear",
                        loading = busy == "draw",
                        enabled = roundOpen,
                        primary = roundOpen,
                        onClick = ::draw,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            SheetScreen(sheets = sheets, drawn = drawn)
            CalledBoard(drawn)
        }
        XpStatusBar(start = status, end = "${drawn.size} de 75")
    }

    if (announce && hasWinner) {
        Dialog(
            onDismissRequest = { announce = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                XpMessageBox(
                    title = "Bingo",
                    headline = if (winningSheets.isNotEmpty()) "Bingo!" else "O jogo acabou",
                    message = if (winningSheets.isNotEmpty()) {
                        "Cartelas vencedoras: ${winningSheets.joinToString { it.ownerName }}."
                    } else {
                        "Esta rodada já tem um ganhador."
                    },
                    onConfirm = { announce = false },
                )
            }
        }
    }

    if (showOwnerDialog) {
        OwnerNameDialog(
            ownerName = ownerName,
            onOwnerNameChange = { ownerName = it },
            onDismiss = { showOwnerDialog = false },
            onConfirm = {
                val owner = ownerName.trim()
                if (owner.isNotEmpty()) {
                    showOwnerDialog = false
                    newSheet(owner)
                }
            },
        )
    }

    if (about) {
        Dialog(
            onDismissRequest = { about = false },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                XpMessageBox(
                    title = "Sobre o Bingo",
                    headline = "Bingo",
                    message = "Sorteia os números da rodada e marca a sua cartela.",
                    onConfirm = { about = false },
                )
            }
        }
    }
}

private fun Throwable.friendlyMessage(): String {
    val raw = message?.substringBefore('\n')?.trim().orEmpty()
    val cleaned = raw
        .replace(DefaultApi, "")
        .replace(Regex("https?://\\S+"), "")
        .trim(' ', '.', ':', '-')
    return cleaned.ifBlank { "Não foi possível completar a operação." }
}

private fun StreamSignal.Event.eventName(): String {
    type?.takeIf { it.isNotBlank() }?.let { return it }
    val json = runCatching { JSONObject(data) }.getOrNull() ?: return ""
    return when {
        json.has("hasWinner") -> "winner-declared"
        json.has("number") || json.has("numbers") -> "sorted-number"
        else -> ""
    }
}

private fun JSONArray.toCsv(): String {
    return (0 until length()).joinToString(",") { getInt(it).toString() }
}

private fun String.toIntSet(): Set<Int> {
    if (isBlank()) return emptySet()
    return split(',').mapNotNull { it.toIntOrNull() }.toSet()
}

private fun BingoSheet.toRaw(): String {
    return JSONObject()
        .put("listB", JSONArray(listB))
        .put("listI", JSONArray(listI))
        .put("listN", JSONArray(listN))
        .put("listG", JSONArray(listG))
        .put("listO", JSONArray(listO))
        .put("hash", hash)
        .toString()
}

private fun List<BingoOwnedSheet>.toRaw(): String {
    return JSONArray().apply {
        forEach { ownedSheet ->
            put(
                JSONObject()
                    .put("ownerName", ownedSheet.ownerName)
                    .put("sheet", JSONObject(ownedSheet.sheet.toRaw())),
            )
        }
    }.toString()
}

private fun String.toOwnedSheets(): List<BingoOwnedSheet> {
    if (isBlank()) return emptyList()
    return runCatching {
        val array = JSONArray(this)
        List(array.length()) { index ->
            val item = array.getJSONObject(index)
            val sheetJson = item.getJSONObject("sheet")
            BingoOwnedSheet(
                ownerName = item.getString("ownerName"),
                sheet = sheetJson.toString().toSheet()
                    ?: error("Cartela inválida."),
            )
        }
    }.getOrDefault(emptyList())
}

private fun String.toSheet(): BingoSheet? {
    return runCatching {
        val json = JSONObject(this)
        BingoSheet(
            listB = json.ints("listB"),
            listI = json.ints("listI"),
            listN = json.ints("listN"),
            listG = json.ints("listG"),
            listO = json.ints("listO"),
            hash = json.getString("hash"),
        )
    }.getOrNull()
}

private fun JSONObject.ints(name: String): List<Int> {
    val array = getJSONArray(name)
    return List(array.length()) { array.getInt(it) }
}
