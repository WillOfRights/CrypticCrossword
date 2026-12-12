package net.deanasdogs.crypticCrossword.modules.puzzle.domain

import arrow.core.Either
import arrow.core.EitherNel
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.zipOrAccumulate
import arrow.core.toEitherNel
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import net.deanasdogs.crypticCrossword.modules.puzzle.api.ClueParseError
import net.deanasdogs.crypticCrossword.modules.puzzle.api.ClueParser
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.CrypticClue
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.BaseCrypticCluePart

/**
 * Default implementation of clue parser. Parses clue from db into `CrypticClue` model.
 */
class ClueParserImpl : ClueParser {
    override fun parseCrypticClue(
        clueText: String,
        answer: String,
        baseCrypticClueJson: String,
    ): EitherNel<ClueParseError, CrypticClue> =
        either {
            // 1. The JSON decodes into the clue part tree.
            val baseCrypticCluePart = decode(baseCrypticClueJson).toEitherNel().bind()

            // 2. Every part in the tree is valid (errors accumulated across the whole tree).
            baseCrypticCluePart
                .validate()
                .mapLeft { errors -> errors.map(ClueParseError::InvalidPart) }
                .bind()

            // 3. The valid tree matches the stored clue text and answer.
            zipOrAccumulate(
                {
                    ensure(baseCrypticCluePart.clueText == clueText) {
                        ClueParseError.ClueTextMismatch(expected = clueText, derived = baseCrypticCluePart.clueText)
                    }
                },
                {
                    ensure(baseCrypticCluePart.yield == answer) {
                        ClueParseError.AnswerMismatch(expected = answer, derived = baseCrypticCluePart.yield)
                    }
                },
            ) { _, _ -> CrypticClue(clueText, answer, baseCrypticCluePart) }
        }

    /**
     * Decode the clue part tree. Parts never throw during construction (invariants belong in `validateSelf()`), so the
     * only expected failure is a [SerializationException] from malformed JSON. Anything else is a bug and propagates.
     */
    private fun decode(baseCrypticClueJson: String): Either<ClueParseError, BaseCrypticCluePart> =
        Either
            .catchOrThrow<SerializationException, BaseCrypticCluePart> {
                Json.decodeFromString<BaseCrypticCluePart>(baseCrypticClueJson)
            }.mapLeft { ClueParseError.MalformedJson(it.message.orEmpty()) }
}
