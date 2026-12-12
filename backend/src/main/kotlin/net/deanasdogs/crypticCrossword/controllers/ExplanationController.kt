package net.deanasdogs.crypticCrossword.controllers

import arrow.core.getOrElse
import net.deanasdogs.crypticCrossword.modules.puzzle.api.ClueParser
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticClueExplanation.CrypticClueExplanation
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class ExplanationController(
    @Autowired private val clueParser: ClueParser,
) {
    @GetMapping("/explain")
    fun explanationTest(): CrypticClueExplanation {
        val parsedClue =
            clueParser
                .parseCrypticClue(
                    "Def1 placeholder bar",
                    "FOOBAR",
                    """{"type": "definitionAndWordplay", "children":
                        |[
                            |{"type": "definition", "clueText": "Def1", "yield": "FOOBAR"},
                            |{"type": "nonIndicatorText", "clueText": " "},
                            |{"type": "crypticJuxtaposition", "children":
                                |[
                                    |{"type": "crypticSynonym", "clueText": "placeholder", "yield": "FOO" },
                                    |{"type": "nonIndicatorText", "clueText": " "},
                                    |{"type": "crypticFodder", "clueText": "bar" }
                                |]}
                        |]}
                    """.trimMargin(),
                ).getOrElse { errors -> error(errors.joinToString("; ") { it.message }) }
        return parsedClue.baseCrypticCluePart.getExplanation()
    }
}
