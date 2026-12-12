package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart

import arrow.core.Either
import arrow.core.EitherNel
import arrow.core.flattenOrAccumulate
import arrow.core.right
import kotlinx.serialization.Serializable
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.CluePartValidationError
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common.ParentCluePart

/**
 * Base class for part of a cryptic clue.
 */
@Serializable
sealed class CrypticCluePart {
    /**
     * The clue text as written by this part of a cryptic clue.
     */
    abstract val clueText: String

    /**
     * Validate only this part's own invariants, ignoring any children. Override this (rather than throwing from
     * `init`) so that failures are returned as values and accumulated across the whole tree by [validate].
     */
    protected open fun validateSelf(): EitherNel<CluePartValidationError, Unit> = Unit.right()

    /**
     * Validate this part and, recursively, all of its children, accumulating every error in tree order (this part's
     * own errors first, then each child's depth-first) rather than stopping at the first failure.
     */
    fun validate(): EitherNel<CluePartValidationError, Unit> {
        val children = (this as? ParentCluePart)?.children.orEmpty()
        return Either.zipOrAccumulate(
            validateSelf(),
            children.map { it.validate() }.flattenOrAccumulate(),
        ) { _, _ -> }
    }
}
