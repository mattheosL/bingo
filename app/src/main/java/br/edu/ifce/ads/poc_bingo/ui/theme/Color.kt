package br.edu.ifce.ads.poc_bingo.ui.theme

import androidx.compose.ui.graphics.Color

val XpFace = Color(0xFFECE9D8)
val XpWhite = Color(0xFFFFFFFF)
val XpBlack = Color(0xFF000000)
val XpGray = Color(0xFF808080)
val XpDark = Color(0xFF404040)
val XpDisabled = Color(0xFF808080)
val XpEtched = Color(0xFFACA899)
val XpSelection = Color(0xFF316AC5)
val XpTitleShadow = Color(0xFF0A246A)
val XpDefaultBorder = Color(0xFF003C74)
val XpError = Color(0xFFC00000)
val XpWell = Color(0xFFFFFFFF)
val XpTitleTop = Color(0xFF0997FF)

val LetterB = Color(0xFF215DC6)
val LetterI = Color(0xFFC00000)
val LetterN = Color(0xFF7030A0)
val LetterG = Color(0xFF217346)
val LetterO = Color(0xFFE36C09)

fun letterColor(letter: String): Color = when (letter) {
    "B" -> LetterB
    "I" -> LetterI
    "N" -> LetterN
    "G" -> LetterG
    "O" -> LetterO
    else -> XpSelection
}
