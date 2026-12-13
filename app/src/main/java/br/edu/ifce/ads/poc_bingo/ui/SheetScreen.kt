package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import br.edu.ifce.ads.poc_bingo.domain.BingoBoard
import br.edu.ifce.ads.poc_bingo.domain.BingoCell
import br.edu.ifce.ads.poc_bingo.domain.BingoOwnedSheet
import br.edu.ifce.ads.poc_bingo.ui.theme.XpBlack
import br.edu.ifce.ads.poc_bingo.ui.theme.XpEtched
import br.edu.ifce.ads.poc_bingo.ui.theme.XpFace
import br.edu.ifce.ads.poc_bingo.ui.theme.XpSelection
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWell
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWhite
import br.edu.ifce.ads.poc_bingo.ui.theme.letterColor

@Composable
fun SheetScreen(
    sheets: List<BingoOwnedSheet>,
    drawn: Set<Int>,
    modifier: Modifier = Modifier,
) {
    if (sheets.isEmpty()) {
        XpGroupBox(title = "Cartelas", modifier = modifier) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .drawBehind { drawSunken(XpWell) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Adicione uma cartela para acompanhar a rodada.",
                    color = XpBlack,
                    fontFamily = XpFont,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(16.dp),
                )
            }
        }
    } else {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sheets.forEachIndexed { index, ownedSheet ->
                XpGroupBox(title = "Cartela ${index + 1}") {
                    Text(
                        text = ownedSheet.ownerName,
                        color = XpBlack,
                        fontFamily = XpFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                    )

                    val hits = BingoBoard.numbers(ownedSheet.sheet).count { it in drawn }
                    val total = BingoBoard.numbers(ownedSheet.sheet).size
                    Text(
                        text = if (BingoBoard.isWinning(ownedSheet.sheet, drawn)) {
                            "BINGO! $hits de $total marcados"
                        } else {
                            "$hits de $total marcados"
                        },
                        color = XpBlack,
                        fontFamily = XpFont,
                        fontSize = 13.sp,
                    )

                    val columns = BingoBoard.columns(ownedSheet.sheet)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        BingoBoard.letters.forEachIndexed { columnIndex, letter ->
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                HeaderCell(letter)
                                columns[columnIndex].forEach { cell ->
                                    NumberCell(cell, drawn)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerNameDialog(
    ownerName: String,
    onOwnerNameChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .drawBehind { drawRaised(XpFace) }
                .padding(3.dp),
        ) {
            XpTitleBar(title = "Nova cartela", onClose = onDismiss)
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Informe o nome do dono desta cartela:",
                    color = XpBlack,
                    fontFamily = XpFont,
                    fontSize = 14.sp,
                )
                BasicTextField(
                    value = ownerName,
                    onValueChange = { if (it.length <= 60) onOwnerNameChange(it) },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = XpBlack,
                        fontFamily = XpFont,
                        fontSize = 14.sp,
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { onConfirm() }),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .drawBehind { drawSunken(XpWhite) }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (ownerName.isEmpty()) {
                                Text(
                                    text = "Nome do dono",
                                    color = XpBlack.copy(alpha = 0.55f),
                                    fontFamily = XpFont,
                                    fontSize = 14.sp,
                                )
                            }
                            innerTextField()
                        }
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    XpButton(
                        label = "Cancelar",
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                    )
                    XpButton(
                        label = "Gerar cartela",
                        onClick = onConfirm,
                        enabled = ownerName.isNotBlank(),
                        primary = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderCell(letter: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(28.dp)
            .background(letterColor(letter))
            .border(1.dp, XpBlack.copy(alpha = 0.35f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter,
            color = XpWhite,
            fontFamily = XpFont,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
        )
    }
}

@Composable
private fun NumberCell(cell: BingoCell, drawn: Set<Int>) {
    val marked = cell is BingoCell.Number && cell.value in drawn
    val label = when (cell) {
        BingoCell.Free -> "LIVRE"
        is BingoCell.Number -> cell.value.toString()
    }
    val fill = when {
        cell is BingoCell.Free -> ColorFree
        marked -> XpSelection
        else -> XpWhite
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(fill)
            .border(1.dp, if (marked) XpSelection else XpEtched),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (marked) XpWhite else XpBlack,
            fontFamily = XpFont,
            fontWeight = FontWeight.Bold,
            fontSize = if (cell is BingoCell.Free) 8.sp else 15.sp,
            textAlign = TextAlign.Center,
        )
    }
}

private val ColorFree = androidx.compose.ui.graphics.Color(0xFFD6D3C7)
