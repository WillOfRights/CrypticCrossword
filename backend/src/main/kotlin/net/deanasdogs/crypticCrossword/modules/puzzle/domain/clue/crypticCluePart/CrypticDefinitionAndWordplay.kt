package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import arrow.core.EitherNel
import arrow.core.flattenOrAccumulate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanation
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationPart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanationStep
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.ParentCluePart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueStructure.CrypticClueStructure
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueStructure.CrypticClueStructurePart

/**
 * A standard cryptic clue: with a definition and wordplay.
 */
@Serializable
@SerialName("definitionAndWordplay")
data class CrypticDefinitionAndWordplay(
    override val children: List<CrypticCluePart>,
) : BaseCrypticCluePart(),
    ParentCluePart {
    // Clue text is default clue text from joining children
    override val clueText: String get() = defaultClueText

    /**
     * Definition part of this clue, or null if there is not exactly one (reported by [validateSelf]).
     */
    private val definition: CrypticDefinition?
        get() = ParentCluePart.getOnlyChild(children) { it is CrypticDefinition }

    /**
     * Wordplay part of this clue, or null if there is not exactly one (reported by [validateSelf]).
     */
    private val wordplay: CrypticWordplay?
        get() = ParentCluePart.getOnlyChild(children) { it is CrypticWordplay }

    /**
     * Optional link word(s) between definition and wordplay.
     */
    private val linkWord: CrypticLinkWord?
        get() = ParentCluePart.getOptionalChild(children) { it is CrypticLinkWord }

    override val yield: String get() = definition?.yield.orEmpty()

    override fun validateSelf(): EitherNel<CluePartValidationError, Unit> =
        listOf(
            validateChildClueParts {
                it is CrypticDefinition ||
                    it is CrypticWordplay ||
                    it is CrypticNonIndicatorText ||
                    it is CrypticLinkWord
            },
            validateChildCount("definition", 1..1) { it is CrypticDefinition },
            validateChildCount("wordplay", 1..1) { it is CrypticWordplay },
            validateChildCount("link word", 0..1) { it is CrypticLinkWord },
            validateYieldsMatch(definition, wordplay),
        ).flattenOrAccumulate().map { }

    override fun getCrypticClueStructure(): CrypticClueStructure {
        val wordplayStep =
            CrypticClueStructurePart.WordplayStep(
                children.map {
                    it as? CrypticWordplay ?: IgnoredCluePart(it)
                },
            )

        val linkWordStep =
            linkWord?.let {
                CrypticClueStructurePart.DefinitionStep(
                    children.map {
                        it as? CrypticLinkWord ?: IgnoredCluePart(it)
                    },
                )
            }

        val definitionStep =
            CrypticClueStructurePart.DefinitionStep(
                children.map {
                    it as? CrypticDefinition ?: IgnoredCluePart(it)
                },
            )

        return CrypticClueStructure(
            listOfNotNull(
                wordplayStep,
                linkWordStep,
                definitionStep,
            ),
        )
    }

    override fun getExplanation(): CrypticClueExplanation {
        val explanationSteps = mutableListOf<CrypticClueExplanationStep>()
        val wordplayExplanationNode =
            checkNotNull(wordplay) { "Cannot explain an invalid clue; validate() it first." }
                .getWordplayExplanationNode()

        wordplayExplanationNode.process(
            { element: CrypticClueExplanationStep -> explanationSteps.add(element) },
            { wordplayExplanationParts: List<CrypticClueExplanationPart> ->
                children.flatMap {
                    if (it is CrypticWordplay) {
                        wordplayExplanationParts
                    } else {
                        listOf(CrypticClueExplanationPart.ExplanationIgnoredPart(it.clueText))
                    }
                }
            },
        )

        explanationSteps.add(getFinalExplanationStep(clueText, children))

        return CrypticClueExplanation(
            clueText,
            explanationSteps,
            yield,
        )
    }
}
