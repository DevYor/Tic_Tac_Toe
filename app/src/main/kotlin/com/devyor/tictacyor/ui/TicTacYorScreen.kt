package com.devyor.tictacyor.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devyor.tictacyor.R
import com.devyor.tictacyor.audio.NoOpRetroAudioController
import com.devyor.tictacyor.audio.RetroAudioController
import com.devyor.tictacyor.game.GameMode
import com.devyor.tictacyor.game.GameState
import com.devyor.tictacyor.game.GameStatus
import com.devyor.tictacyor.game.Player
import com.devyor.tictacyor.game.TicTacYorEngine
import com.devyor.tictacyor.ui.theme.ArcadeColors
import com.devyor.tictacyor.ui.theme.TicTacYorTheme
import kotlinx.coroutines.delay

@Composable
fun TicTacYorScreen(
    audioController: RetroAudioController = NoOpRetroAudioController,
    onExitApp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedMode by remember { mutableStateOf<GameMode?>(null) }
    var gameState by remember { mutableStateOf(GameState()) }
    var isSoundEnabled by remember(audioController) { mutableStateOf(audioController.isSoundEnabled) }

    val toggleSound: () -> Unit = {
        val next = !isSoundEnabled
        isSoundEnabled = next
        audioController.setSoundEnabled(next)
        if (next) {
            audioController.playUiClick()
        }
    }

    fun playMoveFeedback(previous: GameState, updated: GameState, movedPlayer: Player) {
        if (updated == previous) return
        when (updated.status) {
            GameStatus.IN_PROGRESS -> {
                if (movedPlayer == Player.X) audioController.playPlaceX()
                else audioController.playPlaceO()
            }
            GameStatus.X_WINS -> audioController.playVictory()
            GameStatus.O_WINS -> {
                if (updated.gameMode == GameMode.VS_AI) audioController.playDefeat()
                else audioController.playVictory()
            }
            GameStatus.DRAW -> audioController.playDraw()
        }
    }

    BackHandler(enabled = selectedMode != null) {
        audioController.playUiClick()
        selectedMode = null
    }

    val activeMode = selectedMode
    if (activeMode == null) {
        MainMenuContent(
            isSoundEnabled = isSoundEnabled,
            onToggleSound = toggleSound,
            onSelectMode = { mode ->
                audioController.playStartGame()
                gameState = TicTacYorEngine.startNewSession(mode)
                selectedMode = mode
            },
            onExitApp = {
                audioController.playUiClick()
                onExitApp()
            },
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
                val previous = gameState
                val updated = TicTacYorEngine.makeAiMove(previous)
                gameState = updated
                playMoveFeedback(previous, updated, Player.O)
            }
        }

        TicTacYorContent(
            state = gameState,
            isSoundEnabled = isSoundEnabled,
            onToggleSound = toggleSound,
            onCellClick = { index ->
                val isHumanTurn =
                    gameState.gameMode != GameMode.VS_AI || gameState.currentPlayer == Player.X
                if (isHumanTurn) {
                    val previous = gameState
                    val mover = previous.currentPlayer
                    val updated = TicTacYorEngine.makeMove(previous, index)
                    gameState = updated
                    playMoveFeedback(previous, updated, mover)
                }
            },
            onNewGame = {
                audioController.playUiClick()
                gameState = TicTacYorEngine.resetBoard(gameState)
            },
            onResetScores = {
                audioController.playReset()
                gameState = TicTacYorEngine.resetAll(gameState.gameMode)
            },
            onBackToMenu = {
                audioController.playUiClick()
                selectedMode = null
            },
            modifier = modifier,
        )
    }
}

@Composable
fun MainMenuContent(
    isSoundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onSelectMode: (GameMode) -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArcadeColors.Surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top HUD Status Strip + App Title
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .background(ArcadeColors.Success)
                                    .border(1.dp, ArcadeColors.OnSuccess),
                            )
                            Text(
                                text = "1UP READY",
                                style = MaterialTheme.typography.labelMedium,
                                color = ArcadeColors.OnSurfaceVariant,
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(ArcadeColors.SurfaceContainerHigh)
                                    .border(2.dp, ArcadeColors.Tertiary)
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = "ARCADE",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ArcadeColors.Tertiary,
                                )
                            }
                            SoundToggleButton(
                                isSoundEnabled = isSoundEnabled,
                                onToggleSound = onToggleSound,
                            )
                        }
                    }

                    HorizontalDivider(
                        thickness = 2.dp,
                        color = ArcadeColors.OutlineVariant,
                    )
                }

                PixelTitleText(
                    text = stringResource(R.string.app_name),
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            // Centerpiece Marquee + Mode Buttons
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                ArcadeMarqueeCard(modifier = Modifier.fillMaxWidth())

                Text(
                    text = "Elige el modo de juego",
                    style = MaterialTheme.typography.labelLarge,
                    color = ArcadeColors.Tertiary,
                    textAlign = TextAlign.Center,
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Primary CTA: Jugar contra la IA
                    ArcadeButton(
                        onClick = { onSelectMode(GameMode.VS_AI) },
                        containerColor = ArcadeColors.Primary,
                        contentColor = ArcadeColors.OnPrimary,
                        borderColor = ArcadeColors.OnPrimary,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Jugar contra la IA" },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(ArcadeColors.PrimaryContainer)
                                    .border(2.dp, ArcadeColors.OnPrimary)
                                    .padding(8.dp),
                            ) {
                                PixelRobotIcon(
                                    tint = ArcadeColors.OnPrimaryContainer,
                                    eyeColor = ArcadeColors.PrimaryContainer,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Jugar contra la IA",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ArcadeColors.OnPrimary,
                                )
                                Text(
                                    text = "Un jugador (Tú eres X vs IA)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArcadeColors.OnPrimary,
                                )
                            }
                        }
                    }

                    // Secondary CTA: Jugar entre dos
                    ArcadeButton(
                        onClick = { onSelectMode(GameMode.TWO_PLAYERS) },
                        containerColor = ArcadeColors.SecondaryContainer,
                        contentColor = ArcadeColors.OnSecondaryContainer,
                        borderColor = ArcadeColors.Secondary,
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "Jugar entre dos" },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(ArcadeColors.Secondary)
                                    .border(2.dp, ArcadeColors.OnSecondary)
                                    .padding(8.dp),
                            ) {
                                PixelTwoPlayersIcon(tint = ArcadeColors.OnSecondary)
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Jugar entre dos",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ArcadeColors.OnSecondaryContainer,
                                )
                                Text(
                                    text = "Dos jugadores en el mismo dispositivo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ArcadeColors.OnSecondaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Exit Action + Edition Footer
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ArcadeButton(
                    onClick = onExitApp,
                    containerColor = ArcadeColors.SurfaceContainer,
                    contentColor = ArcadeColors.OnSurface,
                    borderColor = ArcadeColors.OutlineVariant,
                    showBevel = false,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "Salir de la aplicación" },
                ) {
                    Text(
                        text = "Salir",
                        style = MaterialTheme.typography.labelLarge,
                        color = ArcadeColors.OnSurface,
                    )
                }

                Text(
                    text = "EDICIÓN 8-BIT",
                    style = MaterialTheme.typography.bodySmall,
                    color = ArcadeColors.Outline,
                    textAlign = TextAlign.Center,
                )
            }
        }

        CrtScanlinesOverlay()
    }
}

@Composable
private fun ArcadeMarqueeCard(modifier: Modifier = Modifier) {
    ArcadePanel(
        containerColor = ArcadeColors.SurfaceContainerLowest,
        borderColor = ArcadeColors.OutlineVariant,
        borderWidth = 4.dp,
        shadowOffset = 4.dp,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HudCornerBrackets(modifier = Modifier.matchParentSize())

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // Player 1 (X)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ArcadePanel(
                            containerColor = ArcadeColors.SurfaceContainer,
                            borderColor = ArcadeColors.Primary,
                            borderWidth = 2.dp,
                            shadowOffset = 2.dp,
                        ) {
                            PixelXSprite(
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(54.dp),
                            )
                        }
                        Text(
                            text = "JUGADOR 1",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeColors.Primary,
                        )
                    }

                    // Center VS Badge
                    ArcadePanel(
                        containerColor = ArcadeColors.Tertiary,
                        borderColor = ArcadeColors.OnTertiary,
                        borderWidth = 2.dp,
                        shadowOffset = 2.dp,
                    ) {
                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleLarge,
                            color = ArcadeColors.OnTertiary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }

                    // Rival (O)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ArcadePanel(
                            containerColor = ArcadeColors.SurfaceContainer,
                            borderColor = ArcadeColors.Secondary,
                            borderWidth = 2.dp,
                            shadowOffset = 2.dp,
                        ) {
                            PixelOSprite(
                                modifier = Modifier
                                    .padding(10.dp)
                                    .size(54.dp),
                            )
                        }
                        Text(
                            text = "RIVAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = ArcadeColors.Secondary,
                        )
                    }
                }

                PixelDitherBar()
            }
        }
    }
}

@Composable
fun TicTacYorContent(
    state: GameState,
    isSoundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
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
    val modeBadgeBorder = when (state.gameMode) {
        GameMode.VS_AI -> ArcadeColors.Primary
        GameMode.TWO_PLAYERS -> ArcadeColors.Secondary
    }
    val modeBadgeBg = when (state.gameMode) {
        GameMode.VS_AI -> ArcadeColors.PrimaryContainer
        GameMode.TWO_PLAYERS -> ArcadeColors.SecondaryContainer
    }
    val modeBadgeText = when (state.gameMode) {
        GameMode.VS_AI -> ArcadeColors.OnPrimaryContainer
        GameMode.TWO_PLAYERS -> ArcadeColors.OnSecondaryContainer
    }

    val isBoardInteractive = state.status == GameStatus.IN_PROGRESS &&
        !(state.gameMode == GameMode.VS_AI && state.currentPlayer == Player.O)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ArcadeColors.Surface),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Bar: Back Button, Mode Badge, and Title
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ArcadeButton(
                        onClick = onBackToMenu,
                        containerColor = ArcadeColors.SurfaceContainerHigh,
                        contentColor = ArcadeColors.OnSurface,
                        borderColor = ArcadeColors.OutlineVariant,
                        shadowOffset = 2.dp,
                        showBevel = false,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.semantics {
                            contentDescription = "Volver al menú inicial"
                        },
                    ) {
                        Text(
                            text = "< Menú",
                            style = MaterialTheme.typography.labelMedium,
                            color = ArcadeColors.OnSurface,
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .background(modeBadgeBg)
                                .border(2.dp, modeBadgeBorder)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Text(
                                text = modeSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = modeBadgeText,
                            )
                        }
                        SoundToggleButton(
                            isSoundEnabled = isSoundEnabled,
                            onToggleSound = onToggleSound,
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ArcadeColors.OnSurface,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                HorizontalDivider(
                    thickness = 4.dp,
                    color = ArcadeColors.OutlineVariant,
                )
            }

            // Main Game Content: Scoreboard, Status Banner, 3x3 Board
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ScoreboardRow(
                    gameMode = state.gameMode,
                    xScore = state.xScore,
                    drawScore = state.drawScore,
                    oScore = state.oScore,
                    activePlayer = when (state.status) {
                        GameStatus.IN_PROGRESS -> state.currentPlayer
                        GameStatus.X_WINS -> Player.X
                        GameStatus.O_WINS -> Player.O
                        GameStatus.DRAW -> null
                    },
                    modifier = Modifier.fillMaxWidth(),
                )

                StatusBanner(
                    state = state,
                    modifier = Modifier.fillMaxWidth(),
                )

                GameBoard(
                    board = state.board,
                    winningLine = state.winningLine,
                    isInteractive = isBoardInteractive,
                    onCellClick = onCellClick,
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth(),
                )
            }

            // Bottom Action Buttons: Nueva + Reset
            Row(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ArcadeButton(
                    onClick = onNewGame,
                    containerColor = ArcadeColors.Primary,
                    contentColor = ArcadeColors.OnPrimary,
                    borderColor = ArcadeColors.OnPrimary,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Nueva",
                        style = MaterialTheme.typography.labelLarge,
                        color = ArcadeColors.OnPrimary,
                    )
                }

                ArcadeButton(
                    onClick = onResetScores,
                    containerColor = ArcadeColors.SurfaceContainer,
                    contentColor = ArcadeColors.OnSurface,
                    borderColor = ArcadeColors.OutlineVariant,
                    showBevel = false,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Reset",
                        style = MaterialTheme.typography.labelLarge,
                        color = ArcadeColors.OnSurface,
                    )
                }
            }
        }

        CrtScanlinesOverlay()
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
    val xLabel = if (gameMode == GameMode.VS_AI) "Tú (X)" else "Jug. X"
    val oLabel = if (gameMode == GameMode.VS_AI) "IA (O)" else "Jug. O"

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ScoreCard(
            label = xLabel,
            score = xScore,
            isActive = activePlayer == Player.X,
            accentColor = ArcadeColors.Primary,
            modifier = Modifier.weight(1f),
        )
        ScoreCard(
            label = "Empates",
            score = drawScore,
            isActive = false,
            accentColor = ArcadeColors.OnSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        ScoreCard(
            label = oLabel,
            score = oScore,
            isActive = activePlayer == Player.O,
            accentColor = ArcadeColors.Secondary,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ScoreCard(
    label: String,
    score: Int,
    isActive: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    ArcadePanel(
        containerColor = if (isActive) {
            ArcadeColors.SurfaceContainerHigh
        } else {
            ArcadeColors.SurfaceContainerLow
        },
        borderColor = if (isActive) accentColor else ArcadeColors.OutlineVariant,
        borderWidth = 2.dp,
        shadowOffset = 2.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (isActive) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(accentColor),
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = ArcadeColors.OnSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private data class BannerStyle(
    val message: String,
    val containerColor: Color,
    val borderColor: Color,
    val contentColor: Color,
    val showTrophy: Boolean = false,
)

@Composable
private fun StatusBanner(
    state: GameState,
    modifier: Modifier = Modifier,
) {
    val isVsAi = state.gameMode == GameMode.VS_AI
    val banner = when (state.status) {
        GameStatus.IN_PROGRESS -> when (state.currentPlayer) {
            Player.X -> BannerStyle(
                message = if (isVsAi) "Tu turno (X)" else "Turno de X",
                containerColor = ArcadeColors.PrimaryContainer,
                borderColor = ArcadeColors.Primary,
                contentColor = ArcadeColors.OnPrimaryContainer,
            )
            Player.O -> BannerStyle(
                message = if (isVsAi) "Turno IA (O)..." else "Turno de O",
                containerColor = ArcadeColors.SecondaryContainer,
                borderColor = ArcadeColors.Secondary,
                contentColor = ArcadeColors.OnSecondaryContainer,
            )
        }
        GameStatus.X_WINS -> BannerStyle(
            message = if (isVsAi) "¡Ganaste!" else "¡Ganó X!",
            containerColor = ArcadeColors.Success,
            borderColor = ArcadeColors.OnSuccess,
            contentColor = ArcadeColors.OnSuccess,
            showTrophy = true,
        )
        GameStatus.O_WINS -> BannerStyle(
            message = if (isVsAi) "¡Ganó la IA!" else "¡Ganó O!",
            containerColor = if (isVsAi) ArcadeColors.Secondary else ArcadeColors.Success,
            borderColor = if (isVsAi) ArcadeColors.OnSecondary else ArcadeColors.OnSuccess,
            contentColor = if (isVsAi) ArcadeColors.OnSecondary else ArcadeColors.OnSuccess,
            showTrophy = !isVsAi,
        )
        GameStatus.DRAW -> BannerStyle(
            message = "¡Empate!",
            containerColor = ArcadeColors.TertiaryContainer,
            borderColor = ArcadeColors.Tertiary,
            contentColor = ArcadeColors.OnTertiaryContainer,
        )
    }

    ArcadePanel(
        containerColor = banner.containerColor,
        borderColor = banner.borderColor,
        borderWidth = 2.dp,
        shadowOffset = 4.dp,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (banner.showTrophy) {
                PixelTrophyIcon(tint = banner.contentColor)
            }
            Text(
                text = banner.message,
                style = MaterialTheme.typography.headlineMedium,
                color = banner.contentColor,
                textAlign = TextAlign.Center,
            )
        }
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
    ArcadePanel(
        containerColor = ArcadeColors.SurfaceContainerLowest,
        borderColor = ArcadeColors.OutlineVariant,
        borderWidth = 4.dp,
        shadowOffset = 4.dp,
        modifier = modifier,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HudCornerBrackets(modifier = Modifier.matchParentSize())

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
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

                if (winningLine.size == 3) {
                    WinningLineOverlay(
                        winningLine = winningLine,
                        modifier = Modifier.matchParentSize(),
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
    val cellStateLabel = when {
        isWinningCell && player == Player.X -> "X ganadora"
        isWinningCell && player == Player.O -> "O ganadora"
        player == Player.X -> "X"
        player == Player.O -> "O"
        else -> "vacía"
    }
    val cellDescription = "Casilla ${index + 1}, $cellStateLabel"

    val containerColor = when {
        isWinningCell && player == Player.X -> ArcadeColors.PrimaryContainer
        isWinningCell && player == Player.O -> ArcadeColors.SecondaryContainer
        player != null -> ArcadeColors.SurfaceContainer
        else -> ArcadeColors.SurfaceContainerHigh
    }

    val borderColor = when {
        isWinningCell -> ArcadeColors.Success
        else -> ArcadeColors.OutlineVariant
    }

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shadowOffset = 2.dp

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                if (!isPressed || !enabled) {
                    val offsetPx = shadowOffset.toPx()
                    drawRect(
                        color = ArcadeColors.Shadow,
                        topLeft = Offset(offsetPx, offsetPx),
                        size = size,
                    )
                }
            }
            .offset(
                x = if (isPressed && enabled) shadowOffset else 0.dp,
                y = if (isPressed && enabled) shadowOffset else 0.dp,
            )
            .background(containerColor)
            .border(if (isWinningCell) 3.dp else 2.dp, borderColor)
            .semantics { contentDescription = cellDescription }
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        when (player) {
            Player.X -> PixelXSprite(modifier = Modifier.size(54.dp))
            Player.O -> PixelOSprite(modifier = Modifier.size(54.dp))
            null -> Unit
        }
    }
}

@Composable
private fun SoundToggleButton(
    isSoundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val label = if (isSoundEnabled) "Silenciar sonido" else "Activar sonido"
    ArcadeButton(
        onClick = onToggleSound,
        containerColor = ArcadeColors.SurfaceContainerHigh,
        contentColor = if (isSoundEnabled) ArcadeColors.Primary else ArcadeColors.OnSurfaceVariant,
        borderColor = if (isSoundEnabled) ArcadeColors.Primary else ArcadeColors.OutlineVariant,
        shadowOffset = 2.dp,
        showBevel = false,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        modifier = modifier.semantics { contentDescription = label },
    ) {
        PixelSpeakerIcon(
            isSoundEnabled = isSoundEnabled,
            tint = if (isSoundEnabled) ArcadeColors.Primary else ArcadeColors.OnSurfaceVariant,
            mutedAccent = ArcadeColors.Secondary,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844)
@Composable
private fun MainMenuPreview() {
    TicTacYorTheme {
        MainMenuContent(
            onSelectMode = {},
            onExitApp = {},
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, widthDp = 390, heightDp = 844)
@Composable
private fun TicTacYorScreenPreview() {
    TicTacYorTheme {
        TicTacYorContent(
            state = GameState(
                board = listOf(
                    Player.X, Player.O, null,
                    null, Player.X, Player.O,
                    null, null, Player.X,
                ),
                currentPlayer = Player.X,
                status = GameStatus.X_WINS,
                winningLine = listOf(0, 4, 8),
                xScore = 2,
                oScore = 1,
                drawScore = 1,
                gameMode = GameMode.VS_AI,
            ),
            onCellClick = {},
            onNewGame = {},
            onResetScores = {},
            onBackToMenu = {},
        )
    }
}
