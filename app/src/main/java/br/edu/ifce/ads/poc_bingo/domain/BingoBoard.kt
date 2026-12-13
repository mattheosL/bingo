package br.edu.ifce.ads.poc_bingo.domain

data class BingoSheet(
    val listB: List<Int>,
    val listI: List<Int>,
    val listN: List<Int>,
    val listG: List<Int>,
    val listO: List<Int>,
    val hash: String,
)

sealed interface BingoCell {
    data class Number(val value: Int) : BingoCell
    data object Free : BingoCell
}

object BingoBoard {
    val letters = listOf("B", "I", "N", "G", "O")

    fun columns(sheet: BingoSheet): List<List<BingoCell>> {
        return listOf(
            column("B", sheet.listB),
            column("I", sheet.listI),
            column("N", sheet.listN),
            column("G", sheet.listG),
            column("O", sheet.listO),
        )
    }

    fun numbers(sheet: BingoSheet): List<Int> {
        return sheet.listB + sheet.listI + sheet.listN + sheet.listG + sheet.listO
    }

    fun isWinning(sheet: BingoSheet, drawn: Set<Int>): Boolean {
        val card = numbers(sheet)
        return card.isNotEmpty() && card.all { it in drawn }
    }

    fun letterOf(number: Int): String {
        return when (number) {
            in 1..15 -> "B"
            in 16..30 -> "I"
            in 31..45 -> "N"
            in 46..60 -> "G"
            in 61..75 -> "O"
            else -> ""
        }
    }

    private fun column(letter: String, values: List<Int>): List<BingoCell> {
        if (letter == "N" && values.size == 4) {
            return listOf(
                BingoCell.Number(values[0]),
                BingoCell.Number(values[1]),
                BingoCell.Free,
                BingoCell.Number(values[2]),
                BingoCell.Number(values[3]),
            )
        }
        return List(5) { index ->
            val value = values.getOrNull(index)
            if (value == null || value == 0) BingoCell.Free else BingoCell.Number(value)
        }
    }
}
