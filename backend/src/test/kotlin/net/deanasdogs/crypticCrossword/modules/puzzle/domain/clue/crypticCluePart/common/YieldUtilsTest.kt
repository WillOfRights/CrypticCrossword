package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import arrow.core.left
import arrow.core.right
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class YieldUtilsTest {
    @Test
    fun canonicalFormUppercasesAlphabeticalText() {
        assertEquals(YieldUtils.mapFodderToCanonicalYield("bAr"), "BAR".right())
    }

    @Test
    fun canonicalFormRejectsEmptyText() {
        assertEquals(EmptyText.left(), YieldUtils.mapFodderToCanonicalYield(""))
    }

    @ParameterizedTest
    @ValueSource(strings = ["bar ", "it's", "b4r", "ß", "é"])
    fun canonicalFormRejectsNonAsciiLetters(text: String) {
        assertEquals(NotAlphabetical(text).left(), YieldUtils.mapFodderToCanonicalYield(text))
    }
}
