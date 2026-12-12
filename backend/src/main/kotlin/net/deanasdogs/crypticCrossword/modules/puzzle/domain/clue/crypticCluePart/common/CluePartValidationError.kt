package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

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
}
