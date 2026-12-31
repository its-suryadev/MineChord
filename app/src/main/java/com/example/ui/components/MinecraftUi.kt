package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBedrockBg
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDeepslateSurface
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McEmerald
import com.example.ui.theme.McGoldYellow
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McRedstoneRed
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McStoneSlot
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import com.example.ui.theme.MonoFontFamily
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private fun pixelHash(index: Int, side: Int, seed: Int = 7919): Int {
    var h = index * 374761393 + side * 668265263 + seed * 1442695041
    h = (h xor (h ushr 13)) * 1274126177
    return (h xor (h ushr 16)) and 0x7FFFFFFF
}

/**
 * Draws a lightweight broken/chipped pixel frame around any box, handle, dot, or hotbar slot.
 * Never renders a solid continuous line — edges are composed of distinct fractured pixel chunks.
 */
fun DrawScope.drawBrokenPixelFrame(
    color: Color,
    pixelSizePx: Float = 2.dp.toPx(),
    seed: Int = 31,
    gapChancePercent: Int = 26,
    drawCrumbs: Boolean = true,
    insetPx: Float = 0f
) {
    val p = pixelSizePx.coerceAtLeast(1.25f)
    val left = insetPx
    val top = insetPx
    val w = (size.width - insetPx * 2f).coerceAtLeast(0f)
    val h = (size.height - insetPx * 2f).coerceAtLeast(0f)
    if (w < p * 2f || h < p * 2f) return

    val step = (p * 1.9f).coerceAtLeast(2.5f)
    val right = left + w - p
    val bottom = top + h - p

    // Top edge broken pixel chunks
    var idx = 0
    var x = left + p
    while (x < left + w - p * 1.2f) {
        val hVal = pixelHash(idx, 0, seed)
        val bucket = hVal % 100
        val segW = (if (bucket % 3 == 0) p * 2.1f else p * 1.35f).coerceAtMost((left + w - p) - x)
        if (segW > 0.5f) {
            if (bucket >= gapChancePercent) {
                val yOff = if (bucket > 84) p * 0.65f else 0f
                drawRect(color = color, topLeft = Offset(x, top + yOff), size = Size(segW, p))
            } else if (drawCrumbs && bucket < 11) {
                // Detached chipped pixel crumb hovering slightly off the rim
                drawRect(
                    color = color.copy(alpha = 0.72f),
                    topLeft = Offset(x + p * 0.2f, top - p * 0.85f),
                    size = Size(p * 0.85f, p * 0.85f)
                )
            }
        }
        x += step + (hVal % 3) * (p * 0.35f)
        idx++
    }

    // Bottom edge broken pixel chunks
    idx = 0
    x = left + p
    while (x < left + w - p * 1.2f) {
        val hVal = pixelHash(idx, 1, seed)
        val bucket = hVal % 100
        val segW = (if (bucket % 3 == 0) p * 2.2f else p * 1.35f).coerceAtMost((left + w - p) - x)
        if (segW > 0.5f) {
            if (bucket >= gapChancePercent) {
                val yOff = if (bucket > 82) -p * 0.65f else 0f
                drawRect(color = color, topLeft = Offset(x, bottom + yOff), size = Size(segW, p))
            } else if (drawCrumbs && bucket < 11) {
                drawRect(
                    color = color.copy(alpha = 0.72f),
                    topLeft = Offset(x, bottom + p * 0.95f),
                    size = Size(p * 0.85f, p * 0.85f)
                )
            }
        }
        x += step + (hVal % 3) * (p * 0.35f)
        idx++
    }

    // Left edge broken pixel chunks
    idx = 0
    var y = top + p
    while (y < top + h - p * 1.2f) {
        val hVal = pixelHash(idx, 2, seed)
        val bucket = hVal % 100
        val segH = (if (bucket % 2 == 0) p * 1.9f else p * 1.25f).coerceAtMost((top + h - p) - y)
        if (segH > 0.5f && bucket >= gapChancePercent) {
            val xOff = if (bucket > 84) p * 0.6f else 0f
            drawRect(color = color, topLeft = Offset(left + xOff, y), size = Size(p, segH))
        }
        y += step + (hVal % 2) * (p * 0.4f)
        idx++
    }

    // Right edge broken pixel chunks
    idx = 0
    y = top + p
    while (y < top + h - p * 1.2f) {
        val hVal = pixelHash(idx, 3, seed)
        val bucket = hVal % 100
        val segH = (if (bucket % 2 == 0) p * 1.9f else p * 1.25f).coerceAtMost((top + h - p) - y)
        if (segH > 0.5f && bucket >= gapChancePercent) {
            val xOff = if (bucket > 84) -p * 0.6f else 0f
            drawRect(color = color, topLeft = Offset(right + xOff, y), size = Size(p, segH))
        }
        y += step + (hVal % 2) * (p * 0.4f)
        idx++
    }
}

/**
 * Modifier for thin broken/fragmented pixel borders (replacing solid Modifier.border).
 */
fun Modifier.brokenPixelOutline(
    color: Color = McObsidianInk,
    pixelSize: Dp = 2.dp,
    seed: Int = 31,
    gapChancePercent: Int = 28,
    drawCrumbs: Boolean = false
): Modifier = this.drawWithContent {
    drawContent()
    drawBrokenPixelFrame(
        color = color,
        pixelSizePx = pixelSize.toPx(),
        seed = seed,
        gapChancePercent = gapChancePercent,
        drawCrumbs = drawCrumbs
    )
}

/**
 * Draws an authentic broken/chipped pixelated Minecraft GUI border made of scattered
 * blocky pixel chunks, stepped corner breaks, subtle inner teeth, and detached pixel crumbs
 * — NO continuous straight outlines!
 */
fun DrawScope.drawPixelBevelBorder(
    outerColor: Color = McObsidianInk,
    highlightColor: Color = McBevelHighlight,
    shadowColor: Color = McBevelShadow,
    pixelSizePx: Float = 2.dp.toPx(),
    steppedCorners: Boolean = true,
    accentEdgeColor: Color? = null,
    innerNotchBorder: Boolean = false
) {
    val w = size.width
    val h = size.height
    val p = pixelSizePx.coerceAtLeast(1.5f)
    if (w < p * 6f || h < p * 6f) {
        drawBrokenPixelFrame(color = outerColor, pixelSizePx = p, seed = 17, gapChancePercent = 25, drawCrumbs = false)
        return
    }

    val cornerInset = if (steppedCorners) p * 1.4f else p * 0.6f
    val edgeSeed = ((w.toInt() * 7 + h.toInt() * 13) % 997) + if (innerNotchBorder) 53 else 11
    val step = p * (if (innerNotchBorder) 2.55f else 2.4f)
    val gapCutoff = if (innerNotchBorder) 26 else 22

    // 1. TOP EDGE — fractured obsidian chunks + staggered inner 3D highlight blocks
    var idx = 0
    var x = cornerInset
    while (x < w - cornerInset - p * 0.8f) {
        val hv = pixelHash(idx, 10, edgeSeed)
        val b = hv % 100
        val segW = (when {
            b > 76 -> p * 2.6f
            b > 35 -> p * 1.85f
            else -> p * 1.1f
        }).coerceAtMost((w - cornerInset) - x)

        if (segW > 0.5f) {
            when {
                b < gapCutoff -> {
                    // Broken gap — drop a tiny detached pixel crumb or recessed tooth
                    if (b < 9) {
                        drawRect(
                            color = highlightColor.copy(alpha = 0.55f),
                            topLeft = Offset(x, p * 0.9f),
                            size = Size(p * 0.95f, p * 0.95f)
                        )
                    } else if (innerNotchBorder && b in 12..18) {
                        drawRect(
                            color = (accentEdgeColor ?: highlightColor).copy(alpha = 0.72f),
                            topLeft = Offset(x + p * 0.25f, -p * 0.7f),
                            size = Size(p * 0.9f, p * 0.9f)
                        )
                    }
                }
                b > 86 -> {
                    // Double-stepped cracked pixel tooth stepping inward
                    drawRect(color = outerColor, topLeft = Offset(x, 0f), size = Size(segW, p))
                    drawRect(color = highlightColor, topLeft = Offset(x, p), size = Size(segW * 0.85f, p))
                    drawRect(color = outerColor.copy(alpha = 0.5f), topLeft = Offset(x, p * 2f), size = Size(p, p))
                }
                else -> {
                    // Detached chunky pixel segment (outer obsidian + offset inner bevel highlight)
                    drawRect(color = outerColor, topLeft = Offset(x, 0f), size = Size(segW, p))
                    if (b % 4 != 0) {
                        drawRect(
                            color = highlightColor,
                            topLeft = Offset(x + (if (b % 2 == 0) 0f else p * 0.25f), p),
                            size = Size((segW - p * 0.15f).coerceAtLeast(p * 0.8f), p)
                        )
                    }
                }
            }
        }
        x += step + (hv % 3) * (p * 0.35f)
        idx++
    }

    // 2. BOTTOM EDGE — fractured obsidian chunks + staggered inner 3D shadow blocks
    idx = 0
    x = cornerInset
    while (x < w - cornerInset - p * 0.8f) {
        val hv = pixelHash(idx, 20, edgeSeed)
        val b = hv % 100
        val segW = (when {
            b > 74 -> p * 2.5f
            b > 32 -> p * 1.8f
            else -> p * 1.15f
        }).coerceAtMost((w - cornerInset) - x)

        if (segW > 0.5f) {
            when {
                b < gapCutoff -> {
                    if (b < 10) {
                        drawRect(
                            color = shadowColor.copy(alpha = 0.72f),
                            topLeft = Offset(x, h - p * 1.85f),
                            size = Size(p * 0.95f, p * 0.95f)
                        )
                    } else if (innerNotchBorder && b in 12..19) {
                        drawRect(
                            color = outerColor.copy(alpha = 0.75f),
                            topLeft = Offset(x + p * 0.2f, h + p * 0.1f),
                            size = Size(p * 0.95f, p * 0.95f)
                        )
                    }
                }
                b > 85 -> {
                    drawRect(color = outerColor, topLeft = Offset(x, h - p), size = Size(segW, p))
                    drawRect(color = shadowColor, topLeft = Offset(x, h - p * 2f), size = Size(segW, p))
                    drawRect(color = highlightColor.copy(alpha = 0.32f), topLeft = Offset(x + p * 0.2f, h - p * 3f), size = Size(p, p))
                }
                else -> {
                    drawRect(color = outerColor, topLeft = Offset(x, h - p), size = Size(segW, p))
                    if (b % 4 != 1) {
                        drawRect(
                            color = shadowColor,
                            topLeft = Offset(x, h - p * 2f),
                            size = Size((segW - p * 0.15f).coerceAtLeast(p * 0.8f), p)
                        )
                    }
                }
            }
        }
        x += step + (hv % 3) * (p * 0.35f)
        idx++
    }

    // 3. LEFT EDGE — broken vertical pixel chunks + highlight teeth
    idx = 0
    var y = cornerInset
    while (y < h - cornerInset - p * 0.8f) {
        val hv = pixelHash(idx, 30, edgeSeed)
        val b = hv % 100
        val segH = (if (b > 58) p * 2.1f else p * 1.25f).coerceAtMost((h - cornerInset) - y)
        if (segH > 0.5f) {
            if (b >= gapCutoff + 2) {
                drawRect(color = outerColor, topLeft = Offset(0f, y), size = Size(p, segH))
                if (b % 3 != 0) {
                    drawRect(color = highlightColor, topLeft = Offset(p, y), size = Size(p, segH * 0.88f))
                }
            } else if (b < 9) {
                drawRect(
                    color = highlightColor.copy(alpha = 0.55f),
                    topLeft = Offset(p * 0.8f, y),
                    size = Size(p * 0.9f, p * 0.9f)
                )
            }
        }
        y += step + (hv % 2) * (p * 0.45f)
        idx++
    }

    // 4. RIGHT EDGE — broken vertical pixel chunks + shadow teeth
    idx = 0
    y = cornerInset
    while (y < h - cornerInset - p * 0.8f) {
        val hv = pixelHash(idx, 40, edgeSeed)
        val b = hv % 100
        val segH = (if (b > 58) p * 2.1f else p * 1.25f).coerceAtMost((h - cornerInset) - y)
        if (segH > 0.5f) {
            if (b >= gapCutoff + 2) {
                drawRect(color = outerColor, topLeft = Offset(w - p, y), size = Size(p, segH))
                if (b % 3 != 1) {
                    drawRect(color = shadowColor, topLeft = Offset(w - p * 2f, y), size = Size(p, segH * 0.88f))
                }
            } else if (b < 9) {
                drawRect(
                    color = shadowColor.copy(alpha = 0.72f),
                    topLeft = Offset(w - p * 1.75f, y),
                    size = Size(p * 0.9f, p * 0.9f)
                )
            }
        }
        y += step + (hv % 2) * (p * 0.45f)
        idx++
    }

    // 5. Chipped / broken corner pixel clusters (stepped diagonal blocks, no closed box corners)
    if (steppedCorners) {
        // Top-left cluster
        drawRect(color = outerColor, topLeft = Offset(p, p), size = Size(p, p))
        drawRect(color = highlightColor, topLeft = Offset(p * 2f, p), size = Size(p, p))
        // Top-right cluster (intentionally chipped notch)
        drawRect(color = outerColor, topLeft = Offset(w - p * 2f, p), size = Size(p, p))
        drawRect(color = outerColor.copy(alpha = 0.55f), topLeft = Offset(w - p, p * 2f), size = Size(p * 0.85f, p * 0.85f))
        // Bottom-left cluster
        drawRect(color = outerColor, topLeft = Offset(p, h - p * 2f), size = Size(p, p))
        drawRect(color = shadowColor, topLeft = Offset(p * 2f, h - p * 2f), size = Size(p, p))
        // Bottom-right cluster
        drawRect(color = outerColor, topLeft = Offset(w - p * 2f, h - p * 2f), size = Size(p, p))
        drawRect(color = shadowColor, topLeft = Offset(w - p * 3f, h - p * 2f), size = Size(p, p))
    }

    // 6. Optional bright pixel corner rivets & edge sparks on hero/active bars
    if (accentEdgeColor != null) {
        val rivet = p * 1.05f
        val inset = p * 2.1f
        drawRect(color = accentEdgeColor, topLeft = Offset(inset, inset), size = Size(rivet, rivet))
        drawRect(color = accentEdgeColor.copy(alpha = 0.82f), topLeft = Offset(w - inset - rivet, inset), size = Size(rivet, rivet))
        drawRect(color = accentEdgeColor.copy(alpha = 0.82f), topLeft = Offset(inset, h - inset - rivet), size = Size(rivet, rivet))
        drawRect(color = accentEdgeColor, topLeft = Offset(w - inset - rivet, h - inset - rivet), size = Size(rivet, rivet))
        if (innerNotchBorder && w > p * 24f) {
            drawRect(color = accentEdgeColor.copy(alpha = 0.55f), topLeft = Offset(w * 0.28f, p * 1.15f), size = Size(p, p))
            drawRect(color = accentEdgeColor.copy(alpha = 0.50f), topLeft = Offset(w * 0.67f, h - p * 2.15f), size = Size(p, p))
        }
    }
}

/**
 * Modifier adding an authentic broken-pixel Minecraft beveled frame around any rectangular composable.
 */
fun Modifier.pixelBevelBorder(
    fillColor: Color = McStonePanel,
    outerColor: Color = McObsidianInk,
    highlightColor: Color = McBevelHighlight,
    shadowColor: Color = McBevelShadow,
    pixelSize: Dp = 2.dp,
    steppedCorners: Boolean = true,
    accentCornerColor: Color? = null,
    pixelNotches: Boolean = false
): Modifier = this
    .drawBehind {
        val p = pixelSize.toPx()
        val inset = if (steppedCorners) p else 0f
        drawRect(
            color = fillColor,
            topLeft = Offset(inset, inset),
            size = Size((size.width - inset * 2f).coerceAtLeast(0f), (size.height - inset * 2f).coerceAtLeast(0f))
        )
        if (steppedCorners) {
            drawRect(
                color = fillColor,
                topLeft = Offset(p * 2f, p),
                size = Size((size.width - p * 4f).coerceAtLeast(0f), (size.height - p * 2f).coerceAtLeast(0f))
            )
        }
    }
    .drawWithContent {
        drawContent()
        drawPixelBevelBorder(
            outerColor = outerColor,
            highlightColor = highlightColor,
            shadowColor = shadowColor,
            pixelSizePx = pixelSize.toPx(),
            steppedCorners = steppedCorners,
            accentEdgeColor = accentCornerColor,
            innerNotchBorder = pixelNotches
        )
    }

/**
 * Recessed Minecraft inventory slot frame with broken-pixel dark top/left teeth
 * and chipped stone bottom/right highlight blocks.
 */
fun Modifier.pixelInsetSlot(
    fillColor: Color = McStoneSlot,
    pixelSize: Dp = 2.dp,
    outerColor: Color = McObsidianInk
): Modifier = this
    .background(fillColor, RectangleShape)
    .drawWithContent {
        drawContent()
        val p = pixelSize.toPx()
        val w = size.width
        val h = size.height
        val step = p * 2.2f
        val seed = ((w.toInt() + h.toInt()) % 113) + 19
        var i = 0
        var x = p * 0.5f
        while (x < w - p * 0.5f) {
            val ht = pixelHash(i, 1, seed) % 100
            val hb = pixelHash(i, 2, seed) % 100
            val sw = (if (ht % 2 == 0) p * 1.65f else p * 1.1f).coerceAtMost(w - x)
            if (ht > 20) {
                drawRect(color = outerColor, topLeft = Offset(x, 0f), size = Size(sw, p))
            }
            if (hb > 24) {
                drawRect(color = McBevelHighlight.copy(alpha = 0.72f), topLeft = Offset(x, h - p), size = Size(sw, p))
            }
            x += step
            i++
        }
        i = 0
        var y = p * 0.5f
        while (y < h - p * 0.5f) {
            val hl = pixelHash(i, 3, seed) % 100
            val hr = pixelHash(i, 4, seed) % 100
            val sh = (if (hl % 2 == 0) p * 1.6f else p * 1.1f).coerceAtMost(h - y)
            if (hl > 22) {
                drawRect(color = outerColor, topLeft = Offset(0f, y), size = Size(p, sh))
            }
            if (hr > 26) {
                drawRect(color = McBevelHighlight.copy(alpha = 0.70f), topLeft = Offset(w - p, y), size = Size(p, sh))
            }
            y += step
            i++
        }
    }

/**
 * Snapshot event fired when the song bar is slid down to close, spawning blocky
 * Minecraft pixel chunks that shatter apart and float gently downward.
 */
data class PixelBreakEvent(
    val id: Long,
    val topLeftInRoot: Offset,
    val widthPx: Float,
    val heightPx: Float,
    val panelColor: Color = McStonePanel,
    val elevatedColor: Color = McStoneElevated,
    val highlightColor: Color = McBevelHighlight,
    val accentColor: Color = McXpLime,
    val secondaryColor: Color = McDiamondCyan
)

private data class PixelBreakParticle(
    val startX: Float,
    val startY: Float,
    val sizePx: Float,
    val vx: Float,
    val vy: Float,
    val gravity: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val swayPhase: Float,
    val startDelaySec: Float,
    val lifeSec: Float,
    val color: Color,
    val hasHighlight: Boolean,
    val spinSpeed: Float,
    val isSpark: Boolean
)

/**
 * Full-screen hardware-accelerated overlay rendering the smooth slide-down
 * pixel-break & float-down close animation for the MineChord song bar.
 */
@Composable
fun PixelBreakOverlay(
    event: PixelBreakEvent?,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (event == null) return

    val particles = remember(event.id) {
        val rng = Random(event.id.toInt())
        val cols = 16
        val rows = 4
        val cellW = (event.widthPx / cols).coerceAtLeast(8f)
        val cellH = (event.heightPx / rows).coerceAtLeast(8f)
        val palette = listOf(
            event.panelColor,
            event.elevatedColor,
            event.highlightColor,
            McObsidianInk,
            McGrassGreen,
            event.accentColor,
            event.secondaryColor,
            McGoldYellow
        )
        val list = ArrayList<PixelBreakParticle>(cols * rows + 20)
        val centerX = event.topLeftInRoot.x + event.widthPx * 0.5f

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val baseX = event.topLeftInRoot.x + c * cellW + rng.nextFloat() * cellW * 0.55f
                val baseY = event.topLeftInRoot.y + r * cellH + rng.nextFloat() * cellH * 0.55f
                val relX = ((baseX - centerX) / (event.widthPx * 0.5f)).coerceIn(-1f, 1f)
                val isBottomRow = r == rows - 1
                val color = when {
                    isBottomRow && rng.nextFloat() < 0.72f -> if (c % 2 == 0) event.accentColor else McGrassGreen
                    (r == 0 || c == 0 || c == cols - 1) && rng.nextFloat() < 0.55f -> if (rng.nextBoolean()) McObsidianInk else event.highlightColor
                    rng.nextFloat() < 0.14f -> event.secondaryColor
                    rng.nextFloat() < 0.12f -> McGoldYellow
                    else -> palette[rng.nextInt(4)]
                }
                val sizePx = (7f + rng.nextFloat() * 14f)
                list.add(
                    PixelBreakParticle(
                        startX = baseX,
                        startY = baseY,
                        sizePx = sizePx,
                        vx = relX * (38f + rng.nextFloat() * 75f) + (rng.nextFloat() - 0.5f) * 44f,
                        vy = -25f + rng.nextFloat() * 95f + r * 18f,
                        gravity = 210f + rng.nextFloat() * 195f,
                        swayAmp = 10f + rng.nextFloat() * 20f,
                        swayFreq = 2.6f + rng.nextFloat() * 3.0f,
                        swayPhase = rng.nextFloat() * 6.28f,
                        startDelaySec = (kotlin.math.abs(relX) * 0.08f) + rng.nextFloat() * 0.06f,
                        lifeSec = 0.78f + rng.nextFloat() * 0.44f,
                        color = color,
                        hasHighlight = rng.nextFloat() < 0.58f && color != McObsidianInk,
                        spinSpeed = (rng.nextFloat() - 0.5f) * 2.5f,
                        isSpark = false
                    )
                )
            }
        }

        // Extra bright floating emerald/cyan XP sparks drifting smoothly below
        repeat(18) {
            val sx = event.topLeftInRoot.x + rng.nextFloat() * event.widthPx
            val sy = event.topLeftInRoot.y + rng.nextFloat() * event.heightPx
            val c = when (it % 3) {
                0 -> event.accentColor
                1 -> event.secondaryColor
                else -> McGoldYellow
            }
            list.add(
                PixelBreakParticle(
                    startX = sx,
                    startY = sy,
                    sizePx = 5f + rng.nextFloat() * 7f,
                    vx = (rng.nextFloat() - 0.5f) * 90f,
                    vy = -55f + rng.nextFloat() * 50f,
                    gravity = 125f + rng.nextFloat() * 95f,
                    swayAmp = 16f + rng.nextFloat() * 22f,
                    swayFreq = 3.2f + rng.nextFloat() * 2.8f,
                    swayPhase = rng.nextFloat() * 6.28f,
                    startDelaySec = rng.nextFloat() * 0.09f,
                    lifeSec = 0.85f + rng.nextFloat() * 0.40f,
                    color = c,
                    hasHighlight = true,
                    spinSpeed = 0f,
                    isSpark = true
                )
            )
        }
        list
    }

    val totalDurationSec = 1.32f
    var elapsedSec by remember(event.id) { mutableFloatStateOf(0f) }

    LaunchedEffect(event.id) {
        var lastNanos = 0L
        while (elapsedSec < totalDurationSec) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
                    elapsedSec += dt
                }
                lastNanos = frameNanos
            }
        }
        onFinished()
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val tGlobal = elapsedSec
        for (i in particles.indices) {
            val pt = particles[i]
            val localT = tGlobal - pt.startDelaySec
            if (localT < 0f) {
                // Still attached right at break start
                drawRect(
                    color = pt.color,
                    topLeft = Offset(pt.startX, pt.startY),
                    size = Size(pt.sizePx, pt.sizePx)
                )
                continue
            }
            val progress = (localT / pt.lifeSec).coerceIn(0f, 1f)
            if (progress >= 1f) continue

            // Smooth drag-damped break drift + gentle gravity float-down + horizontal flutter
            val dragFactor = 1f - progress * 0.35f
            val px = pt.startX + pt.vx * localT * dragFactor + sin(localT * pt.swayFreq + pt.swayPhase) * pt.swayAmp * progress
            val py = pt.startY + pt.vy * localT + 0.5f * pt.gravity * localT * localT
            val scale = if (pt.isSpark) {
                (1f - progress * 0.55f).coerceAtLeast(0.2f)
            } else {
                (1f - progress * 0.38f).coerceAtLeast(0.32f)
            }
            val sz = pt.sizePx * scale
            val alpha = when {
                progress < 0.45f -> 1f
                else -> (1f - ((progress - 0.45f) / 0.55f)).let { it * it }
            }.coerceIn(0f, 1f)

            drawRect(
                color = pt.color.copy(alpha = alpha),
                topLeft = Offset(px, py),
                size = Size(sz, sz)
            )
            if (pt.hasHighlight && sz >= 4f) {
                drawRect(
                    color = McWoolWhite.copy(alpha = alpha * 0.55f),
                    topLeft = Offset(px, py),
                    size = Size(sz, (sz * 0.30f).coerceAtLeast(1.5f))
                )
            }
            if (!pt.isSpark && sz >= 7f) {
                // Crisp subtle dark bottom edge for 3D voxel chip feel
                drawRect(
                    color = McObsidianInk.copy(alpha = alpha * 0.45f),
                    topLeft = Offset(px, py + sz - 2f),
                    size = Size(sz, 2f)
                )
            }
        }
    }
}

/**
 * Full-viewport Minecraft Overworld night-deepslate tiled stone backdrop with subtle grass/moss
 * horizon seam, pixel noise bricks, and gently floating square emerald XP & torch particles
 * when music is playing.
 */
@Composable
fun MinecraftWorldBackground(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val blockSpecs = remember {
        val rng = Random(1337)
        List(160) {
            rng.nextFloat()
        }
    }
    val particles = remember {
        val rng = Random(2025)
        List(22) { idx ->
            Triple(
                rng.nextFloat(), // x fraction
                rng.nextFloat(), // base y fraction
                0.04f + rng.nextFloat() * 0.08f // speed
            ) to (idx % 4) // color bucket: 0=emerald, 1=xp lime, 2=diamond, 3=gold/torch
        }
    }

    var elapsedSec by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    elapsedSec += dt
                }
                lastNanos = frameNanos
            }
        }
    }

    val palette = LocalRetroPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.primarySurface)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val tileSize = 44.dp.toPx()
            val cols = (w / tileSize).toInt() + 2
            val rows = (h / tileSize).toInt() + 2

            // Base dynamic biome-tinted brick grid texture
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val hashIdx = ((r * 31 + c * 17) and 0x7FFFFFFF) % blockSpecs.size
                    val n = blockSpecs[hashIdx]
                    val x = c * tileSize
                    val y = r * tileSize
                    val shade = 0.04f + n * 0.07f
                    val brickColor = if (r == 0) {
                        palette.accent.copy(alpha = 0.14f + n * 0.10f)
                    } else if (n > 0.72f) {
                        palette.elevatedSurface.copy(alpha = (shade * 6.0f).coerceAtMost(0.56f))
                    } else {
                        palette.cardSurface.copy(alpha = (shade * 5.2f).coerceAtMost(0.45f))
                    }
                    drawRect(
                        color = brickColor,
                        topLeft = Offset(x, y),
                        size = Size(tileSize - 2f, tileSize - 2f)
                    )
                    // Subtle blocky mortar edge
                    drawRect(
                        color = McObsidianInk.copy(alpha = 0.30f),
                        topLeft = Offset(x, y + tileSize - 2f),
                        size = Size(tileSize, 2f)
                    )
                    drawRect(
                        color = McObsidianInk.copy(alpha = 0.22f),
                        topLeft = Offset(x + tileSize - 2f, y),
                        size = Size(2f, tileSize)
                    )
                    // Vibrant cover-colored ore glints tucked inside blocks
                    if (n > 0.88f) {
                        val oreColor = when {
                            n > 0.96f -> palette.secondaryAccent.copy(alpha = 0.32f)
                            n > 0.92f -> palette.accent.copy(alpha = 0.30f)
                            else -> palette.tertiaryAccent.copy(alpha = 0.26f)
                        }
                        drawRect(
                            color = oreColor,
                            topLeft = Offset(x + tileSize * 0.28f, y + tileSize * 0.35f),
                            size = Size(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }
            }

            // Colorful atmospheric multi-stop aurora wash driven by the active album cover
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to palette.accent.copy(alpha = if (palette.isExtracted) 0.34f else 0.20f),
                    0.34f to palette.secondaryAccent.copy(alpha = if (palette.isExtracted) 0.16f else 0.06f),
                    0.68f to palette.tertiaryAccent.copy(alpha = if (palette.isExtracted) 0.10f else 0.03f),
                    1.0f to McObsidianInk.copy(alpha = 0.72f)
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = if (palette.isExtracted) 0.28f else 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.18f, h * 0.14f),
                    radius = maxOf(w, h) * 0.58f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.secondaryAccent.copy(alpha = if (palette.isExtracted) 0.24f else 0.10f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.88f, h * 0.62f),
                    radius = maxOf(w, h) * 0.55f
                )
            )

            // Floating square XP orbs / music specks tinted to the cover palette
            particles.forEachIndexed { idx, (triple, bucket) ->
                val (bx, by, speed) = triple
                val yFrac = ((by - elapsedSec * speed) % 1f + 1f) % 1f
                val sway = sin(elapsedSec * 1.4f + idx * 1.3f) * 8.dp.toPx()
                val px = bx * w + sway
                val py = yFrac * h
                val twinkle = if (isPlaying) {
                    0.30f + 0.48f * abs(sin(elapsedSec * 2.2f + idx * 0.9f))
                } else {
                    0.20f
                }
                val pColor = when (bucket) {
                    0 -> palette.accent
                    1 -> palette.accentHighlight
                    2 -> palette.secondaryAccent
                    else -> palette.tertiaryAccent
                }
                val sz = if (idx % 3 == 0) 6.dp.toPx() else 4.dp.toPx()
                drawRect(
                    color = pColor.copy(alpha = twinkle),
                    topLeft = Offset(px, py),
                    size = Size(sz, sz)
                )
            }
        }

        content()
    }
}

/**
 * Tactile rectangular Minecraft GUI button with authentic 3D pixel bevels that depress on press.
 */
@Composable
fun MinecraftBevelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    fillColor: Color = Color.Unspecified,
    highlightColor: Color = Color.Unspecified,
    shadowColor: Color = Color.Unspecified,
    pixelSize: Dp = 2.dp,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRetroPalette.current
    val resolvedFill = when {
        fillColor != Color.Unspecified -> fillColor
        isAccent -> palette.accent
        else -> palette.elevatedSurface
    }
    val resolvedHighlight = when {
        highlightColor != Color.Unspecified -> highlightColor
        isAccent -> palette.accentHighlight
        else -> palette.bevelHighlight
    }
    val resolvedShadow = when {
        shadowColor != Color.Unspecified -> shadowColor
        isAccent -> palette.accentShadow
        else -> palette.bevelShadow
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val effectiveFill = if (pressed) resolvedFill.copy(alpha = 0.85f) else resolvedFill
    val effectiveTop = if (pressed) resolvedShadow else resolvedHighlight
    val effectiveBottom = if (pressed) resolvedHighlight else resolvedShadow
    val pressOffset by animateFloatAsState(
        targetValue = if (pressed) 1.5f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "mcBtnOffset"
    )

    Box(
        modifier = modifier
            .pixelBevelBorder(
                fillColor = effectiveFill,
                outerColor = McObsidianInk,
                highlightColor = effectiveTop,
                shadowColor = effectiveBottom,
                pixelSize = pixelSize,
                steppedCorners = true
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.offset(y = pressOffset.dp),
            contentAlignment = Alignment.Center,
            content = content
        )
    }
}

/**
 * Segmented rectangular Minecraft XP progress bar (non-interactive slim bar for MiniPlayerBar).
 */
@Composable
fun MinecraftXpBarIndicator(
    fraction: Float,
    modifier: Modifier = Modifier,
    segments: Int = 24,
    activeColor: Color = Color.Unspecified,
    secondaryColor: Color = Color.Unspecified,
    trackColor: Color = McObsidianInk
) {
    val palette = LocalRetroPalette.current
    val resolvedActive = if (activeColor != Color.Unspecified) activeColor else palette.accentHighlight
    val resolvedSecondary = if (secondaryColor != Color.Unspecified) secondaryColor else palette.accent
    val resolvedTertiary = palette.secondaryAccent
    val clamped = fraction.coerceIn(0f, 1f)
    Canvas(modifier = modifier.fillMaxWidth().height(7.dp)) {
        val w = size.width
        val h = size.height
        // Soft dark recessed interior without solid continuous outline
        drawRect(
            color = palette.slotSurface.copy(alpha = 0.92f),
            topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
            size = Size((w - 2.dp.toPx()).coerceAtLeast(0f), (h - 2.dp.toPx()).coerceAtLeast(0f))
        )
        drawBrokenPixelFrame(
            color = trackColor,
            pixelSizePx = 1.5.dp.toPx(),
            seed = 67,
            gapChancePercent = 28,
            drawCrumbs = false
        )
        val gap = 2.dp.toPx()
        val innerPad = 1.dp.toPx()
        val availW = (w - innerPad * 2f).coerceAtLeast(1f)
        val segW = ((availW - gap * (segments - 1)) / segments).coerceAtLeast(2f)
        val activeSegs = (clamped * segments).toInt()
        val partialFrac = (clamped * segments) - activeSegs

        for (i in 0 until segments) {
            val sx = innerPad + i * (segW + gap)
            val sh = h - innerPad * 2f
            val isFull = i < activeSegs
            val isPartial = i == activeSegs && partialFrac > 0.1f

            drawRect(
                color = palette.primarySurface,
                topLeft = Offset(sx, innerPad),
                size = Size(segW, sh)
            )
            if (isFull || isPartial) {
                val fillW = if (isFull) segW else segW * partialFrac
                val base = when {
                    i % 5 == 4 -> resolvedTertiary
                    i % 2 == 0 -> resolvedActive
                    else -> resolvedSecondary
                }
                drawRect(
                    color = base,
                    topLeft = Offset(sx, innerPad),
                    size = Size(fillW, sh)
                )
                drawRect(
                    color = palette.onSurface.copy(alpha = 0.55f),
                    topLeft = Offset(sx, innerPad),
                    size = Size(fillW, (sh * 0.34f).coerceAtLeast(1f))
                )
            }
        }
    }
}

/**
 * Interactive segmented rectangular Minecraft XP / Redstone seekbar for Now Playing.
 */
@Composable
fun MinecraftXpSeekbar(
    fraction: Float,
    displayedTimeMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    onSeekFractionFinished: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onDragFractionChanged: ((Float?) -> Unit)? = null
) {
    val palette = LocalRetroPalette.current
    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(fraction.coerceIn(0f, 1f)) }
    val activeFraction = if (isDragging) dragFraction else fraction.coerceIn(0f, 1f)

    var pulsePhase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    pulsePhase += ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                }
                lastNanos = frameNanos
            }
        }
    }

    val safeDuration = durationMs.coerceAtLeast(1L)
    val clampedElapsed = displayedTimeMs.coerceIn(0L, safeDuration)
    val remaining = (safeDuration - clampedElapsed).coerceAtLeast(0L)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        dragFraction = frac
                        onSeekFractionFinished(frac)
                    }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            dragFraction = frac
                            onDragFractionChanged?.invoke(frac)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            dragFraction = frac
                            onDragFractionChanged?.invoke(frac)
                        },
                        onDragEnd = {
                            onSeekFractionFinished(dragFraction)
                            isDragging = false
                            onDragFractionChanged?.invoke(null)
                        },
                        onDragCancel = {
                            isDragging = false
                            onDragFractionChanged?.invoke(null)
                        }
                    )
                }
                .testTag("np_scrub_slider"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp)
            ) {
                val w = size.width
                val h = size.height
                val trackH = if (isDragging) 18.dp.toPx() else 14.dp.toPx()
                val trackTop = (h - trackH) / 2f
                val p = 2.dp.toPx()

                // Broken-pixel recessed XP bar frame (no solid outline)
                drawRect(
                    color = palette.slotSurface,
                    topLeft = Offset(p, trackTop + p),
                    size = Size((w - p * 2f).coerceAtLeast(0f), (trackH - p * 2f).coerceAtLeast(0f))
                )
                val segStep = p * 2.4f
                var rx = p * 0.5f
                var ri = 0
                while (rx < w - p * 0.5f) {
                    val hTop = pixelHash(ri, 5, 91) % 100
                    val hBot = pixelHash(ri, 6, 91) % 100
                    val rw = (if (hTop % 2 == 0) p * 1.9f else p * 1.15f).coerceAtMost(w - rx)
                    if (hTop > 24) {
                        drawRect(color = McObsidianInk, topLeft = Offset(rx, trackTop), size = Size(rw, p))
                    }
                    if (hBot > 28) {
                        drawRect(color = palette.bevelHighlight.copy(alpha = 0.72f), topLeft = Offset(rx, trackTop + trackH - p), size = Size(rw, p))
                    }
                    rx += segStep
                    ri++
                }

                // Segmented XP blocks colored dynamically by active song cover
                val segments = 28
                val gap = 2.dp.toPx()
                val innerLeft = p + 1.dp.toPx()
                val innerW = (w - innerLeft * 2f).coerceAtLeast(1f)
                val segW = ((innerW - gap * (segments - 1)) / segments).coerceAtLeast(2f)
                val innerH = (trackH - p * 2f - 2.dp.toPx()).coerceAtLeast(4f)
                val segTop = trackTop + p + 1.dp.toPx()
                val activePos = activeFraction * segments

                for (i in 0 until segments) {
                    val sx = innerLeft + i * (segW + gap)
                    val filled = i < activePos
                    if (filled) {
                        val pulse = if (isPlaying) 0.86f + 0.14f * sin(pulsePhase * 4f + i * 0.45f) else 1f
                        val segColor = when {
                            i.toFloat() / segments > 0.76f -> palette.secondaryAccent
                            i.toFloat() / segments > 0.46f && i % 3 == 0 -> palette.tertiaryAccent
                            i % 2 == 0 -> palette.accentHighlight.copy(alpha = pulse)
                            else -> palette.accent
                        }
                        drawRect(color = segColor, topLeft = Offset(sx, segTop), size = Size(segW, innerH))
                        drawRect(
                            color = palette.onSurface.copy(alpha = 0.52f),
                            topLeft = Offset(sx, segTop),
                            size = Size(segW, (innerH * 0.30f).coerceAtLeast(1.5f))
                        )
                        drawRect(
                            color = palette.accentShadow.copy(alpha = 0.65f),
                            topLeft = Offset(sx, segTop + innerH - 2f),
                            size = Size(segW, 2f)
                        )
                    } else {
                        drawRect(
                            color = palette.primarySurface,
                            topLeft = Offset(sx, segTop),
                            size = Size(segW, innerH)
                        )
                    }
                }

                // Blocky square pixel thumb cursor
                val thumbSize = if (isDragging) 22.dp.toPx() else 16.dp.toPx()
                val thumbX = (w * activeFraction - thumbSize / 2f).coerceIn(0f, (w - thumbSize).coerceAtLeast(0f))
                val thumbY = (h - thumbSize) / 2f
                drawRect(color = McObsidianInk, topLeft = Offset(thumbX, thumbY), size = Size(thumbSize, thumbSize))
                drawRect(
                    color = if (isDragging) palette.tertiaryAccent else palette.accentHighlight,
                    topLeft = Offset(thumbX + p, thumbY + p),
                    size = Size(thumbSize - p * 2f, thumbSize - p * 2f)
                )
                drawRect(
                    color = palette.onSurface.copy(alpha = 0.75f),
                    topLeft = Offset(thumbX + p, thumbY + p),
                    size = Size(thumbSize - p * 2f, p)
                )
                drawRect(
                    color = McObsidianInk.copy(alpha = 0.45f),
                    topLeft = Offset(thumbX + p, thumbY + thumbSize - p * 2f),
                    size = Size(thumbSize - p * 2f, p)
                )
            }
        }

        // XP Level / Timestamp Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatTimeMs(clampedElapsed),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = palette.accentHighlight
            )
            Text(
                text = "-${formatTimeMs(remaining)}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = MonoFontFamily,
                    fontSize = 10.sp
                ),
                color = palette.mutedInk
            )
        }
    }
}

/**
 * Small square pixel accent tag used inside section headers.
 */
@Composable
fun PixelHeaderMarker(
    color: Color = Color.Unspecified,
    highlight: Color = Color.Unspecified,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val c = if (color != Color.Unspecified) color else palette.accent
    val h = if (highlight != Color.Unspecified) highlight else palette.accentHighlight
    Canvas(modifier = modifier.padding(end = 6.dp).height(12.dp)) {
        val sz = 10.dp.toPx()
        val p = 2.dp.toPx()
        val y = (size.height - sz) / 2f
        drawRect(color = McObsidianInk, topLeft = Offset(0f, y), size = Size(sz, sz))
        drawRect(color = c, topLeft = Offset(p, y + p), size = Size(sz - p * 2f, sz - p * 2f))
        drawRect(color = h, topLeft = Offset(p, y + p), size = Size(sz - p * 2f, p))
    }
}
