package br.edu.ifce.ads.poc_bingo

import br.edu.ifce.ads.poc_bingo.domain.BingoBoard
import br.edu.ifce.ads.poc_bingo.domain.BingoCell
import br.edu.ifce.ads.poc_bingo.domain.BingoSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BingoBoardTest {

    private val sheet = BingoSheet(
        listB = listOf(7, 8, 10, 13, 14),
        listI = listOf(16, 21, 26, 27, 28),
        listN = listOf(36, 43, 44, 45),
        listG = listOf(47, 52, 53, 54, 57),
        listO = listOf(61, 65, 68, 69, 74),
        hash = "abc",
    )

    @Test
    fun columnNPlacesFreeSpaceInTheCenter() {
        val columns = BingoBoard.columns(sheet)
        val n = columns[2]
        assertEquals(BingoCell.Number(36), n[0])
        assertEquals(BingoCell.Number(43), n[1])
        assertEquals(BingoCell.Free, n[2])
        assertEquals(BingoCell.Number(44), n[3])
        assertEquals(BingoCell.Number(45), n[4])
    }

    @Test
    fun winningRequiresEveryPrintedNumber() {
        val drawn = BingoBoard.numbers(sheet).toSet()
        assertEquals(24, drawn.size)
        assertTrue(BingoBoard.isWinning(sheet, drawn))
        assertFalse(BingoBoard.isWinning(sheet, drawn - 74))
    }

    @Test
    fun letterFollowsTheClassicRanges() {
        assertEquals("B", BingoBoard.letterOf(1))
        assertEquals("I", BingoBoard.letterOf(16))
        assertEquals("N", BingoBoard.letterOf(45))
        assertEquals("G", BingoBoard.letterOf(46))
        assertEquals("O", BingoBoard.letterOf(75))
    }
}
