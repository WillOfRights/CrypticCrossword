package net.deanasdogs.crypticCrossword.modules.puzzle.api

import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError

/**
 * A reason a stored clue could not be parsed by [ClueParser].
 */
sealed interface ClueParseError {
    /**
     * Human-readable description of the failure.
     */
    val message: String

    /**
     * The clue JSON was not well-formed, or did not match the shape of any known clue part.
     */
    data class MalformedJson(
        val cause: String,
    ) : ClueParseError {
        override val message: String
            get() = "Clue JSON could not be decoded: $cause"
    }

    /**
     * A clue part decoded successfully but failed validation. All [CluePartValidationError]s are mapped to this and
     * accumulated, although for now we only use the message.
     */
    data class InvalidPart(
        val error: CluePartValidationError,
    ) : ClueParseError {
        override val message: String
            get() = error.message
    }

    /**
     * The clue text derived by joining the clue parts differs from the stored clue text.
     */
    data class ClueTextMismatch(
        val expected: String,
        val derived: String,
    ) : ClueParseError {
        override val message: String
            get() = "Clue parts join to \"$derived\" but the stored clue text is \"$expected\""
    }

    /**
     * The answer yielded by the clue parts differs from the stored answer.
     */
    data class AnswerMismatch(
        val expected: String,
        val derived: String,
    ) : ClueParseError {
        override val message: String
            get() = "Clue parts yield \"$derived\" but the stored answer is \"$expected\""
    }
}
