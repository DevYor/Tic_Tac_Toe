package com.devyor.tictacyor.game

enum class Player {
    X,
    O,
}

enum class GameMode {
    TWO_PLAYERS,
    VS_AI,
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
    val gameMode: GameMode = GameMode.TWO_PLAYERS,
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

    private val STRATEGIC_CELL_ORDER = listOf(4, 0, 2, 6, 8, 1, 3, 5, 7)

    fun startNewSession(mode: GameMode): GameState = GameState(gameMode = mode)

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

    fun resetAll(mode: GameMode = GameMode.TWO_PLAYERS): GameState = GameState(gameMode = mode)

    fun chooseAiMove(state: GameState, aiPlayer: Player = Player.O): Int? {
        if (state.status != GameStatus.IN_PROGRESS || state.currentPlayer != aiPlayer) {
            return null
        }

        if (state.board.all { it == null }) {
            return 4
        }

        val board = state.board.toMutableList()
        var bestScore = Int.MIN_VALUE
        var bestMove: Int? = null

        for (index in STRATEGIC_CELL_ORDER) {
            if (board[index] != null) continue
            board[index] = aiPlayer
            val score = minimax(
                board = board,
                depth = 0,
                isMaximizing = false,
                aiPlayer = aiPlayer,
            )
            board[index] = null

            if (score > bestScore) {
                bestScore = score
                bestMove = index
            }
        }

        return bestMove
    }

    fun makeAiMove(state: GameState, aiPlayer: Player = Player.O): GameState {
        val move = chooseAiMove(state, aiPlayer) ?: return state
        return makeMove(state, move)
    }

    private fun minimax(
        board: MutableList<Player?>,
        depth: Int,
        isMaximizing: Boolean,
        aiPlayer: Player,
    ): Int {
        val humanPlayer = if (aiPlayer == Player.X) Player.O else Player.X
        val winner = findWinner(board)
        if (winner == aiPlayer) return 10 - depth
        if (winner == humanPlayer) return depth - 10
        if (board.none { it == null }) return 0

        if (isMaximizing) {
            var bestScore = Int.MIN_VALUE
            for (index in STRATEGIC_CELL_ORDER) {
                if (board[index] != null) continue
                board[index] = aiPlayer
                val score = minimax(board, depth + 1, isMaximizing = false, aiPlayer = aiPlayer)
                board[index] = null
                if (score > bestScore) bestScore = score
            }
            return bestScore
        } else {
            var bestScore = Int.MAX_VALUE
            for (index in STRATEGIC_CELL_ORDER) {
                if (board[index] != null) continue
                board[index] = humanPlayer
                val score = minimax(board, depth + 1, isMaximizing = true, aiPlayer = aiPlayer)
                board[index] = null
                if (score < bestScore) bestScore = score
            }
            return bestScore
        }
    }

    private fun findWinner(board: List<Player?>): Player? {
        for (line in WINNING_LINES) {
            val first = board[line[0]]
            if (first != null && first == board[line[1]] && first == board[line[2]]) {
                return first
            }
        }
        return null
    }
}
