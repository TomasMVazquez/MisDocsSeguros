package com.applications.toms.misdocsseguros.feature.library.domain.model

import java.text.Normalizer

private const val COMBINING_TILDE = '̃'

/** Key to compare category names: no case, no accents, no surrounding spaces. «ñ» stays: «año» is not «ano». */
fun categoryNameKey(name: String): String {
    val decomposed = Normalizer.normalize(name.trim().lowercase(), Normalizer.Form.NFD)
    val kept = StringBuilder()
    for (char in decomposed) {
        val isAccent = Character.getType(char) == Character.NON_SPACING_MARK.toInt()
        val isTildeOfN = char == COMBINING_TILDE && kept.lastOrNull() == 'n'
        if (!isAccent || isTildeOfN) kept.append(char)
    }
    return Normalizer.normalize(kept, Normalizer.Form.NFC)
}
