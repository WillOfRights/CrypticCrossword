package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import arrow.core.EitherNel
import arrow.core.flattenOrAccumulate
import arrow.core.right
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationPart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.ExplanationIndicatorType
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.explanationNode.SimpleWordplayExplanationNode
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.explanationNode.WordplayExplanationNode
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.ParentCluePart

/**
 * Wordplay formed by joining multiple wordplay parts together.
 */
@Serializable
@SerialName("crypticJuxtaposition")
data class CrypticJuxtaposition(
    override val children: List<CrypticCluePart>,
) : CrypticWordplay(),
    ParentCluePart,
    CrypticIndicable<CrypticJuxtaposition> {
    // Clue text is default clue text from joining children
    override val clueText: String get() = defaultClueText

    private val indicator: CrypticJuxtapositionIndicator?
        get() = ParentCluePart.getOptionalChild(children) { it is CrypticJuxtapositionIndicator }

    /**
     * Whether the indicator places the first wordplay part after the second, which only makes sense with exactly two.
     */
    private val isReversed: Boolean get() = indicator?.isBefore == false

    // The yield is the yield of all the child wordplays combined, or the second before the first if there is an
    // "after" indicator.
    override val yield: String
        get() {
            val wordplays = children.filterIsInstance<CrypticWordplay>()
            return (if (isReversed) wordplays.reversed() else wordplays).joinToString(separator = "") { it.yield }
        }

    override fun validateSelf(): EitherNel<CluePartValidationError, Unit> =
        listOf(
            validateChildClueParts {
                it is CrypticWordplay ||
                    it is CrypticNonIndicatorText ||
                    it is CrypticJuxtapositionIndicator
            },
            validateChildCount("juxtaposition indicator", 0..1) { it is CrypticJuxtapositionIndicator },
            if (isReversed) {
                validateChildCount("wordplay (with an \"after\" indicator)", 2..2) { it is CrypticWordplay }
            } else {
                Unit.right()
            },
        ).flattenOrAccumulate().map { }

    override fun getWordplayExplanationNode(): WordplayExplanationNode {
        return object : SimpleWordplayExplanationNode(
            clueText,
            children
                .filterIsInstance<CrypticWordplay>()
                .map { it.getWordplayExplanationNode() },
            yield,
        ) {
            // TODO(https://github.com/WillOfRights/CrypticCrossword/issues/10):
            //  If there is no indicator, we shouldn't have this require an explanation step
            override fun localConstructAsExplanationParts(
                childClueParts: List<List<CrypticClueExplanationPart>>,
                revealOwnIndicator: Boolean,
            ): List<CrypticClueExplanationPart> {
                var wordplayChildrenCount = 0
                val constructedList: MutableList<CrypticClueExplanationPart> = mutableListOf()

                for (child in children) {
                    if (child is CrypticWordplay) {
                        for (part in childClueParts[wordplayChildrenCount]) {
                            constructedList.add(part)
                        }
                        wordplayChildrenCount++
                    } else if (revealOwnIndicator && child is CrypticIndicator<*>) {
                        constructedList.add(
                            CrypticClueExplanationPart.ExplanationIndicatorPart(
                                child.clueText,
                                ExplanationIndicatorType.JUXTAPOSITION,
                            ),
                        )
                    } else {
                        constructedList.add(CrypticClueExplanationPart.ExplanationIgnoredPart(child.clueText))
                    }
                }

                return constructedList
            }
        }
    }
}

/**
 * Indicator for a cryptic juxtaposition.
 */
@Serializable
@SerialName("crypticJuxtapositionIndicator")
data class CrypticJuxtapositionIndicator(
    override val clueText: String,
    val isBefore: Boolean = true,
) : CrypticIndicator<CrypticJuxtaposition>()
