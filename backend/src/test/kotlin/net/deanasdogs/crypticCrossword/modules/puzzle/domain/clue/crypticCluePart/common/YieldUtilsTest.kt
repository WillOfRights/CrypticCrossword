package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class YieldUtilsTest {
    @Test
    fun canonicalFormUppercasesAlphabeticalText() {
        assertEquals("BAR".right(), YieldUtils.toDefaultCanonicalForm("bAr"))
    }

    @Test
    fun canonicalFormRejectsEmptyText() {
        assertEquals(EmptyText.left(), YieldUtils.toDefaultCanonicalForm(""))
    }

    @ParameterizedTest
    @ValueSource(strings = ["bar ", "it's", "b4r", "ß", "é"])
    fun canonicalFormRejectsNonAsciiLetters(text: String) {
        assertEquals(NotAlphabetical(text).left(), YieldUtils.toDefaultCanonicalForm(text))
    }

    @Test
    fun matchingYieldIsReturned() {
        assertEquals("BAR".right(), YieldUtils.validateYieldMatchesCanonicalForm("BAR", "bar"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["bar", "BA", "BARS", "RAB", ""])
    fun mismatchedYieldIsReported(yield: String) {
        assertEquals(YieldMismatch("BAR", yield).left(), YieldUtils.validateYieldMatchesCanonicalForm(yield, "bar"))
    }

    @Test
    fun invalidSourceErrorIsPropagated() {
        assertEquals(NotAlphabetical("b r").left(), YieldUtils.validateYieldMatchesCanonicalForm("B R", "b r"))
    }

    @Test
    fun customCanonicalFormIsUsed() {
        val reversed: (String) -> Either<YieldValidationError, String> = { it.reversed().right() }
        assertEquals("rab".right(), YieldUtils.validateYieldMatchesCanonicalForm("rab", "bar", reversed))
    }
}
