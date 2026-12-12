package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.CrypticCluePart

/**
 * A validation failure for a single part of a cryptic clue tree, as accumulated by
 * [net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.CrypticCluePart.validate].
 */
sealed interface CluePartValidationError {
    /**
     * The clue text of the part that failed validation.
     */
    val clueText: String

    /**
     * Human-readable description of the failure.
     */
    val message: String

    /**
     * The part's [clueText] cannot be converted directly into yield while acting as fodder.
     */
    data class InvalidClueTextAsFodder(
        override val clueText: String,
        val cause: YieldValidationError,
    ) : CluePartValidationError {
        override val message: String
            get() = "The given clue text (\"$clueText\") cannot be used directly as fodder: $cause"
    }

    /**
     * A parent part has a child of a type it does not allow.
     */
    data class DisallowedChild(
        override val clueText: String,
        val child: CrypticCluePart,
    ) : CluePartValidationError {
        override val message: String
            get() = "The part with clue text \"$clueText\" does not allow the child $child."
    }

    /**
     * A parent part has the wrong number of children of some kind (e.g. no definition, or two indicators).
     */
    data class UnexpectedChildCount(
        override val clueText: String,
        val childDescription: String,
        val allowedCounts: IntRange,
        val actualCount: Int,
    ) : CluePartValidationError {
        override val message: String
            get() =
                "The part with clue text \"$clueText\" must have ${describe(allowedCounts)} $childDescription " +
                    "child(ren), but has $actualCount."

        private fun describe(range: IntRange): String =
            when {
                range.first == range.last -> "exactly ${range.first}"
                range.last == Int.MAX_VALUE -> "at least ${range.first}"
                else -> "between ${range.first} and ${range.last}"
            }
    }

    /**
     * Two children of a parent part that must yield the same letters (e.g. a definition and its wordplay) do not.
     */
    data class YieldMismatch(
        override val clueText: String,
        val firstYield: String,
        val secondYield: String,
    ) : CluePartValidationError {
        override val message: String
            get() =
                "The part with clue text \"$clueText\" has children whose yields must match, but got " +
                    "\"$firstYield\" and \"$secondYield\"."
    }
}
