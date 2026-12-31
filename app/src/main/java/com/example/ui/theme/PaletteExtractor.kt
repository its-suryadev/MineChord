package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import coil.ImageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.example.data.model.RetroPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

object PaletteExtractor {

    private val paletteCache = ConcurrentHashMap<String, RetroPalette>()

    suspend fun extractFromUrl(context: Context, imageUrl: String): RetroPalette =
        withContext(Dispatchers.IO) {
            val clean = imageUrl.trim()
            if (clean.isBlank()) return@withContext RetroPalette.Default
            paletteCache[clean]?.let { return@withContext it }

            val normalized = when {
                clean.startsWith("//") -> "https:$clean"
                clean.startsWith("http://", ignoreCase = true) -> "https://" + clean.removePrefix("http://").removePrefix("HTTP://")
                else -> clean
            }
            val result = runCatching {
                val loader = ImageLoader(context)
                val request = ImageRequest.Builder(context)
                    .data(normalized)
                    .size(96, 96)
                    .allowHardware(false)
                    .build()
                val res = loader.execute(request)
                val bitmap = (res as? SuccessResult)?.drawable
                    ?.let { (it as? BitmapDrawable)?.bitmap }
                    ?: return@withContext RetroPalette.Default
                extractFromBitmap(bitmap)
            }.getOrDefault(RetroPalette.Default)

            if (result.isExtracted) {
                paletteCache[clean] = result
            }
            result
        }

    fun extractFromBitmap(source: Bitmap): RetroPalette {
        val scaled = Bitmap.createScaledBitmap(source, 48, 48, true)
        val width = scaled.width
        val height = scaled.height
        val pixels = IntArray(width * height)
        scaled.getPixels(pixels, 0, width, 0, 0, width, height)

        // Bucket colors into 24 hue bins (15 degrees each) weighted heavily by vibrancy
        val binWeight = FloatArray(24)
        val binSumR = FloatArray(24)
        val binSumG = FloatArray(24)
        val binSumB = FloatArray(24)

        var totalR = 0f
        var totalG = 0f
        var totalB = 0f
        var totalCount = 0

        val hsv = FloatArray(3)
        for (pixel in pixels) {
            val a = (pixel ushr 24) and 0xFF
            if (a < 180) continue
            val r = (pixel ushr 16) and 0xFF
            val g = (pixel ushr 8) and 0xFF
            val b = pixel and 0xFF
            totalR += r
            totalG += g
            totalB += b
            totalCount++

            android.graphics.Color.RGBToHSV(r, g, b, hsv)
            val hue = hsv[0]
            val sat = hsv[1]
            val value = hsv[2]

            if (sat < 0.12f || value < 0.08f || value > 0.97f) continue
            val bin = ((hue / 15f).toInt()).coerceIn(0, 23)
            val weight = (sat * sat * 1.4f + 0.08f) * (1f - abs(value - 0.56f) * 0.65f)
            binWeight[bin] += weight
            binSumR[bin] += r * weight
            binSumG[bin] += g * weight
            binSumB[bin] += b * weight
        }

        if (totalCount == 0) return RetroPalette.Default

        // Find dominant vibrant hue bucket
        var primaryBin = -1
        var maxWeight = 0f
        for (i in 0 until 24) {
            if (binWeight[i] > maxWeight) {
                maxWeight = binWeight[i]
                primaryBin = i
            }
        }

        // Monochrome / moody cover fallback: derive rich harmonic triad from average tint
        if (primaryBin == -1 || maxWeight < 0.8f) {
            val avgR = (totalR / totalCount).toInt().coerceIn(0, 255)
            val avgG = (totalG / totalCount).toInt().coerceIn(0, 255)
            val avgB = (totalB / totalCount).toInt().coerceIn(0, 255)
            val baseColor = android.graphics.Color.rgb(avgR, avgG, avgB)
            return buildVibrantPalette(
                dominantRgb = baseColor,
                secondaryRgb = shiftHue(baseColor, 68f),
                tertiaryRgb = shiftHue(baseColor, -110f)
            )
        }

        val dominantColor = android.graphics.Color.rgb(
            (binSumR[primaryBin] / binWeight[primaryBin]).toInt().coerceIn(0, 255),
            (binSumG[primaryBin] / binWeight[primaryBin]).toInt().coerceIn(0, 255),
            (binSumB[primaryBin] / binWeight[primaryBin]).toInt().coerceIn(0, 255)
        )

        // Find best contrasting second hue bucket (>= 45 degrees apart)
        var secondaryBin = -1
        var secondWeight = 0f
        for (i in 0 until 24) {
            val diff = min(abs(i - primaryBin), 24 - abs(i - primaryBin))
            if (diff >= 3 && binWeight[i] > secondWeight) {
                secondWeight = binWeight[i]
                secondaryBin = i
            }
        }

        val secondaryColor = if (secondaryBin != -1 && secondWeight > maxWeight * 0.14f) {
            android.graphics.Color.rgb(
                (binSumR[secondaryBin] / binWeight[secondaryBin]).toInt().coerceIn(0, 255),
                (binSumG[secondaryBin] / binWeight[secondaryBin]).toInt().coerceIn(0, 255),
                (binSumB[secondaryBin] / binWeight[secondaryBin]).toInt().coerceIn(0, 255)
            )
        } else {
            // Bold split-analogous harmony when album art is single-tone
            shiftHue(dominantColor, 58f)
        }

        // Find optional 3rd distinct hue bucket for extra colorful XP/particle/glow spark
        var tertiaryBin = -1
        var thirdWeight = 0f
        for (i in 0 until 24) {
            val d1 = min(abs(i - primaryBin), 24 - abs(i - primaryBin))
            val d2 = if (secondaryBin != -1) min(abs(i - secondaryBin), 24 - abs(i - secondaryBin)) else 12
            if (d1 >= 3 && d2 >= 3 && binWeight[i] > thirdWeight) {
                thirdWeight = binWeight[i]
                tertiaryBin = i
            }
        }

        val tertiaryColor = if (tertiaryBin != -1 && thirdWeight > maxWeight * 0.10f) {
            android.graphics.Color.rgb(
                (binSumR[tertiaryBin] / binWeight[tertiaryBin]).toInt().coerceIn(0, 255),
                (binSumG[tertiaryBin] / binWeight[tertiaryBin]).toInt().coerceIn(0, 255),
                (binSumB[tertiaryBin] / binWeight[tertiaryBin]).toInt().coerceIn(0, 255)
            )
        } else {
            shiftHue(secondaryColor, 95f)
        }

        return buildVibrantPalette(dominantColor, secondaryColor, tertiaryColor)
    }

    private fun buildVibrantPalette(
        dominantRgb: Int,
        secondaryRgb: Int,
        tertiaryRgb: Int
    ): RetroPalette {
        val domHsv = FloatArray(3)
        val secHsv = FloatArray(3)
        val terHsv = FloatArray(3)
        android.graphics.Color.colorToHSV(dominantRgb, domHsv)
        android.graphics.Color.colorToHSV(secondaryRgb, secHsv)
        android.graphics.Color.colorToHSV(tertiaryRgb, terHsv)

        val domHue = domHsv[0]
        val domSat = domHsv[1]
        val secHue = secHsv[0]
        val terHue = terHsv[0]

        // Rich, unmistakably colorful dark surfaces tinted strongly by the active album cover
        val bgSat = (domSat * 0.72f + 0.24f).coerceIn(0.36f, 0.62f)
        val primarySurface = hsvColor(domHue, bgSat, 0.14f)
        val slotSurface = hsvColor(domHue, (bgSat + 0.08f).coerceAtMost(0.72f), 0.10f)
        val cardSurface = hsvColor(domHue, (bgSat * 0.90f).coerceIn(0.30f, 0.56f), 0.22f)
        val elevatedSurface = hsvColor(domHue, (bgSat * 0.85f).coerceIn(0.28f, 0.52f), 0.29f)
        val bevelHighlight = hsvColor(domHue, (bgSat * 0.78f).coerceIn(0.24f, 0.50f), 0.62f)
        val bevelShadow = hsvColor(domHue, (bgSat + 0.10f).coerceAtMost(0.74f), 0.07f)
        val outlineColor = hsvColor(domHue, (bgSat * 0.82f).coerceIn(0.28f, 0.54f), 0.48f)

        // Luminous vibrant primary accent straight from the song cover
        val accent = hsvColor(
            h = domHue,
            s = max(domSat, 0.68f).coerceIn(0.68f, 0.92f),
            v = max(domHsv[2], 0.90f).coerceAtMost(0.98f)
        )
        val accentHighlight = hsvColor(
            h = (domHue + 10f) % 360f,
            s = (max(domSat, 0.52f) * 0.68f).coerceIn(0.34f, 0.68f),
            v = 0.99f
        )
        val accentShadow = hsvColor(
            h = (domHue + 354f) % 360f,
            s = max(domSat, 0.74f).coerceIn(0.72f, 0.95f),
            v = 0.46f
        )

        // Contrasting secondary & tertiary accents for full rainbow-rich energy
        val secondaryAccent = hsvColor(
            h = secHue,
            s = max(secHsv[1], 0.64f).coerceIn(0.64f, 0.90f),
            v = max(secHsv[2], 0.88f).coerceAtMost(0.99f)
        )
        val tertiaryAccent = hsvColor(
            h = terHue,
            s = max(terHsv[1], 0.60f).coerceIn(0.60f, 0.88f),
            v = max(terHsv[2], 0.90f).coerceAtMost(0.99f)
        )

        val onSurface = hsvColor(domHue, 0.08f, 0.97f)
        val mutedInk = hsvColor(domHue, 0.22f, 0.78f)
        val onAccent = if (accent.luminance() > 0.42f) McObsidianInk else Color(0xFFFAFBF7)

        return RetroPalette(
            primarySurface = primarySurface,
            cardSurface = cardSurface,
            elevatedSurface = elevatedSurface,
            slotSurface = slotSurface,
            bevelHighlight = bevelHighlight,
            bevelShadow = bevelShadow,
            accent = accent,
            accentHighlight = accentHighlight,
            accentShadow = accentShadow,
            secondaryAccent = secondaryAccent,
            tertiaryAccent = tertiaryAccent,
            onSurface = onSurface,
            onAccent = onAccent,
            mutedInk = mutedInk,
            outline = outlineColor,
            isExtracted = true
        )
    }

    private fun shiftHue(colorInt: Int, degrees: Float): Int {
        val hsv = FloatArray(3)
        android.graphics.Color.colorToHSV(colorInt, hsv)
        hsv[0] = (hsv[0] + degrees) % 360f
        if (hsv[0] < 0f) hsv[0] += 360f
        return android.graphics.Color.HSVToColor(hsv)
    }

    private fun hsvColor(h: Float, s: Float, v: Float): Color {
        return Color(android.graphics.Color.HSVToColor(floatArrayOf(h, s, v)))
    }
}
