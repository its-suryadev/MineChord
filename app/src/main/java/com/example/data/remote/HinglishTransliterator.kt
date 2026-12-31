package com.example.data.remote

object HinglishTransliterator {

    private val independentVowels = mapOf(
        'अ' to "a", 'आ' to "aa", 'इ' to "i", 'ई' to "ee",
        'उ' to "u", 'ऊ' to "oo", 'ऋ' to "ri", 'ए' to "e",
        'ऐ' to "ai", 'ओ' to "o", 'औ' to "au", 'ऑ' to "o", 'ऍ' to "e"
    )

    private val matras = mapOf(
        'ा' to "a", 'ि' to "i", 'ी' to "ee",
        'ु' to "u", 'ू' to "oo", 'ृ' to "ri",
        'े' to "e", 'ै' to "ai", 'ो' to "o",
        'ौ' to "au", 'ॉ' to "o", 'ॅ' to "e"
    )

    private val consonants = mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "n",
        'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "n",
        'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
        'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
        'य' to "y", 'र' to "r", 'ल' to "l", 'ळ' to "l", 'व' to "v",
        'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h",
        'क़' to "q", 'ख़' to "kh", 'ग़' to "gh", 'ज़' to "z",
        'ड़' to "r", 'ढ़' to "rh", 'फ़' to "f", 'य़' to "y"
    )

    private val nuktaOverrides = mapOf(
        'क' to "q", 'ख' to "kh", 'ग' to "gh",
        'ज' to "z", 'ड' to "r", 'ढ' to "rh", 'फ' to "f"
    )

    private val labials = setOf('प', 'फ', 'ब', 'भ', 'म', 'फ़')
    private const val VIRAMA = '्'
    private const val NUKTA = '़'
    private const val ANUSVARA = 'ं'
    private const val CHANDRABINDU = 'ँ'
    private const val VISARGA = 'ः'

    fun containsDevanagari(text: String): Boolean {
        return text.any { it in '\u0900'..'\u097F' }
    }

    fun toHinglish(input: String): String {
        if (!containsDevanagari(input)) return input

        // Preserve non-Devanagari tokens & punctuation naturally
        val result = StringBuilder(input.length + 16)
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            if (ch in '\u0900'..'\u097F') {
                val start = i
                while (i < input.length && input[i] in '\u0900'..'\u097F') {
                    i++
                }
                val word = input.substring(start, i)
                result.append(transliterateWord(word))
            } else {
                result.append(ch)
                i++
            }
        }
        return polishCommonHinglish(result.toString())
    }

    private fun transliterateWord(word: String): String {
        // Common exact Bollywood lyric words for natural Hinglish spelling
        COMMON_WORDS[word]?.let { return it }

        val sb = StringBuilder()
        val len = word.length
        var i = 0

        while (i < len) {
            val ch = word[i]

            if (ch == '।') {
                sb.append('.')
                i++
                continue
            }

            if (ch == '॥') {
                sb.append('.')
                i++
                continue
            }

            // Independent vowel
            independentVowels[ch]?.let { v ->
                sb.append(v)
                i++
                return@let
            } ?: run {
                // Consonant (+ optional nukta)
                val baseConsonant = consonants[ch]
                if (baseConsonant != null) {
                    var consRom = baseConsonant
                    var nextIdx = i + 1

                    if (nextIdx < len && word[nextIdx] == NUKTA) {
                        consRom = nuktaOverrides[ch] ?: baseConsonant
                        nextIdx++
                    }

                    // Handle conjuncts: क्ष, त्र, ज्ञ
                    if (nextIdx + 1 < len && word[nextIdx] == VIRAMA) {
                        val afterVirama = word[nextIdx + 1]
                        if (ch == 'क' && afterVirama == 'ष') {
                            consRom = "ksh"
                            nextIdx += 2
                        } else if (ch == 'ज' && afterVirama == 'ञ') {
                            consRom = "gy"
                            nextIdx += 2
                        } else if (ch == 'त' && afterVirama == 'र') {
                            consRom = "tr"
                            nextIdx += 2
                        } else {
                            // Half consonant: emit without inherent 'a'
                            sb.append(consRom)
                            i = nextIdx + 1
                            continue
                        }
                    }

                    sb.append(consRom)

                    if (nextIdx < len) {
                        val follower = word[nextIdx]
                        val matra = matras[follower]
                        when {
                            matra != null -> {
                                sb.append(matra)
                                i = nextIdx + 1
                            }
                            follower == VIRAMA -> {
                                i = nextIdx + 1
                            }
                            follower == ANUSVARA || follower == CHANDRABINDU -> {
                                val nextCons = word.getOrNull(nextIdx + 1)
                                sb.append("a")
                                sb.append(if (nextCons != null && nextCons in labials) "m" else "n")
                                i = nextIdx + 1
                            }
                            follower == VISARGA -> {
                                sb.append("ah")
                                i = nextIdx + 1
                            }
                            else -> {
                                // Inherent schwa vowel 'a', skipping word-internal schwa before final consonant
                                val isPenultBeforeBareEnd = (nextIdx == len - 1 && consonants.containsKey(follower))
                                val skipSchwa = shouldDeleteInternalSchwa(word, nextIdx)
                                if (!skipSchwa && !isPenultBeforeBareEnd) {
                                    sb.append('a')
                                } else if (isPenultBeforeBareEnd) {
                                    sb.append('a')
                                }
                                i = nextIdx
                            }
                        }
                    } else {
                        // Word-final consonant: standard Hindi schwa deletion (e.g. दिल -> dil, प्यार -> pyaar)
                        i = nextIdx
                    }
                    return@run
                }

                // Standalone matra or nasalization
                when (ch) {
                    in matras -> sb.append(matras[ch])
                    ANUSVARA, CHANDRABINDU -> {
                        val nextCons = word.getOrNull(i + 1)
                        sb.append(if (nextCons != null && nextCons in labials) "m" else "n")
                    }
                    VISARGA -> sb.append("h")
                    VIRAMA, NUKTA -> Unit
                    else -> sb.append(ch)
                }
                i++
            }
        }
        return sb.toString()
    }

    private fun shouldDeleteInternalSchwa(word: String, nextIdx: Int): Boolean {
        if (nextIdx <= 0 || nextIdx >= word.length - 1) return false
        val prev = word[nextIdx - 1]
        val curr = word[nextIdx]
        val after = word[nextIdx + 1]
        // Only delete between two bare consonants followed by a vowel matra (e.g. समझो -> samjho, दिलकश)
        return prev in consonants && curr in consonants && after in matras && word.length >= 3
    }

    private fun polishCommonHinglish(text: String): String {
        return text
            .replace(Regex("""\s+"""), " ")
            .replace(" ,", ",")
            .replace(" .", ".")
            .trim()
    }

    private val COMMON_WORDS = mapOf(
        "मैं" to "main", "में" to "mein", "है" to "hai", "हैं" to "hain", "हूँ" to "hoon", "हूं" to "hoon",
        "हो" to "ho", "था" to "tha", "थी" to "thi", "थे" to "the", "के" to "ke", "की" to "ki", "का" to "ka",
        "को" to "ko", "से" to "se", "ने" to "ne", "पर" to "par", "पे" to "pe", "ये" to "ye", "यह" to "yeh",
        "वो" to "wo", "वह" to "woh", "तो" to "to", "भी" to "bhi", "ही" to "hi", "ना" to "na", "नहीं" to "nahi",
        "नहि" to "nahi", "तुम" to "tum", "तेरा" to "tera", "तेरी" to "teri", "तेरे" to "tere", "तुझे" to "tujhe",
        "तुझको" to "tujhko", "तुझसे" to "tujhse", "तुम्हें" to "tumhein", "मेरा" to "mera", "मेरी" to "meri",
        "मेरे" to "mere", "मुझे" to "mujhe", "मुझको" to "mujhko", "मुझसे" to "mujhse", "हम" to "hum",
        "हमें" to "humein", "हमारा" to "hamara", "हमारी" to "hamari", "हमारे" to "hamare", "दिल" to "dil",
        "प्यार" to "pyaar", "इश्क" to "ishq", "इश्क़" to "ishq", "मोहब्बत" to "mohabbat", "ज़िन्दगी" to "zindagi",
        "जिंदगी" to "zindagi", "ज़िंदगी" to "zindagi", "रात" to "raat", "दिन" to "din", "चाँद" to "chaand",
        "चांद" to "chaand", "आँखें" to "aankhein", "आंखें" to "aankhein", "आँखों" to "aankhon", "आंखों" to "aankhon",
        "सपने" to "sapne", "ख़्वाब" to "khwaab", "ख्वाब" to "khwaab", "याद" to "yaad", "यादें" to "yaadein",
        "साथ" to "saath", "हाथ" to "haath", "बात" to "baat", "बातें" to "baatein", "साँसें" to "saansein",
        "सांसें" to "saansein", "धड़कन" to "dhadkan", "ख़ुशी" to "khushi", "खुशी" to "khushi", "ग़म" to "gham",
        "गम" to "gham", "तन्हा" to "tanha", "दुनिया" to "duniya", "आसमां" to "aasmaan", "आसमान" to "aasmaan",
        "हवा" to "hawa", "बारिश" to "baarish", "सावन" to "saawan", "क्यों" to "kyun", "क्योंकि" to "kyunki",
        "अब" to "ab", "जब" to "jab", "तब" to "tab", "सब" to "sab", "कब" to "kab", "और" to "aur", "या" to "ya",
        "कि" to "ki", "जो" to "jo", "कह" to "keh", "रहा" to "raha", "रही" to "rahi", "रहे" to "rahe",
        "गया" to "gaya", "गयी" to "gayi", "गई" to "gayi", "गए" to "gaye", "आया" to "aaya", "आयी" to "aayi",
        "आई" to "aayi", "आए" to "aaye", "जाना" to "jaana", "आना" to "aana", "जीना" to "jeena", "मरना" to "marna",
        "होना" to "hona", "रो" to "ro", "हँस" to "hans", "तुमसे" to "tumse", "सनम" to "sanam", "जान" to "jaan",
        "जानेमन" to "jaaneman", "ओ" to "o", "अरे" to "are", "बस" to "bas", "फिर" to "phir", "कोई" to "koi",
        "सबकुछ" to "sabkuch", "कुछ" to "kuch", "यहाँ" to "yahan", "यहा" to "yaha", "वहाँ" to "wahan",
        "कहाँ" to "kahan", "जहाँ" to "jahan", "अगर" to "agar", "मगर" to "magar", "लेकिन" to "lekin",
        "सिर्फ" to "sirf", "सिर्फ़" to "sirf", "हर" to "har", "एक" to "ek", "दो" to "do", "वोही" to "wohi",
        "यही" to "yahi", "सही" to "sahi", "अच्छा" to "accha", "बुरा" to "bura", "बड़ा" to "bada", "छोटा" to "chhota",
        "सदा" to "sada", "कभी" to "kabhi", "अभी" to "abhi", "सभी" to "sabhi", "बिना" to "bina", "लिए" to "liye",
        "लिये" to "liye", "हुए" to "hue", "हुई" to "hui", "हुआ" to "hua", "कर" to "kar", "करके" to "karke",
        "देना" to "dena", "लेना" to "lena", "बना" to "bana", "सजा" to "saja", "मजा" to "maja", "सफ़र" to "safar",
        "सफर" to "safar", "नज़र" to "nazar", "नजर" to "nazar", "क़दम" to "qadam", "कदम" to "qadam",
        "ज़माना" to "zamana", "जमाना" to "zamana", "आशिक़ी" to "aashiqui", "आशिकी" to "aashiqui",
        "दीवाना" to "deewana", "दीवानी" to "deewani", "परवाना" to "parwana", "कहानी" to "kahani",
        "नग़मा" to "naghma", "तराना" to "tarana", "सरगम" to "sargam", "चैन" to "chain", "बेचैन" to "bechain",
        "राह" to "raah", "राहें" to "raahein", "छोड़" to "chhod", "तोड़" to "tod", "जोड़" to "jod", "मोड़" to "mod"
    )
}
