package com.devyor.tictacyor.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devyor.tictacyor.R
import com.devyor.tictacyor.game.GameState
import com.devyor.tictacyor.game.GameStatus
import com.devyor.tictacyor.game.Player
import com.devyor.tictacyor.game.TicTacYorEngine
import com.devyor.tictacyor.ui.theme.TicTacYorTheme

@Composable
fun TicTacYorScreen(modifier: Modifier = Modifier) {
    var gameState by remember { mutableStateOf(GameState()) }

    TicTacYorContent(
        state = gameState,
        onCellClick = { index -> gameState = TicTacYorEngine.makeMove(gameState, index) },
        onNewGame = { gameState = TicTacYorEngine.resetBoard(gameState) },
        onResetScores = { gameState = TicTacYorEngine.resetAll() },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacYorContent(
    state: GameState,
    onCellClick: (Int) -> Unit,
    onNewGame: () -> Unit,
    onResetScores: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ScoreboardRow(
                xScore = state.xScore,
                drawScore = state.drawScore,
                oScore = state.oScore,
                activePlayer = if (state.status == GameStatus.IN_PROGRESS) state.currentPlayer else null,
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            )

            StatusBanner(
                state = state,
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
            )

            GameBoard(
                board = state.board,
                winningLine = state.winningLine,
                isInteractive = state.status == GameStatus.IN_PROGRESS,
                onCellClick = onCellClick,
                modifier = Modifier.widthIn(max = 380.dp).fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onNewGame,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(text = "Nueva partida")
                }

                OutlinedButton(
                    onClick = onResetScores,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(text = "Reiniciar marcador")
                }
            }
        }
    }
}

@Composable
private fun ScoreboardRow(
    xScore: Int,
    drawScore: Int,
    oScore: Int,
    activePlayer: Player?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ScoreCard(
            label = "Jugador X",
            score = xScore,
            isActive = activePlayer == Player.X,
            accentColor = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f),
        )
        ScoreCard(
            label = "Empates",
            score = drawScore,
            isActive = false,
            accentColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.weight(1f),
        )
        ScoreCard(
            label = "Jugador O",
            score = oScore,
            isActive = activePlayer == Player.O,
            accentColor = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ScoreCard(
    label: String,
    score: Int,
    isActive: Boolean,
    accentColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        border = if (isActive) BorderStroke(2.dp, accentColor) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = accentColor,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun StatusBanner(
    state: GameState,
    modifier: Modifier = Modifier,
) {
    val (message, containerColor, contentColor) = when (state.status) {
        GameStatus.IN_PROGRESS -> when (state.currentPlayer) {
            Player.X -> Triple(
                "Turno de X",
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.primary,
            )
            Player.O -> Triple(
                "Turno de O",
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.tertiary,
            )
        }
        GameStatus.X_WINS -> Triple(
            "¡Ganó X!",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        GameStatus.O_WINS -> Triple(
            "¡Ganó O!",
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
        )
        GameStatus.DRAW -> Triple(
            "¡Empate!",
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GameBoard(
    board: List<Player?>,
    winningLine: List<Int>,
    isInteractive: Boolean,
    onCellClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        for (row in 0 until 3) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (col in 0 until 3) {
                    val index = row * 3 + col
                    val cellValue = board[index]
                    val isWinningCell = index in winningLine
                    BoardCell(
                        index = index,
                        player = cellValue,
                        isWinningCell = isWinningCell,
                        enabled = isInteractive && cellValue == null,
                        onClick = { onCellClick(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardCell(
    index: Int,
    player: Player?,
    isWinningCell: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val cellStateLabel = when (player) {
        Player.X -> "X"
        Player.O -> "O"
        null -> "vacía"
    }
    val cellDescription = "Casilla ${index + 1}, $cellStateLabel"

    val containerColor = when {
        isWinningCell && player == Player.X -> MaterialTheme.colorScheme.primaryContainer
        isWinningCell && player == Player.O -> MaterialTheme.colorScheme.tertiaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }

    val borderColor = when {
        isWinningCell && player == Player.X -> MaterialTheme.colorScheme.primary
        isWinningCell && player == Player.O -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val symbolColor = when (player) {
        Player.X -> if (isWinningCell) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.primary
        }
        Player.O -> if (isWinningCell) {
            MaterialTheme.colorScheme.onTertiaryContainer
        } else {
            MaterialTheme.colorScheme.tertiary
        }
        null -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .clip(shape)
            .semantics { contentDescription = cellDescription }
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        shape = shape,
        color = containerColor,
        border = BorderStroke(if (isWinningCell) 3.dp else 1.5.dp, borderColor),
        tonalElevation = if (isWinningCell) 4.dp else 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (player != null) {
                Text(
                    text = player.name,
                    fontSize = 44.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = symbolColor,
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun TicTacYorScreenPreview() {
    TicTacYorTheme {
        TicTacYorContent(
            state = GameState(
                board = listOf(
                    Player.X, Player.O, Player.X,
                    null, Player.X, Player.O,
                    null, null, Player.X,
                ),
                currentPlayer = Player.O,
                status = GameStatus.X_WINS,
                winningLine = listOf(0, 4, 8),
                xScore = 2,
                oScore = 1,
                drawScore = 1,
            ),
            onCellClick = {},
            onNewGame = {},
            onResetScores = {},
        )
    }
}
