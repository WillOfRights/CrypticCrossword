package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import arrow.core.Either
import arrow.core.NonEmptyList
import arrow.core.raise.context.accumulate
import arrow.core.raise.context.bind
import arrow.core.raise.context.either
import arrow.core.raise.context.ensure

sealed interface YieldValidationError
data object EmptyText : YieldValidationError
data class NotAlphabetical(val text: String) : YieldValidationError
data class YieldMismatch(val expected: String, val actual: String) : YieldValidationError

/**
 * Shared validations and helpers to be reused across [YieldableCluePart]s.
 */
object YieldUtils {
    /**
     * By default, a yield's canonical form is non-empty uppercase alphabetical letters.
     */
    fun toDefaultCanonicalForm(text: String): Either<YieldValidationError, String> =
        either {
            ensure(text.isNotEmpty()) { EmptyText }
            ensure(
                text.all { it in 'A'..'Z' || it in 'a'..'z' }
            ) { NotAlphabetical(text) }
            text.uppercase()
        }

    /**
     * Validate that [yield] is exactly the canonical form of [source], returning the yield if so.
     */
    fun validateYieldMatchesCanonicalForm(
        yield: String,
        source: String,
        toCanonicalForm: (String) -> Either<YieldValidationError, String> = YieldUtils::toDefaultCanonicalForm,
    ): Either<YieldValidationError, String> =
        either {
            val expected = toCanonicalForm(source).bind()
            ensure(yield == expected) { YieldMismatch(expected, yield) }
            yield
        }
}
