package com.yahyasleem.oracle.domain.terminal

/**
 * Truncates [text] to at most [maxLength] UTF-16 code units without splitting
 * a grapheme cluster and without ever emitting an unpaired surrogate.
 *
 * This is a deliberately small, deterministic subset of UAX #29 extended
 * grapheme clusters: combining, spacing and enclosing marks, variation
 * selectors, emoji skin-tone modifiers, tag characters, ZWJ sequences,
 * regional-indicator pairs, Hangul Jamo syllables, virama-linked Indic
 * conjuncts, selected prepend characters, and CRLF are kept together.
 *
 * Why not `java.text.BreakIterator`: its character iterator is the host JDK's
 * implementation under Robolectric/JVM tests but the device ICU
 * implementation on Android, so behaviour can differ between the test
 * runtime and the shipped app; and a JDK probe showed it happily keeps a
 * lone surrogate at the truncation boundary. The hand-rolled version is
 * identical on every runtime, needs no heavyweight dependency, and
 * conservatively over-groups (any ZWJ joins the following code point; a
 * virama joins a following same-block letter). The cost is only that a whole
 * cluster may be dropped at the boundary more often than strictly
 * necessary; it can never split a cluster it recognises, exceed the limit,
 * or emit malformed UTF-16. It is not a complete UAX #29 implementation
 * (for example it covers a subset of prepend characters).
 *
 * Malformed input is sanitised: isolated high/low surrogates are dropped
 * instead of being preserved or paired with an unrelated neighbour.
 */
internal fun truncateTextToLimit(text: String, maxLength: Int): String {
    if (maxLength <= 0) return ""
    if (text.length <= maxLength && !containsUnpairedSurrogate(text)) return text

    val result = StringBuilder(minOf(text.length, maxLength))
    var index = 0
    while (index < text.length) {
        if (isUnpairedSurrogateAt(text, index)) {
            index++
            continue
        }

        val cluster = StringBuilder()
        val first = text.codePointAt(index)
        index += Character.charCount(first)
        cluster.appendCodePoint(first)

        if (first == '\r'.code && index < text.length && text[index] == '\n') {
            cluster.append('\n')
            index++
        } else {
            if (isRegionalIndicator(first)) {
                // Only a second regional indicator pairs with the first;
                // ordinary following text must not be grouped with it.
                index = consumeRegionalIndicatorIfPresent(text, index, cluster)
            } else if (first == ZWJ || isPrepend(first)) {
                index = consumeCodePointIfPresent(text, index, cluster)
            }

            while (index < text.length) {
                if (isUnpairedSurrogateAt(text, index)) {
                    index++
                    continue
                }
                val next = text.codePointAt(index)
                when {
                    isGraphemeExtender(next) ||
                        isHangulContinuation(cluster.codePointBefore(cluster.length), next) -> {
                        cluster.appendCodePoint(next)
                        index += Character.charCount(next)
                        if (isViramaLinker(next)) {
                            // GB9c-style linker: keep a following Indic
                            // consonant in the same cluster, but only in a
                            // plausible Indic context (see helper).
                            index = consumeLinkedConsonantIfIndic(text, index, cluster, next)
                        }
                    }
                    next == ZWJ -> {
                        cluster.appendCodePoint(next)
                        index++
                        index = consumeCodePointIfPresent(text, index, cluster)
                    }
                    else -> break
                }
            }
        }

        if (result.length + cluster.length > maxLength) break
        result.append(cluster)
    }
    return result.toString()
}

private const val ZWJ = 0x200D

/**
 * Virama/linker code points (combining class 9) for the major Indic and
 * Southeast Asian scripts. `Character.getCombiningClass` is not available
 * on Android, and this subset is intentionally conservative: recognising a
 * linker only ever keeps the following consonant in the same cluster.
 */
private val VIRAMA_LINKERS = setOf(
    0x094D, 0x09CD, 0x0A4D, 0x0ACD, 0x0B4D, 0x0BCD, 0x0C4D, 0x0CCD, 0x0D4D,
    0x0DCA, 0x0F84, 0x1039, 0x17D1, 0x17D2, 0x1B44, 0x1BAA, 0xA986, 0xA9C0,
    0x11002, 0x110B9, 0x11133, 0x111C0, 0x11241, 0x11722, 0x11941, 0x11A47,
    0x11C3F, 0x11D91, 0x1ABD,
)

private fun isViramaLinker(codePoint: Int): Boolean = codePoint in VIRAMA_LINKERS

private fun consumeCodePointIfPresent(
    text: String,
    index: Int,
    cluster: StringBuilder,
): Int {
    var remaining = index
    while (remaining < text.length && isUnpairedSurrogateAt(text, remaining)) {
        remaining++
    }
    if (remaining >= text.length) return remaining
    val codePoint = text.codePointAt(remaining)
    cluster.appendCodePoint(codePoint)
    return remaining + Character.charCount(codePoint)
}

private fun containsUnpairedSurrogate(text: String): Boolean {
    var index = 0
    while (index < text.length) {
        val char = text[index]
        when {
            char.isHighSurrogate() -> {
                if (index + 1 >= text.length || !text[index + 1].isLowSurrogate()) return true
                index += 2
            }
            char.isLowSurrogate() -> return true
            else -> index++
        }
    }
    return false
}

private fun isUnpairedSurrogateAt(text: String, index: Int): Boolean {
    val char = text[index]
    return when {
        char.isHighSurrogate() ->
            index + 1 >= text.length || !text[index + 1].isLowSurrogate()
        char.isLowSurrogate() -> true
        else -> false
    }
}

private fun isRegionalIndicator(codePoint: Int): Boolean =
    codePoint in 0x1F1E6..0x1F1FF

private fun isGraphemeExtender(codePoint: Int): Boolean {
    val type = Character.getType(codePoint)
    return type == Character.NON_SPACING_MARK.toInt() ||
        type == Character.COMBINING_SPACING_MARK.toInt() ||
        type == Character.ENCLOSING_MARK.toInt() ||
        codePoint == 0x200C || // ZWNJ
        codePoint in 0xFE00..0xFE0F || // variation selectors
        codePoint in 0xE0100..0xE01EF || // supplementary variation selectors
        codePoint in 0x1F3FB..0x1F3FF || // emoji skin-tone modifiers
        codePoint in 0xE0020..0xE007F || // tag characters (subdivision flags)
        codePoint == 0xFF9E || codePoint == 0xFF9F // halfwidth voiced marks
}

/** Consumes the next code point only if it is a regional indicator. */
private fun consumeRegionalIndicatorIfPresent(
    text: String,
    index: Int,
    cluster: StringBuilder,
): Int {
    var remaining = index
    while (remaining < text.length && isUnpairedSurrogateAt(text, remaining)) {
        remaining++
    }
    if (remaining >= text.length) return index
    val codePoint = text.codePointAt(remaining)
    if (!isRegionalIndicator(codePoint)) return index
    cluster.appendCodePoint(codePoint)
    return remaining + Character.charCount(codePoint)
}

/**
 * Consumes the following code point after a virama linker only when it is a
 * plausible Indic consonant in the same script block as the linker and the
 * cluster's base letter. This keeps ordinary text (e.g. Latin letters after
 * a stray virama) out of the cluster. It approximates GB9c's
 * Indic-consonant classification with a same-block letter check; exotic
 * scripts whose consonants sit outside the linker's block are not covered.
 */
private fun consumeLinkedConsonantIfIndic(
    text: String,
    index: Int,
    cluster: StringBuilder,
    virama: Int,
): Int {
    val base = cluster.codePointAt(0)
    if (!Character.isLetter(base) || (base shr 8) != (virama shr 8)) return index
    var remaining = index
    while (remaining < text.length && isUnpairedSurrogateAt(text, remaining)) {
        remaining++
    }
    if (remaining >= text.length) return index
    val codePoint = text.codePointAt(remaining)
    if (!Character.isLetter(codePoint) || (codePoint shr 8) != (virama shr 8)) return index
    cluster.appendCodePoint(codePoint)
    return remaining + Character.charCount(codePoint)
}

private const val HANGUL_OTHER = 0
private const val HANGUL_L = 1
private const val HANGUL_V = 2
private const val HANGUL_LV = 3
private const val HANGUL_LVT = 4
private const val HANGUL_T = 5

private fun hangulClass(codePoint: Int): Int = when (codePoint) {
    in 0x1100..0x115F, in 0xA960..0xA97C -> HANGUL_L
    in 0x1160..0x11A7, in 0xD7B0..0xD7C6 -> HANGUL_V
    in 0x11A8..0x11FF, in 0xD7FB..0xD7FF -> HANGUL_T
    in 0xAC00..0xD7A3 -> if ((codePoint - 0xAC00) % 28 == 0) HANGUL_LV else HANGUL_LVT
    else -> HANGUL_OTHER
}

/**
 * UAX #29 Hangul syllable rules GB6–GB8 for the previous code point in the
 * cluster: L × (L|V|LV|LVT), (LV|V) × (V|T), (LVT|T) × T. Jamo must not be
 * grouped with ordinary preceding text.
 */
private fun isHangulContinuation(previous: Int, next: Int): Boolean {
    val previousClass = hangulClass(previous)
    val nextClass = hangulClass(next)
    return (previousClass == HANGUL_L &&
        (nextClass == HANGUL_L || nextClass == HANGUL_V ||
            nextClass == HANGUL_LV || nextClass == HANGUL_LVT)) ||
        ((previousClass == HANGUL_LV || previousClass == HANGUL_V) &&
            (nextClass == HANGUL_V || nextClass == HANGUL_T)) ||
        ((previousClass == HANGUL_LVT || previousClass == HANGUL_T) &&
            nextClass == HANGUL_T)
}

private fun isPrepend(codePoint: Int): Boolean =
    codePoint in 0x0600..0x0605 ||
        codePoint == 0x06DD ||
        codePoint == 0x070F ||
        codePoint == 0x08E2 ||
        codePoint == 0x0D4E ||
        codePoint == 0x110BD ||
        codePoint == 0x110CD ||
        codePoint in 0x111C2..0x111C5
