package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import arrow.core.EitherNel
import arrow.core.flattenOrAccumulate
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanation
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.ParentCluePart
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueStructure.CrypticClueStructure
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueStructure.CrypticClueStructurePart

/**
 * A double definition cryptic crossword clue.
 */
@Serializable
@SerialName("doubleDefinition")
data class CrypticDoubleDefinition(
    override val children: List<CrypticCluePart>,
) : BaseCrypticCluePart(),
    ParentCluePart {
    // Clue text is default clue text from joining children
    override val clueText: String get() = defaultClueText

    /**
     * Primary definition of this double definition, or null if there is not exactly one (reported by [validateSelf]).
     */
    private val primaryDefinition: CrypticDefinition?
        get() = ParentCluePart.getOnlyChild(children) { it is CrypticDefinition && it.isPrimaryDefinition }

    /**
     * Secondary definition of this double definition, or null if there is not exactly one (reported by
     * [validateSelf]).
     */
    private val secondaryDefinition: CrypticDefinition?
        get() = ParentCluePart.getOnlyChild(children) { it is CrypticDefinition && !it.isPrimaryDefinition }

    /**
     * Optional link word(s) between definition and wordplay.
     */
    private val linkWord: CrypticLinkWord?
        get() = ParentCluePart.getOptionalChild(children) { it is CrypticLinkWord }

    override val yield: String get() = primaryDefinition?.yield.orEmpty()

    override fun validateSelf(): EitherNel<CluePartValidationError, Unit> =
        listOf(
            validateChildClueParts {
                it is CrypticDefinition ||
                    it is CrypticNonIndicatorText ||
                    it is CrypticLinkWord
            },
            validateChildCount("primary definition", 1..1) { it is CrypticDefinition && it.isPrimaryDefinition },
            validateChildCount("secondary definition", 1..1) { it is CrypticDefinition && !it.isPrimaryDefinition },
            validateChildCount("link word", 0..1) { it is CrypticLinkWord },
            validateYieldsMatch(primaryDefinition, secondaryDefinition),
        ).flattenOrAccumulate().map { }

    override fun getCrypticClueStructure(): CrypticClueStructure {
        val primaryDefinitionStep =
            CrypticClueStructurePart.DefinitionStep(
                children.map {
                    if (it is CrypticDefinition && it.isPrimaryDefinition) {
                        it
                    } else {
                        IgnoredCluePart(it)
                    }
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

        val secondaryDefinitionStep =
            CrypticClueStructurePart.DefinitionStep(
                children.map {
                    if (it is CrypticDefinition && !it.isPrimaryDefinition) {
                        it
                    } else {
                        IgnoredCluePart(it)
                    }
                },
            )

        return CrypticClueStructure(
            listOfNotNull(
                primaryDefinitionStep,
                linkWordStep,
                secondaryDefinitionStep,
            ),
        )
    }

    override fun getExplanation(): CrypticClueExplanation =
        CrypticClueExplanation(
            clueText,
            listOf(BaseCrypticCluePart.getFinalExplanationStep(clueText, children)),
            yield,
        )
}
