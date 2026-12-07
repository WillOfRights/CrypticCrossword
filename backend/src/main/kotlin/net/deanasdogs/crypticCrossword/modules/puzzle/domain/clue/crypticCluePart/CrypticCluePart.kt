package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import kotlinx.serialization.Serializable

/**
 * Base class for part of a cryptic clue.
 */
@Serializable
sealed class CrypticCluePart {
    /**
     * The clue text as written by this part of a cryptic clue.
     */
    abstract val clueText: String
}
