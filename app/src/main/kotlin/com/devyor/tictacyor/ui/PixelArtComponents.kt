package com.devyor.tictacyor.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.devyor.tictacyor.ui.theme.ArcadeColors

/**
 * Subtle CRT horizontal scanlines overlay (2dp transparent / 2dp dark stripe)
 * placed over the nocturnal arcade backdrop without blocking touch input.
 */
@Composable
fun CrtScanlinesOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val stripeHeight = 2.dp.toPx()
        val period = stripeHeight * 2f
        var y = stripeHeight
        val scanColor = ArcadeColors.Shadow.copy(alpha = 0.22f)
        while (y < size.height) {
            drawRect(
                color = scanColor,
                topLeft = Offset(0f, y),
                size = Size(size.width, stripeHeight),
            )
            y += period
        }
    }
}

/**
 * Pixel-art container with crisp 0.dp corners, solid border, hard offset arcade shadow,
 * and optional inner 3dp top/bottom pixel bevel.
 */
@Composable
fun ArcadePanel(
    containerColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    showBevel: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                val offsetPx = shadowOffset.toPx()
                drawRect(
                    color = ArcadeColors.Shadow,
                    topLeft = Offset(offsetPx, offsetPx),
                    size = size,
                )
            }
            .background(containerColor)
            .drawWithContent {
                drawContent()
                if (showBevel) {
                    val bevelPx = 3.dp.toPx()
                    val borderPx = borderWidth.toPx()
                    drawRect(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(borderPx, borderPx),
                        size = Size(size.width - borderPx * 2f, bevelPx),
                    )
                    drawRect(
                        color = Color.Black.copy(alpha = 0.24f),
                        topLeft = Offset(borderPx, size.height - borderPx - bevelPx),
                        size = Size(size.width - borderPx * 2f, bevelPx),
                    )
                }
            }
            .border(borderWidth, borderColor),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Tactile 8-bit arcade microswitch button:
 * - Default: hard offset shadow + optional inner pixel bevel.
 * - Pressed: snaps (+shadowOffset, +shadowOffset) and collapses its offset shadow to 0.dp.
 */
@Composable
fun ArcadeButton(
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderWidth: Dp = 2.dp,
    shadowOffset: Dp = 4.dp,
    showBevel: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val effectiveAlpha = if (enabled) 1f else 0.45f

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                if (!isPressed && enabled) {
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
            .background(containerColor.copy(alpha = effectiveAlpha))
            .drawWithContent {
                drawContent()
                if (showBevel && enabled) {
                    val bevelPx = 3.dp.toPx()
                    val borderPx = borderWidth.toPx()
                    drawRect(
                        color = Color.White.copy(alpha = 0.30f),
                        topLeft = Offset(borderPx, borderPx),
                        size = Size(size.width - borderPx * 2f, bevelPx),
                    )
                    drawRect(
                        color = Color.Black.copy(alpha = 0.25f),
                        topLeft = Offset(borderPx, size.height - borderPx - bevelPx),
                        size = Size(size.width - borderPx * 2f, bevelPx),
                    )
                }
            }
            .border(borderWidth, borderColor.copy(alpha = effectiveAlpha))
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor.copy(alpha = effectiveAlpha)) {
            content()
        }
    }
}

/**
 * Draws the 4 gold pixel-stepped HUD corner brackets over a marquee or game board frame.
 */
@Composable
fun HudCornerBrackets(
    modifier: Modifier = Modifier,
    bracketColor: Color = ArcadeColors.Tertiary,
    bracketLength: Dp = 12.dp,
    strokeWidth: Dp = 4.dp,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val len = bracketLength.toPx()
        val sw = strokeWidth.toPx()

        // Top-left
        drawRect(bracketColor, Offset(0f, 0f), Size(len, sw))
        drawRect(bracketColor, Offset(0f, 0f), Size(sw, len))

        // Top-right
        drawRect(bracketColor, Offset(size.width - len, 0f), Size(len, sw))
        drawRect(bracketColor, Offset(size.width - sw, 0f), Size(sw, len))

        // Bottom-left
        drawRect(bracketColor, Offset(0f, size.height - sw), Size(len, sw))
        drawRect(bracketColor, Offset(0f, size.height - len), Size(sw, len))

        // Bottom-right
        drawRect(bracketColor, Offset(size.width - len, size.height - sw), Size(len, sw))
        drawRect(bracketColor, Offset(size.width - sw, size.height - len), Size(sw, len))
    }
}

/**
 * Decorative 8-bit checkerboard pixel dither strip for the marquee footer.
 */
@Composable
fun PixelDitherBar(
    modifier: Modifier = Modifier,
    pixelColor: Color = ArcadeColors.SurfaceContainerHigh,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp),
    ) {
        val cell = 4.dp.toPx()
        val cols = (size.width / cell).toInt()
        val rows = (size.height / cell).toInt().coerceAtLeast(2)
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                if ((row + col) % 2 == 0) {
                    drawRect(
                        color = pixelColor,
                        topLeft = Offset(col * cell, row * cell),
                        size = Size(cell, cell),
                    )
                }
            }
        }
    }
}

/**
 * Arcade marquee title with dual hard pixel drop shadows (#00363D + #070612).
 */
@Composable
fun PixelTitleText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displayMedium,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = style,
            color = ArcadeColors.Shadow,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = 5.dp, y = 5.dp),
        )
        Text(
            text = text,
            style = style,
            color = ArcadeColors.PrimaryContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.offset(x = 2.5.dp, y = 2.5.dp),
        )
        Text(
            text = text,
            style = style,
            color = ArcadeColors.OnSurface,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 12x12 pixel-art cyan "X" sprite translated 1:1 from Stitch's crispEdges SVG.
 */
@Composable
fun PixelXSprite(modifier: Modifier = Modifier.size(52.dp)) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 12f
        val ox = (size.width - u * 12f) / 2f
        val oy = (size.height - u * 12f) / 2f

        fun pxRect(x: Int, y: Int, w: Int, h: Int, color: Color) {
            drawRect(
                color = color,
                topLeft = Offset(ox + x * u, oy + y * u),
                size = Size(w * u, h * u),
            )
        }

        // Drop-depth shadow
        pxRect(2, 2, 2, 2, ArcadeColors.PrimaryPixelShadow)
        pxRect(8, 2, 2, 2, ArcadeColors.PrimaryPixelShadow)
        pxRect(4, 4, 4, 4, ArcadeColors.PrimaryPixelShadow)
        pxRect(2, 8, 2, 2, ArcadeColors.PrimaryPixelShadow)
        pxRect(8, 8, 2, 2, ArcadeColors.PrimaryPixelShadow)

        // Main cyan pixel X
        pxRect(1, 1, 2, 2, ArcadeColors.Primary)
        pxRect(3, 3, 2, 2, ArcadeColors.Primary)
        pxRect(5, 5, 2, 2, ArcadeColors.Primary)
        pxRect(7, 7, 2, 2, ArcadeColors.Primary)
        pxRect(9, 9, 2, 2, ArcadeColors.Primary)
        pxRect(9, 1, 2, 2, ArcadeColors.Primary)
        pxRect(7, 3, 2, 2, ArcadeColors.Primary)
        pxRect(3, 7, 2, 2, ArcadeColors.Primary)
        pxRect(1, 9, 2, 2, ArcadeColors.Primary)

        // Specular highlights
        pxRect(1, 1, 1, 1, ArcadeColors.OnPrimaryContainer)
        pxRect(9, 1, 1, 1, ArcadeColors.OnPrimaryContainer)
        pxRect(5, 5, 1, 1, ArcadeColors.OnPrimaryContainer)
    }
}

/**
 * 12x12 pixel-art hot magenta "O" sprite translated 1:1 from Stitch's crispEdges SVG.
 */
@Composable
fun PixelOSprite(modifier: Modifier = Modifier.size(52.dp)) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 12f
        val ox = (size.width - u * 12f) / 2f
        val oy = (size.height - u * 12f) / 2f

        fun pxRect(x: Int, y: Int, w: Int, h: Int, color: Color) {
            drawRect(
                color = color,
                topLeft = Offset(ox + x * u, oy + y * u),
                size = Size(w * u, h * u),
            )
        }

        // Drop-depth shadow
        pxRect(4, 2, 5, 2, ArcadeColors.SecondaryContainer)
        pxRect(4, 9, 5, 2, ArcadeColors.SecondaryContainer)
        pxRect(2, 4, 2, 5, ArcadeColors.SecondaryContainer)
        pxRect(9, 4, 2, 5, ArcadeColors.SecondaryContainer)

        // Main magenta pixel O
        pxRect(3, 1, 6, 2, ArcadeColors.Secondary)
        pxRect(3, 9, 6, 2, ArcadeColors.Secondary)
        pxRect(1, 3, 2, 6, ArcadeColors.Secondary)
        pxRect(9, 3, 2, 6, ArcadeColors.Secondary)
        pxRect(2, 2, 2, 2, ArcadeColors.Secondary)
        pxRect(8, 2, 2, 2, ArcadeColors.Secondary)
        pxRect(2, 8, 2, 2, ArcadeColors.Secondary)
        pxRect(8, 8, 2, 2, ArcadeColors.Secondary)

        // Specular highlights
        pxRect(3, 1, 2, 1, ArcadeColors.OnSecondaryContainer)
        pxRect(1, 3, 1, 2, ArcadeColors.OnSecondaryContainer)
    }
}

/**
 * 12x12 pixel robot icon for "Jugar contra la IA".
 */
@Composable
fun PixelRobotIcon(
    tint: Color = ArcadeColors.OnPrimaryContainer,
    eyeColor: Color = ArcadeColors.PrimaryContainer,
    modifier: Modifier = Modifier.size(20.dp),
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 12f
        fun pxRect(x: Int, y: Int, w: Int, h: Int, color: Color) {
            drawRect(color, Offset(x * u, y * u), Size(w * u, h * u))
        }
        pxRect(5, 1, 2, 1, tint)
        pxRect(2, 2, 8, 7, tint)
        pxRect(3, 4, 2, 2, eyeColor)
        pxRect(7, 4, 2, 2, eyeColor)
        pxRect(4, 7, 4, 1, eyeColor)
        pxRect(1, 4, 1, 3, tint)
        pxRect(10, 4, 1, 3, tint)
    }
}

/**
 * 12x12 pixel 2-player icon for "Jugar entre dos".
 */
@Composable
fun PixelTwoPlayersIcon(
    tint: Color = ArcadeColors.OnSecondary,
    modifier: Modifier = Modifier.size(20.dp),
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 12f
        fun pxRect(x: Int, y: Int, w: Int, h: Int) {
            drawRect(tint, Offset(x * u, y * u), Size(w * u, h * u))
        }
        pxRect(2, 2, 3, 3)
        pxRect(1, 6, 5, 4)
        pxRect(7, 2, 3, 3)
        pxRect(6, 6, 5, 4)
    }
}

/**
 * 10x10 pixel trophy icon for the victory status banner.
 */
@Composable
fun PixelTrophyIcon(
    tint: Color = ArcadeColors.OnSuccess,
    modifier: Modifier = Modifier.size(20.dp),
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 10f
        fun pxRect(x: Int, y: Int, w: Int, h: Int) {
            drawRect(tint, Offset(x * u, y * u), Size(w * u, h * u))
        }
        pxRect(2, 1, 6, 4)
        pxRect(1, 2, 1, 2)
        pxRect(8, 2, 1, 2)
        pxRect(4, 5, 2, 2)
        pxRect(3, 7, 4, 2)
    }
}

/**
 * 12x12 pixel-art speaker icon for toggling 8-bit music and sound effects.
 */
@Composable
fun PixelSpeakerIcon(
    isSoundEnabled: Boolean,
    tint: Color = ArcadeColors.OnSurface,
    mutedAccent: Color = ArcadeColors.Secondary,
    modifier: Modifier = Modifier.size(16.dp),
) {
    Canvas(modifier = modifier) {
        val u = size.minDimension / 12f
        fun pxRect(x: Int, y: Int, w: Int, h: Int, color: Color = tint) {
            drawRect(color, Offset(x * u, y * u), Size(w * u, h * u))
        }
        // Speaker body & cone
        pxRect(1, 4, 2, 4)
        pxRect(3, 3, 2, 6)
        pxRect(5, 2, 1, 8)

        if (isSoundEnabled) {
            // Inner wave
            pxRect(7, 4, 1, 4)
            // Outer wave
            pxRect(9, 2, 1, 2)
            pxRect(10, 4, 1, 4)
            pxRect(9, 8, 1, 2)
        } else {
            // Pixel X mute mark
            pxRect(7, 4, 1, 1, mutedAccent)
            pxRect(8, 5, 1, 1, mutedAccent)
            pxRect(9, 6, 1, 1, mutedAccent)
            pxRect(10, 7, 1, 1, mutedAccent)
            pxRect(10, 4, 1, 1, mutedAccent)
            pxRect(9, 5, 1, 1, mutedAccent)
            pxRect(8, 6, 1, 1, mutedAccent)
            pxRect(7, 7, 1, 1, mutedAccent)
        }
    }
}

/**
 * Dashed arcade gold pixel strike-through line rendered over any winning 3-in-a-row line.
 */
@Composable
fun WinningLineOverlay(
    winningLine: List<Int>,
    modifier: Modifier = Modifier,
) {
    if (winningLine.size != 3) return
    val startIdx = winningLine.first()
    val endIdx = winningLine.last()

    Canvas(modifier = modifier.fillMaxSize()) {
        val startRow = startIdx / 3
        val startCol = startIdx % 3
        val endRow = endIdx / 3
        val endCol = endIdx % 3

        val cellW = size.width / 3f
        val cellH = size.height / 3f

        val startCenter = Offset(
            x = cellW * (startCol + 0.5f),
            y = cellH * (startRow + 0.5f),
        )
        val endCenter = Offset(
            x = cellW * (endCol + 0.5f),
            y = cellH * (endRow + 0.5f),
        )

        val dash = 12.dp.toPx()
        val gap = 7.dp.toPx()
        val stroke = 8.dp.toPx()

        // Hard dark outline beneath gold strike-through for crisp contrast
        drawLine(
            color = ArcadeColors.Shadow,
            start = startCenter + Offset(2.dp.toPx(), 2.dp.toPx()),
            end = endCenter + Offset(2.dp.toPx(), 2.dp.toPx()),
            strokeWidth = stroke + 2.dp.toPx(),
            cap = StrokeCap.Square,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f),
        )
        drawLine(
            color = ArcadeColors.Tertiary,
            start = startCenter,
            end = endCenter,
            strokeWidth = stroke,
            cap = StrokeCap.Square,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap), 0f),
        )
    }
}
