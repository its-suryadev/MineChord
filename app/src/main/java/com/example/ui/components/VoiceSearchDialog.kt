package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McRedstoneRed
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.MonoFontFamily

@Composable
fun VoiceSearchOverlay(
    rmsLevel: Float,
    partialText: String,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    val smoothLevel by animateFloatAsState(
        targetValue = rmsLevel.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "voiceRmsLevel"
    )
    val multipliers = remember { floatArrayOf(0.45f, 0.75f, 1.0f, 0.8f, 0.5f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(McObsidianInk.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onCancel
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .pixelBevelBorder(
                    fillColor = McStonePanel,
                    outerColor = McObsidianInk,
                    highlightColor = palette.accentHighlight,
                    shadowColor = palette.bevelShadow,
                    pixelSize = 3.dp,
                    steppedCorners = true,
                    accentCornerColor = palette.accent,
                    pixelNotches = true
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 24.dp, vertical = 28.dp)
                .testTag("voice_search_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .graphicsLayer {
                            val s = 1f + smoothLevel * 0.14f
                            scaleX = s
                            scaleY = s
                        }
                        .pixelBevelBorder(
                            fillColor = McRedstoneRed.copy(alpha = 0.25f),
                            outerColor = McObsidianInk,
                            highlightColor = McRedstoneRed,
                            shadowColor = McObsidianInk,
                            pixelSize = 3.dp,
                            steppedCorners = true
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.search_voice_listening),
                        tint = McRedstoneRed,
                        modifier = Modifier.size(34.dp)
                    )
                }

                // Pixel equalizer reacting to microphone level on the GPU
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(34.dp)
                ) {
                    multipliers.forEachIndexed { idx, factor ->
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(30.dp)
                                .graphicsLayer {
                                    scaleY = (0.18f + smoothLevel * 0.82f * factor).coerceIn(0.18f, 1f)
                                }
                                .background(
                                    if (idx % 2 == 0) palette.accentHighlight else palette.secondaryAccent
                                )
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.search_voice_listening).uppercase(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = palette.accentHighlight,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = partialText.ifBlank { stringResource(R.string.search_voice_prompt) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (partialText.isNotBlank()) McWoolWhite else palette.mutedInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                MinecraftBevelButton(
                    onClick = onCancel,
                    fillColor = McStoneElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("voice_search_cancel_btn")
                ) {
                    Text(
                        text = stringResource(R.string.search_voice_cancel).uppercase(),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = McWoolWhite
                    )
                }
            }
        }
    }
}
