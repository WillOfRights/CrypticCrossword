package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import arrow.core.EitherNel
import arrow.core.getOrElse
import arrow.core.nel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationPart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationStep
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.explanationNode.WordplayExplanationNode
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.YieldUtils

/**
 * A word that is used as fodder in a cryptic clue. The [yield] is derived from the [clueText] (its uppercase form), so
 * the [clueText] must be only letters; [CrypticNonIndicatorText] should be used for punctuation or other ignored text
 * adjacent to fodder.
 */
@Serializable
@SerialName("crypticFodder")
data class CrypticFodder(
    override val clueText: String,
) : CrypticWordplay() {
    // Construct yield from [clueText] or default to empty if it is not in the domain, with [validateSelf] returning
    // the error.
    @Transient
    private val errorOrYield = YieldUtils.mapFodderToCanonicalYield(clueText)
    override val yield get() = errorOrYield.getOrElse { "" }

    override fun validateSelf(): EitherNel<CluePartValidationError, Unit> =
        errorOrYield
            .mapLeft { CluePartValidationError.InvalidClueTextAsFodder(clueText, it).nel() }
            .map { }

    override fun getWordplayExplanationNode(): WordplayExplanationNode =
        object : WordplayExplanationNode() {
            override fun process(
                addExplanationStep: (CrypticClueExplanationStep) -> Unit,
                constructAsExplanationParts: (List<CrypticClueExplanationPart>) -> List<CrypticClueExplanationPart>,
            ) {
                // Fodder is self-explanatory, so it needs no explanation step of its own.
            }

            override fun getAsIgnoredPart(): CrypticClueExplanationPart.ExplanationIgnoredPart =
                CrypticClueExplanationPart.ExplanationIgnoredPart(clueText)

            override fun getAsYieldedPart(): CrypticClueExplanationPart.ExplanationYieldedPart =
                CrypticClueExplanationPart.ExplanationYieldedPart(yield)

            override fun getAsFinalRevealedParts(): List<CrypticClueExplanationPart> =
                listOf(CrypticClueExplanationPart.ExplanationFodderPart(clueText))

            override fun getAsPartsConsideredYielded(): List<CrypticClueExplanationPart> =
                listOf(CrypticClueExplanationPart.ExplanationFodderPart(clueText))
        }
}
