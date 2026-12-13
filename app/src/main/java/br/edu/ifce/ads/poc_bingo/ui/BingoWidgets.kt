package br.edu.ifce.ads.poc_bingo.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifce.ads.poc_bingo.domain.BingoBoard
import br.edu.ifce.ads.poc_bingo.ui.theme.XpBlack
import br.edu.ifce.ads.poc_bingo.ui.theme.XpEtched
import br.edu.ifce.ads.poc_bingo.ui.theme.XpSelection
import br.edu.ifce.ads.poc_bingo.ui.theme.XpTitleShadow
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWell
import br.edu.ifce.ads.poc_bingo.ui.theme.XpWhite
import br.edu.ifce.ads.poc_bingo.ui.theme.letterColor

@Composable
fun DrawBall(number: Int?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Último número",
            color = XpBlack,
            fontFamily = XpFont,
            fontSize = 13.sp,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .drawBehind { drawSunken(XpWell) },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                targetState = number,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "draw-ball",
            ) { value ->
                val letter = value?.let(BingoBoard::letterOf).orEmpty()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(if (letter.isBlank()) XpEtched else letterColor(letter))
                            .border(1.dp, XpTitleShadow),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letter.ifBlank { "—" },
                            color = XpWhite,
                            fontFamily = XpFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                    }
                    Text(
                        text = value?.toString() ?: "—",
                        color = XpTitleShadow,
                        fontFamily = XpFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 44.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
fun CalledBoard(drawn: Set<Int>, modifier: Modifier = Modifier) {
    XpGroupBox(title = "Números sorteados", modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            repeat(5) { row ->
                val letter = BingoBoard.letters[row]
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = letter,
                        color = letterColor(letter),
                        fontFamily = XpFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.size(width = 14.dp, height = 14.dp),
                    )
                    repeat(15) { column ->
                        val number = row * 15 + column + 1
                        val marked = number in drawn
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(if (marked) XpSelection else XpWhite)
                                .border(1.dp, if (marked) XpSelection else XpEtched),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = number.toString(),
                                color = if (marked) XpWhite else XpBlack,
                                fontFamily = XpFont,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}
