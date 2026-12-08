package com.devyor.tictacyor.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TicTacYorEngineTest {

    @Test
    fun initialState_isEmptyBoardWithXTurnInProgress() {
        val state = GameState()

        assertEquals(List(9) { null }, state.board)
        assertEquals(Player.X, state.currentPlayer)
        assertEquals(GameStatus.IN_PROGRESS, state.status)
        assertTrue(state.winningLine.isEmpty())
        assertEquals(0, state.xScore)
        assertEquals(0, state.oScore)
        assertEquals(0, state.drawScore)
    }

    @Test
    fun makeMove_alternatesBetweenXAndO() {
        var state = GameState()

        state = TicTacYorEngine.makeMove(state, 0)
        assertEquals(Player.X, state.board[0])
        assertEquals(Player.O, state.currentPlayer)
        assertEquals(GameStatus.IN_PROGRESS, state.status)

        state = TicTacYorEngine.makeMove(state, 4)
        assertEquals(Player.O, state.board[4])
        assertEquals(Player.X, state.currentPlayer)
        assertEquals(GameStatus.IN_PROGRESS, state.status)
    }

    @Test
    fun makeMove_ignoresOccupiedCellAndOutOfBoundsIndex() {
        val afterFirstMove = TicTacYorEngine.makeMove(GameState(), 0)

        assertEquals(afterFirstMove, TicTacYorEngine.makeMove(afterFirstMove, 0))
        assertEquals(afterFirstMove, TicTacYorEngine.makeMove(afterFirstMove, -1))
        assertEquals(afterFirstMove, TicTacYorEngine.makeMove(afterFirstMove, 9))
    }

    @Test
    fun makeMove_detectsRowWinAndIncrementsXScore() {
        var state = GameState()
        state = TicTacYorEngine.makeMove(state, 0) // X
        state = TicTacYorEngine.makeMove(state, 3) // O
        state = TicTacYorEngine.makeMove(state, 1) // X
        state = TicTacYorEngine.makeMove(state, 4) // O
        state = TicTacYorEngine.makeMove(state, 2) // X wins top row

        assertEquals(GameStatus.X_WINS, state.status)
        assertEquals(listOf(0, 1, 2), state.winningLine)
        assertEquals(1, state.xScore)
        assertEquals(0, state.oScore)
        assertEquals(0, state.drawScore)
    }

    @Test
    fun makeMove_detectsColumnWinAndIncrementsOScore() {
        var state = GameState()
        state = TicTacYorEngine.makeMove(state, 0) // X
        state = TicTacYorEngine.makeMove(state, 1) // O
        state = TicTacYorEngine.makeMove(state, 2) // X
        state = TicTacYorEngine.makeMove(state, 4) // O
        state = TicTacYorEngine.makeMove(state, 6) // X
        state = TicTacYorEngine.makeMove(state, 7) // O wins middle column

        assertEquals(GameStatus.O_WINS, state.status)
        assertEquals(listOf(1, 4, 7), state.winningLine)
        assertEquals(0, state.xScore)
        assertEquals(1, state.oScore)
    }

    @Test
    fun makeMove_detectsDiagonalWin() {
        var state = GameState()
        state = TicTacYorEngine.makeMove(state, 2) // X
        state = TicTacYorEngine.makeMove(state, 0) // O
        state = TicTacYorEngine.makeMove(state, 4) // X
        state = TicTacYorEngine.makeMove(state, 1) // O
        state = TicTacYorEngine.makeMove(state, 6) // X wins anti-diagonal

        assertEquals(GameStatus.X_WINS, state.status)
        assertEquals(listOf(2, 4, 6), state.winningLine)
    }

    @Test
    fun makeMove_ignoresMovesAfterGameEnds() {
        var state = GameState()
        state = TicTacYorEngine.makeMove(state, 0) // X
        state = TicTacYorEngine.makeMove(state, 3) // O
        state = TicTacYorEngine.makeMove(state, 1) // X
        state = TicTacYorEngine.makeMove(state, 4) // O
        state = TicTacYorEngine.makeMove(state, 2) // X wins

        val afterExtraMove = TicTacYorEngine.makeMove(state, 8)
        assertEquals(state, afterExtraMove)
    }

    @Test
    fun makeMove_detectsDrawAndIncrementsDrawScore() {
        var state = GameState()
        // X O X
        // X O O
        // O X X
        val moves = listOf(0, 1, 2, 4, 3, 6, 7, 5, 8)
        for (move in moves) {
            state = TicTacYorEngine.makeMove(state, move)
        }

        assertEquals(GameStatus.DRAW, state.status)
        assertTrue(state.winningLine.isEmpty())
        assertEquals(1, state.drawScore)
        assertEquals(0, state.xScore)
        assertEquals(0, state.oScore)
    }

    @Test
    fun resetBoard_clearsBoardButPreservesScores() {
        var state = GameState(xScore = 2, oScore = 1, drawScore = 3)
        state = TicTacYorEngine.makeMove(state, 0)
        state = TicTacYorEngine.makeMove(state, 3)
        state = TicTacYorEngine.makeMove(state, 1)
        state = TicTacYorEngine.makeMove(state, 4)
        state = TicTacYorEngine.makeMove(state, 2) // X wins -> xScore = 3

        val reset = TicTacYorEngine.resetBoard(state)
        assertEquals(List(9) { null }, reset.board)
        assertEquals(Player.X, reset.currentPlayer)
        assertEquals(GameStatus.IN_PROGRESS, reset.status)
        assertTrue(reset.winningLine.isEmpty())
        assertEquals(3, reset.xScore)
        assertEquals(1, reset.oScore)
        assertEquals(3, reset.drawScore)
    }

    @Test
    fun resetAll_clearsBoardAndScores() {
        val state = GameState(
            board = List(9) { Player.X },
            currentPlayer = Player.O,
            status = GameStatus.X_WINS,
            winningLine = listOf(0, 1, 2),
            xScore = 4,
            oScore = 2,
            drawScore = 1,
        )

        val reset = TicTacYorEngine.resetAll()
        assertEquals(GameState(), reset)
    }
}
