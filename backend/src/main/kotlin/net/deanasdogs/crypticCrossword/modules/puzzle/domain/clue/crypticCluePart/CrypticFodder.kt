package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationPart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationStep
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.explanationNode.WordplayExplanationNode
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
    override val yield: String,
) : CrypticWordplay() {
    init {
        // TODO: FIX
        var validatedYield = YieldUtils.validateYieldMatchesCanonicalForm(yield, clueText)
        require(validatedYield.isRight()) {
            "The yield did not match the canonical form of the clue text: $validatedYield"
        }
    }

    override fun getWordplayExplanationNode(): WordplayExplanationNode =
        object : WordplayExplanationNode() {
            override fun process(
                addExplanationStep: (CrypticClueExplanationStep) -> Unit,
                constructAsExplanationParts: (List<CrypticClueExplanationPart>) -> List<CrypticClueExplanationPart>,
            ) {}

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
