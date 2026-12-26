package com.devyor.tictacyor.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.devyor.tictacyor.game.GameMode
import com.devyor.tictacyor.game.GameState
import com.devyor.tictacyor.game.GameStatus
import com.devyor.tictacyor.game.Player
import com.devyor.tictacyor.game.TicTacYorEngine
import com.devyor.tictacyor.ui.theme.TicTacYorTheme
import kotlinx.coroutines.delay

@Composable
fun TicTacYorScreen(
    onExitApp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedMode by remember { mutableStateOf<GameMode?>(null) }
    var gameState by remember { mutableStateOf(GameState()) }

    BackHandler(enabled = selectedMode != null) {
        selectedMode = null
    }

    val activeMode = selectedMode
    if (activeMode == null) {
        MainMenuContent(
            onSelectMode = { mode ->
                gameState = TicTacYorEngine.startNewSession(mode)
                selectedMode = mode
            },
            onExitApp = onExitApp,
            modifier = modifier,
        )
    } else {
        LaunchedEffect(
            gameState.board,
            gameState.status,
            gameState.currentPlayer,
            gameState.gameMode,
        ) {
            if (
                gameState.gameMode == GameMode.VS_AI &&
                gameState.status == GameStatus.IN_PROGRESS &&
                gameState.currentPlayer == Player.O
            ) {
                delay(350L)
                gameState = TicTacYorEngine.makeAiMove(gameState)
            }
        }

        TicTacYorContent(
            state = gameState,
            onCellClick = { index ->
                val isHumanTurn =
                    gameState.gameMode != GameMode.VS_AI || gameState.currentPlayer == Player.X
                if (isHumanTurn) {
                    gameState = TicTacYorEngine.makeMove(gameState, index)
                }
            },
            onNewGame = { gameState = TicTacYorEngine.resetBoard(gameState) },
            onResetScores = { gameState = TicTacYorEngine.resetAll(gameState.gameMode) },
            onBackToMenu = { selectedMode = null },
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMenuContent(
    onSelectMode: (GameMode) -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Normal,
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
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Card(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                shape = RectangleShape,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                border = BorderStroke(3.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RectangleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "X",
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Surface(
                            shape = RectangleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                        ) {
                            Text(
                                text = "O",
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Elige el modo de juego",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Button(
                    onClick = { onSelectMode(GameMode.VS_AI) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Jugar contra la IA" },
                    shape = RectangleShape,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Jugar contra la IA",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                        )
                        Text(
                            text = "Un jugador (Tú eres X vs IA)",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                Button(
                    onClick = { onSelectMode(GameMode.TWO_PLAYERS) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Jugar entre dos" },
                    shape = RectangleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiary,
                        contentColor = MaterialTheme.colorScheme.onTertiary,
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Jugar entre dos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Normal,
                        )
                        Text(
                            text = "Dos jugadores en el mismo dispositivo",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                OutlinedButton(
                    onClick = onExitApp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Salir de la aplicación" },
                    shape = RectangleShape,
                    border = BorderStroke(3.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(
                        text = "Salir",
                        modifier = Modifier.padding(vertical = 6.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacYorContent(
    state: GameState,
    onCellClick: (Int) -> Unit,
    onNewGame: () -> Unit,
    onResetScores: () -> Unit,
    onBackToMenu: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val modeSubtitle = when (state.gameMode) {
        GameMode.VS_AI -> "Contra la IA"
        GameMode.TWO_PLAYERS -> "2 Jugadores"
    }
    val isBoardInteractive = state.status == GameStatus.IN_PROGRESS &&
        !(state.gameMode == GameMode.VS_AI && state.currentPlayer == Player.O)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    TextButton(
                        onClick = onBackToMenu,
                        modifier = Modifier.semantics {
                            contentDescription = "Volver al menú inicial"
                        },
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                    ) {
                        Text(
                            text = "< Menú",
                            fontWeight = FontWeight.Normal,
                        )
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.app_name),
                            fontWeight = FontWeight.Normal,
                        )
                        Text(
                            text = modeSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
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
                gameMode = state.gameMode,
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
                isInteractive = isBoardInteractive,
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
                    shape = RectangleShape,
                ) {
                    Text(text = "Nueva")
                }

                OutlinedButton(
                    onClick = onResetScores,
                    modifier = Modifier.weight(1f),
                    shape = RectangleShape,
                ) {
                    Text(text = "Reset")
                }
            }
        }
    }
}

@Composable
private fun ScoreboardRow(
    gameMode: GameMode,
    xScore: Int,
    drawScore: Int,
    oScore: Int,
    activePlayer: Player?,
    modifier: Modifier = Modifier,
) {
    val xLabel = if (gameMode == GameMode.VS_AI) "Tú (X)" else "Jugador X"
    val oLabel = if (gameMode == GameMode.VS_AI) "IA (O)" else "Jugador O"

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ScoreCard(
            label = xLabel,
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
            label = oLabel,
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
        shape = RectangleShape,
        border = if (isActive) BorderStroke(4.dp, accentColor) else null,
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
                fontWeight = FontWeight.Normal,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Normal,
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
    val isVsAi = state.gameMode == GameMode.VS_AI
    val (message, containerColor, contentColor) = when (state.status) {
        GameStatus.IN_PROGRESS -> when (state.currentPlayer) {
            Player.X -> Triple(
                if (isVsAi) "Tu turno (X)" else "Turno de X",
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.primary,
            )
            Player.O -> Triple(
                if (isVsAi) "Turno de la IA (O)..." else "Turno de O",
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f),
                MaterialTheme.colorScheme.tertiary,
            )
        }
        GameStatus.X_WINS -> Triple(
            if (isVsAi) "¡Ganaste!" else "¡Ganó X!",
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
        )
        GameStatus.O_WINS -> Triple(
            if (isVsAi) "¡Ganó la IA!" else "¡Ganó O!",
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
        shape = RectangleShape,
        color = containerColor,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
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
    val shape = RectangleShape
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
        border = BorderStroke(if (isWinningCell) 5.dp else 3.dp, borderColor),
        tonalElevation = if (isWinningCell) 4.dp else 1.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (player != null) {
                Text(
                    text = player.name,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Normal,
                    color = symbolColor,
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MainMenuPreview() {
    TicTacYorTheme {
        MainMenuContent(
            onSelectMode = {},
            onExitApp = {},
        )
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
            onBackToMenu = {},
        )
    }
}


