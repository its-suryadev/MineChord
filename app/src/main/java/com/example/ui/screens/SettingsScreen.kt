package com.example.ui.screens

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SettingsEthernet
import androidx.compose.material.icons.rounded.Widgets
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import androidx.compose.ui.platform.LocalContext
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
    dynamicIslandEnabled: Boolean = true,
    onToggleDynamicIsland: (Boolean) -> Unit = {},
    onSaveApiUrl: (String) -> Unit,
    onResetApiUrl: () -> Unit,
    onTestApiConnection: (String) -> Unit,
    onClearOffline: () -> Unit,
    onClearRecents: () -> Unit,
    onBack: (() -> Unit)? = null,
    bottomPadding: PaddingValues,
    preferredLanguages: Set<String> = setOf("hindi"),
    preferredCountry: String = "in",
    onOpenPreferences: () -> Unit = {},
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

        // Background Dynamic Island Pixel overlay toggle + permission status
        item {
            DynamicIslandPixelCard(
                enabled = dynamicIslandEnabled,
                onToggleEnabled = onToggleDynamicIsland
            )
        }

        // Song Type (Hindi / English / Anything) & Country picker shortcut
        item {
            SongTypeCountryCard(
                preferredLanguages = preferredLanguages,
                preferredCountry = preferredCountry,
                onOpenPreferences = onOpenPreferences
            )
        }

        // Home Screen Widgets Gallery (4 live pixel widgets with one-tap pin)
        item {
            HomeScreenWidgetsCard()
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

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 2.dp)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("download_quality_locked_48k")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Low MB Mode · 48kbps",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = McWoolWhite
                                )
                                Text(
                                    text = "Every song & album saves around ~1 MB (+ synced lyrics)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.mutedInk
                                )
                            }
                            RetroBadge(label = "ALWAYS ON", useSecondary = true)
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
private fun SongTypeCountryCard(
    preferredLanguages: Set<String>,
    preferredCountry: String,
    onOpenPreferences: () -> Unit
) {
    val palette = LocalRetroPalette.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = palette.accentHighlight,
                shadowColor = palette.bevelShadow,
                pixelSize = 2.5.dp,
                steppedCorners = true,
                accentCornerColor = palette.secondaryAccent
            )
            .testTag("settings_song_type_card")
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
                        .pixelInsetSlot(fillColor = palette.slotSurface, pixelSize = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = "Song type and country",
                        tint = McDiamondCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Song Type & Country",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.onSurface
                    )
                    Text(
                        text = "${formatLanguageLabel(preferredLanguages)} · ${formatCountryLabel(preferredCountry)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = McXpLime
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            MinecraftBevelButton(
                onClick = onOpenPreferences,
                isAccent = true,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("settings_change_prefs_btn")
            ) {
                Text(
                    text = "CHANGE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = McWoolWhite,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }
    }
}

private data class WidgetCatalogEntry(
    val title: String,
    val size: String,
    val desc: String,
    val providerClass: Class<*>
)

@Composable
private fun HomeScreenWidgetsCard() {
    val palette = LocalRetroPalette.current
    val context = LocalContext.current
    val widgets = remember {
        listOf(
            WidgetCatalogEntry(
                title = "Live Lyrics",
                size = "4×2",
                desc = "Synced karaoke lyrics + active line highlight",
                providerClass = com.example.widget.LiveLyricsWidgetProvider::class.java
            ),
            WidgetCatalogEntry(
                title = "Song Card Lyrics",
                size = "4×3",
                desc = "Full cover card, 3 lyric lines & controls",
                providerClass = com.example.widget.SongCardLyricsWidgetProvider::class.java
            ),
            WidgetCatalogEntry(
                title = "Mini Strip",
                size = "4×1",
                desc = "Slim player bar with prev, play & next",
                providerClass = com.example.widget.MiniPlayerWidgetProvider::class.java
            ),
            WidgetCatalogEntry(
                title = "Compact Cube",
                size = "2×2",
                desc = "Square pixel art cube with quick play toggle",
                providerClass = com.example.widget.CompactPillWidgetProvider::class.java
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .pixelBevelBorder(
                fillColor = palette.cardSurface,
                outerColor = McObsidianInk,
                highlightColor = McXpLime,
                shadowColor = palette.bevelShadow,
                pixelSize = 2.5.dp,
                steppedCorners = true,
                accentCornerColor = McDiamondCyan
            )
            .testTag("settings_widgets_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = "Home screen widgets",
                        tint = McXpLime,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Home Screen Widgets",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = palette.onSurface
                        )
                        Text(
                            text = "4 pixel widgets · live lyrics & controls",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.mutedInk
                        )
                    }
                }
                RetroBadge(label = "4 TYPES", useSecondary = true)
            }

            widgets.forEach { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 1.5.dp)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (entry.title.contains("Lyrics")) Icons.Rounded.Lyrics else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = McDiamondCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "${entry.title}  [${entry.size}]",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = McWoolWhite,
                                maxLines = 1
                            )
                            Text(
                                text = entry.desc,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.mutedInk,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    MinecraftBevelButton(
                        onClick = {
                            val appWidgetManager = AppWidgetManager.getInstance(context)
                            val provider = ComponentName(context, entry.providerClass)
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && appWidgetManager.isRequestPinAppWidgetSupported) {
                                val ok = appWidgetManager.requestPinAppWidget(provider, null, null)
                                if (!ok) {
                                    Toast.makeText(
                                        context,
                                        "Long-press your home screen → Widgets → MineChord",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            } else {
                                Toast.makeText(
                                    context,
                                    "Long-press your home screen → Widgets → MineChord",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        fillColor = McGrassGreen,
                        highlightColor = McGrassHighlight,
                        shadowColor = McGrassShadow,
                        pixelSize = 1.5.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("add_widget_${entry.size.replace("×", "x")}_${entry.title.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = McWoolWhite, modifier = Modifier.size(15.dp))
                            Text(
                                text = "ADD",
                                style = MaterialTheme.typography.labelSmall.copy(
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

@Composable
private fun DynamicIslandPixelCard(
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit
) {
    val palette = LocalRetroPalette.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasOverlayPermission by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
        )
    }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasOverlayPermission =
                    Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val borderAccent = if (enabled && hasOverlayPermission) palette.secondaryAccent else palette.bevelHighlight
    val cornerAccent = if (enabled) palette.accentHighlight else palette.outline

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
            .testTag("settings_dynamic_island_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Dynamic Island pixel effect",
                            tint = if (enabled) palette.secondaryAccent else palette.mutedInk,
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
                                text = "Dynamic Island Pixel",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = palette.onSurface
                            )
                            RetroBadge(
                                label = when {
                                    !enabled -> "OFF"
                                    hasOverlayPermission -> "LIVE"
                                    else -> "ALLOW"
                                },
                                useSecondary = enabled && hasOverlayPermission
                            )
                        }
                        Text(
                            text = when {
                                !enabled -> "Disabled when leaving the app"
                                hasOverlayPermission -> "Shows floating pixel player + live lyrics in background"
                                else -> "Grant overlay permission to show above other apps"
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
                    modifier = Modifier.testTag("settings_dynamic_island_toggle")
                )
            }

            if (enabled && !hasOverlayPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                MinecraftBevelButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${context.packageName}")
                            )
                            context.startActivity(intent)
                        }
                    },
                    isAccent = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("settings_dynamic_island_permission_btn")
                ) {
                    Text(
                        text = "ALLOW PIXEL OVERLAY",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = palette.onAccent
                    )
                }
            }
        }
    }
}
