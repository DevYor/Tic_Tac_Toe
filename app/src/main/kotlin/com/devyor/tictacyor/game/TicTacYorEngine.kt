package com.devyor.tictacyor.game

enum class Player {
    X,
    O,
}

enum class GameStatus {
    IN_PROGRESS,
    X_WINS,
    O_WINS,
    DRAW,
}

data class GameState(
    val board: List<Player?> = List(9) { null },
    val currentPlayer: Player = Player.X,
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val winningLine: List<Int> = emptyList(),
    val xScore: Int = 0,
    val oScore: Int = 0,
    val drawScore: Int = 0,
)

object TicTacYorEngine {

    val WINNING_LINES: List<List<Int>> = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6),
    )

    fun makeMove(state: GameState, index: Int): GameState {
        if (index !in 0..8 || state.status != GameStatus.IN_PROGRESS || state.board[index] != null) {
            return state
        }

        val player = state.currentPlayer
        val updatedBoard = state.board.toMutableList().apply { this[index] = player }.toList()
        val winningLine = WINNING_LINES.firstOrNull { line ->
            line.all { cellIndex -> updatedBoard[cellIndex] == player }
        }

        if (winningLine != null) {
            return when (player) {
                Player.X -> state.copy(
                    board = updatedBoard,
                    status = GameStatus.X_WINS,
                    winningLine = winningLine,
                    xScore = state.xScore + 1,
                )
                Player.O -> state.copy(
                    board = updatedBoard,
                    status = GameStatus.O_WINS,
                    winningLine = winningLine,
                    oScore = state.oScore + 1,
                )
            }
        }

        if (updatedBoard.none { it == null }) {
            return state.copy(
                board = updatedBoard,
                status = GameStatus.DRAW,
                winningLine = emptyList(),
                drawScore = state.drawScore + 1,
            )
        }

        val nextPlayer = if (player == Player.X) Player.O else Player.X
        return state.copy(
            board = updatedBoard,
            currentPlayer = nextPlayer,
        )
    }

    fun resetBoard(state: GameState): GameState {
        return state.copy(
            board = List(9) { null },
            currentPlayer = Player.X,
            status = GameStatus.IN_PROGRESS,
            winningLine = emptyList(),
        )
    }

    fun resetAll(): GameState = GameState()
}
