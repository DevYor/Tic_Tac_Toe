package com.devyor.tictacyor.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    @Test
    fun startNewSession_setsRequestedGameModeAndCleanBoard() {
        val aiSession = TicTacYorEngine.startNewSession(GameMode.VS_AI)
        assertEquals(GameMode.VS_AI, aiSession.gameMode)
        assertEquals(List(9) { null }, aiSession.board)
        assertEquals(Player.X, aiSession.currentPlayer)
        assertEquals(GameStatus.IN_PROGRESS, aiSession.status)

        val twoPlayerSession = TicTacYorEngine.startNewSession(GameMode.TWO_PLAYERS)
        assertEquals(GameMode.TWO_PLAYERS, twoPlayerSession.gameMode)
        assertEquals(List(9) { null }, twoPlayerSession.board)
    }

    @Test
    fun resetAll_preservesRequestedGameMode() {
        val resetAi = TicTacYorEngine.resetAll(GameMode.VS_AI)
        assertEquals(GameMode.VS_AI, resetAi.gameMode)
        assertEquals(0, resetAi.xScore)
        assertEquals(0, resetAi.oScore)
        assertEquals(0, resetAi.drawScore)
    }

    @Test
    fun chooseAiMove_takesImmediateWinningMove() {
        val state = GameState(
            board = listOf(
                Player.X, Player.X, null,
                Player.O, Player.O, null,
                Player.X, null, null,
            ),
            currentPlayer = Player.O,
            gameMode = GameMode.VS_AI,
        )

        assertEquals(5, TicTacYorEngine.chooseAiMove(state))
        val updated = TicTacYorEngine.makeAiMove(state)
        assertEquals(GameStatus.O_WINS, updated.status)
        assertEquals(listOf(3, 4, 5), updated.winningLine)
    }

    @Test
    fun chooseAiMove_blocksImmediateOpponentWin() {
        val state = GameState(
            board = listOf(
                Player.X, Player.X, null,
                null, Player.O, null,
                null, null, null,
            ),
            currentPlayer = Player.O,
            gameMode = GameMode.VS_AI,
        )

        assertEquals(2, TicTacYorEngine.chooseAiMove(state))
    }

    @Test
    fun makeAiMove_neverLosesAgainstAllPossibleFirstMoves_andIgnoresInvalidTurns() {
        val xTurnState = TicTacYorEngine.startNewSession(GameMode.VS_AI)
        assertNull(TicTacYorEngine.chooseAiMove(xTurnState))
        assertEquals(xTurnState, TicTacYorEngine.makeAiMove(xTurnState))

        val finishedState = GameState(
            board = listOf(
                Player.X, Player.X, Player.X,
                Player.O, Player.O, null,
                null, null, null,
            ),
            currentPlayer = Player.O,
            status = GameStatus.X_WINS,
            winningLine = listOf(0, 1, 2),
            gameMode = GameMode.VS_AI,
        )
        assertNull(TicTacYorEngine.chooseAiMove(finishedState))
        assertEquals(finishedState, TicTacYorEngine.makeAiMove(finishedState))

        fun assertAiNeverLoses(state: GameState) {
            if (state.status != GameStatus.IN_PROGRESS) {
                assertTrue(
                    "AI (O) should never lose, got ${state.status}",
                    state.status == GameStatus.O_WINS || state.status == GameStatus.DRAW,
                )
                return
            }

            if (state.currentPlayer == Player.X) {
                for (index in 0..8) {
                    if (state.board[index] == null) {
                        assertAiNeverLoses(TicTacYorEngine.makeMove(state, index))
                    }
                }
            } else {
                assertAiNeverLoses(TicTacYorEngine.makeAiMove(state))
            }
        }

        assertAiNeverLoses(TicTacYorEngine.startNewSession(GameMode.VS_AI))
    }
}
