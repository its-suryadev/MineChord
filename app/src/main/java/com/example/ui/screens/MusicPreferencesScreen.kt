package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MinecraftBevelButton
import com.example.ui.components.MinecraftWorldBackground
import com.example.ui.components.pixelBevelBorder
import com.example.ui.components.pixelInsetSlot
import com.example.ui.theme.LocalRetroPalette
import com.example.ui.theme.McBevelHighlight
import com.example.ui.theme.McBevelShadow
import com.example.ui.theme.McDiamondCyan
import com.example.ui.theme.McGrassGreen
import com.example.ui.theme.McGrassHighlight
import com.example.ui.theme.McGrassShadow
import com.example.ui.theme.McObsidianInk
import com.example.ui.theme.McStoneElevated
import com.example.ui.theme.McStonePanel
import com.example.ui.theme.McStoneSlot
import com.example.ui.theme.McWoolWhite
import com.example.ui.theme.McXpLime
import com.example.ui.theme.MonoFontFamily

data class SongTypeOption(val id: String, val label: String, val subtitle: String)
data class CountryOption(val code: String, val label: String, val tag: String)

val SONG_TYPE_OPTIONS = listOf(
    SongTypeOption("hindi", "Hindi", "Bollywood & Desi"),
    SongTypeOption("english", "English", "Pop, Rap & Global"),
    SongTypeOption("punjabi", "Punjabi", "Bhangra & Drill"),
    SongTypeOption("tamil", "Tamil", "Kollywood Hits"),
    SongTypeOption("telugu", "Telugu", "Tollywood Hits"),
    SongTypeOption("marathi", "Marathi", "Regional Mix"),
    SongTypeOption("bhojpuri", "Bhojpuri", "Trending Desi"),
    SongTypeOption("haryanvi", "Haryanvi", "DJ & Beats"),
    SongTypeOption("malayalam", "Malayalam", "Mollywood"),
    SongTypeOption("bengali", "Bengali", "Indie & Classics"),
    SongTypeOption("korean", "Korean", "K-Pop"),
    SongTypeOption("spanish", "Spanish", "Latin Viral"),
    SongTypeOption("all", "Anything / All", "Global Mix")
)

val COUNTRY_OPTIONS = listOf(
    CountryOption("in", "India", "IN"),
    CountryOption("us", "United States", "US"),
    CountryOption("gb", "United Kingdom", "UK"),
    CountryOption("ca", "Canada", "CA"),
    CountryOption("au", "Australia", "AU"),
    CountryOption("ae", "UAE", "AE"),
    CountryOption("global", "Worldwide", "ALL")
)

fun formatLanguageLabel(codes: Set<String>): String {
    if (codes.isEmpty() || "all" in codes) return "All Songs"
    return codes.mapNotNull { code ->
        SONG_TYPE_OPTIONS.firstOrNull { it.id == code.lowercase() }?.label
            ?: code.replaceFirstChar { it.uppercase() }
    }.take(2).joinToString(" + ") + if (codes.size > 2) " +${codes.size - 2}" else ""
}

fun formatCountryLabel(code: String): String {
    return COUNTRY_OPTIONS.firstOrNull { it.code == code.lowercase() }?.label ?: "India"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MusicPreferencesScreen(
    initialLanguages: Set<String>,
    initialCountry: String,
    isFirstTime: Boolean,
    onSave: (Set<String>, String) -> Unit,
    onDismiss: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRetroPalette.current
    var selectedLanguages by remember(initialLanguages) {
        mutableStateOf(initialLanguages.ifEmpty { setOf("hindi") })
    }
    var selectedCountry by remember(initialCountry) {
        mutableStateOf(initialCountry.ifBlank { "in" })
    }

    if (onDismiss != null && !isFirstTime) {
        BackHandler(onBack = onDismiss)
    }

    MinecraftWorldBackground(
        isPlaying = false,
        modifier = modifier
            .fillMaxSize()
            .testTag("music_preferences_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            if (!isFirstTime && onDismiss != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("prefs_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = McWoolWhite
                        )
                    }
                    Text(
                        text = "SONG TYPE & COUNTRY",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = McXpLime
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .pixelInsetSlot(fillColor = Color(0xFF141517), pixelSize = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.ic_minechord_badge),
                                    contentDescription = "MineChord logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isFirstTime) "Welcome to MineChord" else "Taste & Region",
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Black
                                    ),
                                    color = McWoolWhite
                                )
                                Text(
                                    text = "Pick your song type & country for live charts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = McXpLime
                                )
                            }
                        }
                    }
                }

                // Section 1: Song Type / Language
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = palette.accentHighlight,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Choose Song Type (Pick 1 or more)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = McWoolWhite
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SONG_TYPE_OPTIONS.forEach { option ->
                                val isSelected = option.id in selectedLanguages
                                Box(
                                    modifier = Modifier
                                        .pixelBevelBorder(
                                            fillColor = if (isSelected) McGrassGreen else McStonePanel,
                                            outerColor = McObsidianInk,
                                            highlightColor = if (isSelected) McGrassHighlight else McBevelHighlight,
                                            shadowColor = if (isSelected) McGrassShadow else McBevelShadow,
                                            pixelSize = 2.dp,
                                            steppedCorners = true,
                                            accentCornerColor = if (isSelected) McXpLime else null
                                        )
                                        .clickable {
                                            selectedLanguages = if (option.id == "all") {
                                                setOf("all")
                                            } else {
                                                val withoutAll = selectedLanguages - "all"
                                                if (option.id in withoutAll) {
                                                    val next = withoutAll - option.id
                                                    next.ifEmpty { setOf(option.id) }
                                                } else {
                                                    withoutAll + option.id
                                                }
                                            }
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("pref_lang_${option.id}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (isSelected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = McXpLime,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = McWoolWhite
                                            )
                                            Text(
                                                text = option.subtitle,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontSize = 9.sp
                                                ),
                                                color = if (isSelected) McWoolWhite.copy(alpha = 0.88f) else palette.mutedInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section 2: Country / Chart Region
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = McDiamondCyan,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Choose Your Country",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = McWoolWhite
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            COUNTRY_OPTIONS.forEach { country ->
                                val isSelected = selectedCountry == country.code
                                Box(
                                    modifier = Modifier
                                        .pixelBevelBorder(
                                            fillColor = if (isSelected) McStoneElevated else McStonePanel,
                                            outerColor = McObsidianInk,
                                            highlightColor = if (isSelected) McDiamondCyan else McBevelHighlight,
                                            shadowColor = McBevelShadow,
                                            pixelSize = 2.dp,
                                            steppedCorners = true,
                                            accentCornerColor = if (isSelected) McDiamondCyan else null
                                        )
                                        .clickable { selectedCountry = country.code }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("pref_country_${country.code}")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .pixelInsetSlot(fillColor = McStoneSlot, pixelSize = 1.dp)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = country.tag,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontWeight = FontWeight.Black
                                                ),
                                                color = if (isSelected) McDiamondCyan else palette.mutedInk
                                            )
                                        }
                                        Text(
                                            text = country.label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = if (isSelected) McDiamondCyan else McWoolWhite
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Helpful preview banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .pixelBevelBorder(
                                fillColor = McStoneSlot,
                                outerColor = McObsidianInk,
                                highlightColor = McBevelHighlight,
                                shadowColor = McBevelShadow,
                                pixelSize = 2.dp,
                                steppedCorners = true
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = null,
                                tint = McXpLime,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Live Suggestions Ready",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = McWoolWhite
                                )
                                Text(
                                    text = "Trending songs & albums for ${formatLanguageLabel(selectedLanguages)} · ${formatCountryLabel(selectedCountry)}. All downloads stay ultra-low MB (48kbps).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.mutedInk
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Save CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(McObsidianInk.copy(alpha = 0.85f))
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                MinecraftBevelButton(
                    onClick = { onSave(selectedLanguages, selectedCountry) },
                    isAccent = true,
                    fillColor = McGrassGreen,
                    highlightColor = McGrassHighlight,
                    shadowColor = McGrassShadow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("prefs_save_discover_btn")
                ) {
                    Text(
                        text = if (isFirstTime) "SAVE & DISCOVER SONGS" else "UPDATE SUGGESTIONS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.8.sp
                        ),
                        color = McWoolWhite
                    )
                }
            }
        }
    }
}
