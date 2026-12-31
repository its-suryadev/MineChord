package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GlassBlurLevel
import com.example.ui.components.BlurGlassSurface
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.RetroBadge
import com.example.ui.components.formatFileSize
import com.example.ui.components.brokenPixelOutline
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McEmerald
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

@Composable
fun SettingsScreen(
    apiBaseUrl: String,
    apiTestMessage: String?,
    isTestingApi: Boolean,
    offlineCount: Int,
    offlineTotalBytes: Long,
    downloadQuality: String,
    onSelectDownloadQuality: (String) -> Unit,
    glassBlurLevel: GlassBlurLevel,
    onSelectGlassBlurLevel: (GlassBlurLevel) -> Unit,
    voiceChangerEnabled: Boolean,
    onToggleVoiceChanger: (Boolean) -> Unit,
    onSaveApiUrl: (String) -> Unit,
    onResetApiUrl: () -> Unit,
    onTestApiConnection: (String) -> Unit,
    onClearOffline: () -> Unit,
    onClearRecents: () -> Unit,
    onBack: (() -> Unit)? = null,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    var urlDraft by remember { mutableStateOf(apiBaseUrl) }

    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    LaunchedEffect(apiBaseUrl) {
        urlDraft = apiBaseUrl
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen_list"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (onBack != null) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to library",
                            tint = palette.onSurface
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.nav_settings),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.onSurface
                    )
                    Text(
                        text = "API endpoint, offline storage & retro theme",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
            }
        }

        // Dynamic Two-Color Palette Inspector
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pixelBevelBorder(
                        fillColor = McStonePanel,
                        outerColor = McObsidianInk,
                        highlightColor = McGrassGreen,
                        shadowColor = McBevelShadow,
                        pixelSize = 2.5.dp,
                        steppedCorners = true,
                        accentCornerColor = McXpLime
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Palette, null, tint = McXpLime, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Minecraft Block Palette",
                                style = MaterialTheme.typography.titleMedium,
                                color = McWoolWhite
                            )
                            Text(
                                text = if (palette.isExtracted) {
                                    "Blended subtly with active disc art"
                                } else {
                                    "Using deepslate, stone & emerald theme"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.mutedInk
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(palette.accent, RectangleShape)
                                .brokenPixelOutline(McObsidianInk, pixelSize = 2.dp, seed = 11)
                        )
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .background(palette.secondaryAccent, RectangleShape)
                                .brokenPixelOutline(McObsidianInk, pixelSize = 2.dp, seed = 23)
                        )
                    }
                }
            }
        }

        // Single Realistic Pixel Minecraft Voice Changer (applies to all songs)
        item {
            MinecraftVoiceChangerCard(
                enabled = voiceChangerEnabled,
                onToggleEnabled = onToggleVoiceChanger
            )
        }

        // Dock & Player Glass Blur Intensity Toggle with live vibrancy swatch preview
        item {
            val previewBackdropLayer = rememberGraphicsLayer()
            var previewOriginInRoot by remember { mutableStateOf(Offset.Zero) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pixelBevelBorder(
                        fillColor = McStonePanel,
                        outerColor = McObsidianInk,
                        highlightColor = McDiamondCyan,
                        shadowColor = McBevelShadow,
                        pixelSize = 2.5.dp,
                        steppedCorners = true,
                        accentCornerColor = McDiamondCyan
                    )
                    .testTag("settings_glass_blur_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BlurOn,
                                contentDescription = "Glass blur intensity",
                                tint = McDiamondCyan,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Dock & Player Blur Glass",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = McWoolWhite
                                )
                                Text(
                                    text = glassBlurLevel.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        RetroBadge(
                            label = "${glassBlurLevel.blurDp.toInt()}dp",
                            useSecondary = true
                        )
                    }

                    // Live miniature vibrancy-blur preview strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onGloballyPositioned { previewOriginInRoot = it.positionInRoot() }
                                .drawWithContent {
                                    previewBackdropLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(previewBackdropLayer)
                                }
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            McGrassGreen,
                                            McEmerald,
                                            McDiamondCyan,
                                            McRedstoneRed
                                        )
                                    )
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .background(McWoolWhite.copy(alpha = 0.85f), RectangleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(width = 76.dp, height = 22.dp)
                                        .background(McObsidianInk.copy(alpha = 0.78f), RectangleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(McXpLime.copy(alpha = 0.90f), RectangleShape)
                                )
                            }
                        }

                        BlurGlassSurface(
                            cornerRadius = 0.dp,
                            blurRadius = glassBlurLevel.blurDp.dp,
                            tintColor = McStonePanel,
                            tintAlpha = glassBlurLevel.playerTintAlpha,
                            saturationBoost = glassBlurLevel.saturationBoost,
                            grainAlpha = glassBlurLevel.grainAlpha,
                            borderTopAlpha = glassBlurLevel.borderTopAlpha,
                            borderBottomAlpha = glassBlurLevel.borderBottomAlpha,
                            borderWidth = 2.dp,
                            shadowElevation = 0.dp,
                            backdropLayer = previewBackdropLayer,
                            backdropOriginInRoot = previewOriginInRoot,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(0.86f)
                                .height(46.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MusicNote,
                                    contentDescription = null,
                                    tint = McXpLime,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Pixel Panel · ${glassBlurLevel.label}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = McWoolWhite,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassBlurLevel.entries.forEach { level ->
                            val selected = glassBlurLevel == level
                            val scale by animateFloatAsState(
                                targetValue = if (selected) 1.02f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = 380f
                                ),
                                label = "blur_chip_scale_${level.name}"
                            )
                            Surface(
                                onClick = { onSelectGlassBlurLevel(level) },
                                shape = RectangleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .pixelBevelBorder(
                                        fillColor = if (selected) McGrassGreen else McStoneSlot,
                                        outerColor = McObsidianInk,
                                        highlightColor = if (selected) McGrassHighlight else McBevelHighlight,
                                        shadowColor = if (selected) McGrassShadow else McBevelShadow,
                                        pixelSize = 2.dp,
                                        steppedCorners = true
                                    )
                                    .testTag("glass_blur_${level.name.lowercase()}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = level.label,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (selected) McWoolWhite else McWoolWhite.copy(alpha = 0.85f),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${level.blurDp.toInt()}dp",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = if (selected) McXpLime else palette.mutedInk,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Configurable Music API Base URL
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pixelBevelBorder(
                        fillColor = McStonePanel,
                        outerColor = McObsidianInk,
                        highlightColor = McBevelHighlight,
                        shadowColor = McBevelShadow,
                        pixelSize = 2.5.dp,
                        steppedCorners = true
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SettingsEthernet, null, tint = palette.accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.settings_api_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.onSurface
                            )
                        }
                        RetroBadge(label = "NO KEY")
                    }

                    Text(
                        text = "Swap in your own deployed jiosaavn-api instance anytime. Default is https://saavnx.vercel.app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )

                    OutlinedTextField(
                        value = urlDraft,
                        onValueChange = { urlDraft = it },
                        placeholder = { Text(stringResource(R.string.settings_api_hint), color = palette.mutedInk) },
                        singleLine = true,
                        shape = RectangleShape,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = McStoneSlot,
                            unfocusedContainerColor = McStoneSlot,
                            focusedBorderColor = McGrassGreen,
                            unfocusedBorderColor = McBevelHighlight,
                            focusedTextColor = McWoolWhite,
                            unfocusedTextColor = McWoolWhite,
                            cursorColor = McXpLime
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_api_url_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MinecraftBevelButton(
                            onClick = { onSaveApiUrl(urlDraft) },
                            isAccent = true,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_save_url_btn")
                        ) {
                            Text(
                                stringResource(R.string.settings_save).uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = McWoolWhite
                            )
                        }

                        MinecraftBevelButton(
                            onClick = { onTestApiConnection(urlDraft) },
                            enabled = !isTestingApi,
                            fillColor = McStoneElevated,
                            highlightColor = McDiamondCyan,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("settings_test_url_btn")
                        ) {
                            if (isTestingApi) {
                                CircularProgressIndicator(
                                    color = McDiamondCyan,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Text(
                                    "TEST API",
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                    color = McDiamondCyan
                                )
                            }
                        }
                    }

                    MinecraftBevelButton(
                        onClick = onResetApiUrl,
                        fillColor = McStoneSlot,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_reset_url_btn")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.RestartAlt, null, tint = palette.mutedInk, modifier = Modifier.size(16.dp))
                            Text(
                                stringResource(R.string.settings_reset).uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = McWoolWhite
                            )
                        }
                    }

                    if (!apiTestMessage.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.CheckCircle, null, tint = McXpLime, modifier = Modifier.size(16.dp))
                            Text(
                                text = apiTestMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = McXpLime
                            )
                        }
                    }
                }
            }
        }

        // Local Audio & Storage Management
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pixelBevelBorder(
                        fillColor = McStonePanel,
                        outerColor = McObsidianInk,
                        highlightColor = McBevelHighlight,
                        shadowColor = McBevelShadow,
                        pixelSize = 2.5.dp,
                        steppedCorners = true
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Offline Storage",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.onSurface
                        )
                        RetroBadge(label = formatFileSize(offlineTotalBytes), useSecondary = true)
                    }
                    Text(
                        text = "$offlineCount downloaded songs stored offline on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Offline Download Size",
                            style = MaterialTheme.typography.labelLarge,
                            color = McWoolWhite
                        )
                        val qualityOptions = listOf(
                            Triple("48kbps", "48k", "~1 MB"),
                            Triple("96kbps", "96k", "~2 MB"),
                            Triple("160kbps", "160k", "~4 MB"),
                            Triple("320kbps", "320k", "~9 MB")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            qualityOptions.forEach { (value, shortLabel, sizeHint) ->
                                val selected = downloadQuality == value
                                Surface(
                                    onClick = { onSelectDownloadQuality(value) },
                                    shape = RectangleShape,
                                    color = Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .pixelBevelBorder(
                                            fillColor = if (selected) McGrassGreen else McStoneSlot,
                                            outerColor = McObsidianInk,
                                            highlightColor = if (selected) McGrassHighlight else McBevelHighlight,
                                            shadowColor = if (selected) McGrassShadow else McBevelShadow,
                                            pixelSize = 2.dp,
                                            steppedCorners = true
                                        )
                                        .testTag("download_quality_$value")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = shortLabel,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                            color = if (selected) McWoolWhite else McWoolWhite.copy(alpha = 0.85f),
                                            maxLines = 1
                                        )
                                        Text(
                                            text = sizeHint,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = if (selected) McXpLime else palette.mutedInk,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        MinecraftBevelButton(
                            onClick = onClearRecents,
                            fillColor = McStoneSlot,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.History, null, tint = palette.mutedInk, modifier = Modifier.size(16.dp))
                                Text(
                                    "CLEAR RECENTS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = McWoolWhite
                                )
                            }
                        }
                        MinecraftBevelButton(
                            onClick = onClearOffline,
                            fillColor = McStoneSlot,
                            highlightColor = McRedstoneRed,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteSweep, null, tint = McRedstoneRed, modifier = Modifier.size(16.dp))
                                Text(
                                    "CLEAR OFFLINE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = McRedstoneRed
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MinecraftVoiceChangerCard(
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit
) {
    val palette = LocalRetroPalette.current
    val borderAccent = if (enabled) palette.accentHighlight else palette.bevelHighlight
    val cornerAccent = if (enabled) palette.secondaryAccent else palette.outline

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = borderAccent,
                shadowColor = palette.bevelShadow,
                pixelSize = 2.5.dp,
                steppedCorners = true,
                accentCornerColor = cornerAccent
            )
            .testTag("settings_voice_changer_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .pixelInsetSlot(
                            fillColor = if (enabled) palette.accentShadow else palette.slotSurface,
                            pixelSize = 2.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (enabled) Icons.Rounded.GraphicEq else Icons.Rounded.RecordVoiceOver,
                        contentDescription = "Minecraft pixel voice",
                        tint = if (enabled) palette.accentHighlight else palette.mutedInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Minecraft Voice",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.onSurface
                        )
                        RetroBadge(
                            label = if (enabled) "ON" else "OFF",
                            useSecondary = enabled
                        )
                    }
                    Text(
                        text = if (enabled) {
                            "Realistic pixel voice active for all songs"
                        } else {
                            "Play every song in realistic pixel Minecraft voice"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedInk
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = palette.onAccent,
                    checkedTrackColor = palette.accent,
                    checkedBorderColor = palette.accentHighlight,
                    uncheckedThumbColor = palette.mutedInk,
                    uncheckedTrackColor = palette.slotSurface,
                    uncheckedBorderColor = palette.outline
                ),
                modifier = Modifier.testTag("settings_voice_changer_toggle")
            )
        }
    }
}
