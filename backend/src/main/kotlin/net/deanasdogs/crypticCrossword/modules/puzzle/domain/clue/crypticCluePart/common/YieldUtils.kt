package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import arrow.core.Either
import arrow.core.raise.context.either
import arrow.core.raise.context.ensure

sealed interface YieldValidationError

data object EmptyText : YieldValidationError

data class NotAlphabetical(
    val text: String,
) : YieldValidationError

/**
 * Shared validations and helpers to be reused across [YieldableCluePart]s.
 */
object YieldUtils {
    /**
     * The canonical form of [clueText] that is being used directly as fodder and hence is being mapped to yield. This
     * must be non-empty alphabetical text, which will be mapped to uppercase.
     */
    fun mapFodderToCanonicalYield(clueText: String): Either<YieldValidationError, String> =
        either {
            ensure(clueText.isNotEmpty()) { EmptyText }
            ensure(
                clueText.all { it in 'A'..'Z' || it in 'a'..'z' },
            ) { NotAlphabetical(clueText) }
            clueText.uppercase()
        }
}
