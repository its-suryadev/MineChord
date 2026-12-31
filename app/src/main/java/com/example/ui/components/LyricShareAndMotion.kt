package com.example.ui.components

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.Track
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelHighlightBright
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McGoldYellow
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime

/**
 * Word-by-word karaoke highlight sweeping left-to-right from muted concrete to bright XP/white.
 */
fun buildWordByWordKaraokeText(
    text: String,
    smoothProgress: Float,
    glowColor: Color = McXpLime,
    unfilledAlpha: Float = 0.42f,
    filledColor: Color = McWoolWhite,
    leadColor: Color = McXpLime
): AnnotatedString {
    if (text.isBlank()) return AnnotatedString("")
    val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
    if (words.isEmpty()) return AnnotatedString(text)
    val clamped = smoothProgress.coerceIn(0f, 1f)
    return buildAnnotatedString {
        val total = words.size.toFloat()
        val softWindow = 0.65f / total
        words.forEachIndexed { idx, word ->
            val startFrac = idx / total
            val endFrac = (idx + 1) / total
            val centerFrac = (startFrac + endFrac) * 0.5f
            val distToHead = kotlin.math.abs(clamped - centerFrac)
            val isLeadingEdge = distToHead <= softWindow && clamped >= startFrac - 0.04f
            val wordFill = ((clamped - startFrac) / (endFrac - startFrac)).coerceIn(0f, 1f)
            val color = when {
                isLeadingEdge -> lerp(leadColor, filledColor, 0.35f)
                wordFill >= 1f -> filledColor
                else -> lerp(McWoolWhite.copy(alpha = unfilledAlpha), filledColor, wordFill)
            }
            pushStyle(
                SpanStyle(
                    color = color,
                    shadow = if (isLeadingEdge) {
                        Shadow(color = glowColor.copy(alpha = 0.55f), blurRadius = 8f)
                    } else null
                )
            )
            append(word)
            pop()
            if (idx < words.lastIndex) {
                append(" ")
            }
        }
    }
}

/**
 * Crisp pixel-sharp synced lyric row without blur so Pixelify Sans stays ultra-readable.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WordByWordLyricLineRow(
    text: String,
    isActive: Boolean,
    lineProgress: Float,
    distance: Int,
    glowColor: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val smoothProgress by animateFloatAsState(
        targetValue = if (isActive) lineProgress.coerceIn(0f, 1f) else 0f,
        animationSpec = tween(durationMillis = 140, easing = FastOutSlowInEasing),
        label = "wordProgress"
    )
    val targetAlpha = when {
        isActive -> 1.0f
        distance == 1 -> 0.56f
        else -> 0.34f
    }
    val lineAlpha by animateFloatAsState(
        targetValue = targetAlpha,
        animationSpec = spring(dampingRatio = 0.80f, stiffness = 220f),
        label = "lyricAlpha"
    )
    val targetScale = when {
        isActive -> 1.04f
        distance == 1 -> 0.97f
        else -> 0.94f
    }
    val lineScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 220f),
        label = "lyricScale"
    )

    val displayText = remember(text) { capitalizeFirstLetter(text) }

    val annotatedText = remember(displayText, isActive, smoothProgress) {
        if (!isActive || displayText.isBlank()) {
            AnnotatedString(displayText)
        } else {
            buildWordByWordKaraokeText(
                text = displayText,
                smoothProgress = smoothProgress,
                glowColor = McXpLime,
                unfilledAlpha = 0.42f,
                filledColor = McWoolWhite,
                leadColor = McXpLime
            )
        }
    }

    Text(
        text = annotatedText,
        textAlign = TextAlign.Start,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = com.example.ui.theme.BodyFontFamily,
            fontSize = if (isActive) 26.sp else if (distance == 1) 21.sp else 19.sp,
            lineHeight = if (isActive) 33.sp else if (distance == 1) 27.sp else 25.sp,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            shadow = if (isActive) Shadow(color = McObsidianInk, offset = androidx.compose.ui.geometry.Offset(2f, 2f), blurRadius = 0f) else null
        ),
        color = if (isActive) McWoolWhite else McWoolWhite.copy(alpha = 0.85f),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = lineAlpha
                scaleX = lineScale
                scaleY = lineScale
                transformOrigin = TransformOrigin(0f, 0.5f)
            }
            .then(
                if (isActive) {
                    Modifier
                        .pixelBevelBorder(
                            fillColor = Color(0xFF1A2A1A).copy(alpha = 0.72f),
                            outerColor = McObsidianInk,
                            highlightColor = McGrassGreen,
                            shadowColor = McObsidianInk,
                            pixelSize = 1.5.dp,
                            steppedCorners = false
                        )
                } else Modifier
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 8.dp, horizontal = 10.dp)
    )
}

/**
 * Floating rectangular Minecraft beveled SYNC button.
 */
@Composable
fun FloatingSyncPill(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        MinecraftBevelButton(
            onClick = onClick,
            isAccent = true,
            modifier = Modifier
                .height(48.dp)
                .testTag("lyrics_sync_floating_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = "Re-sync lyrics",
                    tint = McObsidianInk,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "SYNC",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = McObsidianInk
                )
            }
        }
    }
}

/**
 * In-window animated Share Lyric Card modal styled as a Minecraft Sign / Enchanted Plaque.
 */
@Composable
fun ShareLyricCardOverlay(
    track: Track,
    lyricText: String?,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var copied by remember(lyricText) { mutableStateOf(false) }

    if (lyricText != null) {
        BackHandler(onBack = onDismiss)
    }

    AnimatedVisibility(
        visible = lyricText != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(160)),
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(McObsidianInk.copy(alpha = 0.88f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (lyricText != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SHARE LYRIC",
                            style = MaterialTheme.typography.titleLarge,
                            color = McXpLime
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("share_lyric_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close preview",
                                tint = McWoolWhite
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelBevelBorder(
                                fillColor = McStonePanel,
                                outerColor = McObsidianInk,
                                highlightColor = McGrassHighlight,
                                shadowColor = McGrassShadow,
                                pixelSize = 3.dp,
                                steppedCorners = true,
                                accentCornerColor = McGoldYellow,
                                pixelNotches = true
                            )
                            .padding(20.dp)
                            .testTag("share_lyric_card_preview")
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AlbumArtwork(
                                    url = track.artworkUrl,
                                    contentDescription = track.title,
                                    cornerRadius = 0.dp,
                                    modifier = Modifier.size(56.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = McWoolWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = track.displayArtist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = McDiamondCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = "“${capitalizeFirstLetter(lyricText)}”",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFamily = com.example.ui.theme.BodyFontFamily,
                                    fontSize = 22.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    shadow = Shadow(
                                        color = McObsidianInk,
                                        offset = androidx.compose.ui.geometry.Offset(2f, 2f),
                                        blurRadius = 0f
                                    )
                                ),
                                color = McXpLime
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_minechord_badge),
                                    contentDescription = "MineChord block logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(26.dp)
                                        .pixelInsetSlot(pixelSize = 1.dp)
                                )
                                Text(
                                    text = "MINECHORD · JUKEBOX",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = McGoldYellow
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MinecraftBevelButton(
                            onClick = {
                                clipboard.setText(
                                    AnnotatedString("“$lyricText” — ${track.title} by ${track.displayArtist}")
                                )
                                copied = true
                            },
                            isAccent = false,
                            fillColor = McStoneElevated,
                            highlightColor = McBevelHighlightBright,
                            shadowColor = McBevelShadow,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_lyric_copy_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, "Copy lyric", tint = McWoolWhite, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (copied) "COPIED" else "COPY",
                                    color = McWoolWhite,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        MinecraftBevelButton(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "“$lyricText”\n— ${track.title} · ${track.displayArtist}\nvia MineChord"
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share lyric"))
                            },
                            isAccent = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("share_lyric_send_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.Share, "Share lyric", tint = McObsidianInk, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "SHARE",
                                    color = McObsidianInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
