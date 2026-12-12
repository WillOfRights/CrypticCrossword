package net.deanasdogs.crypticCrossword.modules.puzzle.api

import arrow.core.EitherNel
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.CrypticClue

/**
 * Abstract interface to convert clues to `CrypticClue` model.
 */
interface ClueParser {
    /**
     * Parse a stored clue into a [CrypticClue], or every [ClueParseError] found while parsing it.
     */
    fun parseCrypticClue(
        clueText: String,
        answer: String,
        baseCrypticClueJson: String,
    ): EitherNel<ClueParseError, CrypticClue>
}
