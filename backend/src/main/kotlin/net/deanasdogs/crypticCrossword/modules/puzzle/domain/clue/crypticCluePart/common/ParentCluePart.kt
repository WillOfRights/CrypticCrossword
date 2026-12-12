package net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.common

import arrow.core.EitherNel
import arrow.core.left
import arrow.core.nel
import arrow.core.right
import arrow.core.toNonEmptyListOrNull
import net.deanasdogs.crypticCrossword.modules.puzzle.domain.clue.crypticCluePart.CrypticCluePart

/**
 * A clue part that consists of multiple children parts. This superclass contains shared logic for validation and
 * manipulating child clue parts.
 */
interface ParentCluePart {
    /**
     * The child clue parts of this parent part.
     */
    val children: List<CrypticCluePart>

    /**
     * For parent list parts, clue text is the combined child clue text (by default).
     */
    val defaultClueText get() = children.joinToString(separator = "") { it.clueText }

    /**
     * Validate that all child clue parts match the allowed predicate, reporting every child that does not.
     */
    fun validateChildClueParts(
        allowedChildrenPredicate: (CrypticCluePart) -> Boolean,
    ): EitherNel<CluePartValidationError, Unit> =
        children
            .filterNot(allowedChildrenPredicate)
            .map { CluePartValidationError.DisallowedChild(defaultClueText, it) }
            .toNonEmptyListOrNull()
            ?.left()
            ?: Unit.right()

    /**
     * Validate that the number of children matching [predicate] is within [allowedCounts]. [childDescription] names
     * the matched children in the error message.
     */
    fun validateChildCount(
        childDescription: String,
        allowedCounts: IntRange,
        predicate: (CrypticCluePart) -> Boolean,
    ): EitherNel<CluePartValidationError, Unit> {
        val count = children.count(predicate)
        return if (count in allowedCounts) {
            Unit.right()
        } else {
            CluePartValidationError
                .UnexpectedChildCount(defaultClueText, childDescription, allowedCounts, count)
                .nel()
                .left()
        }
    }

    /**
     * Validate that two yieldable children yield the same letters. Passes if either is null, since a missing child is
     * already reported by [validateChildCount].
     */
    fun validateYieldsMatch(
        first: YieldableCluePart?,
        second: YieldableCluePart?,
    ): EitherNel<CluePartValidationError, Unit> =
        if (first == null || second == null || first.yield == second.yield) {
            Unit.right()
        } else {
            CluePartValidationError.YieldMismatch(defaultClueText, first.yield, second.yield).nel().left()
        }

    companion object {
        /**
         * Return the child that matches the given reified type and predicate, or null unless exactly one does. Never
         * throws, so is safe for deriving values from unvalidated data; pair it with [validateChildCount] to report
         * the missing or duplicated child.
         */
        inline fun <reified T : CrypticCluePart> getOnlyChild(
            children: List<CrypticCluePart>,
            predicate: (CrypticCluePart) -> Boolean,
        ): T? =
            children
                .filterIsInstance<T>()
                .singleOrNull { predicate(it) }

        /**
         * Return the first child that matches the given reified type and predicate, or null if none do. Does not
         * check that at most one matches; use [validateChildCount] for that.
         */
        inline fun <reified T : CrypticCluePart> getOptionalChild(
            children: List<CrypticCluePart>,
            predicate: (CrypticCluePart) -> Boolean,
        ): T? =
            children
                .filterIsInstance<T>()
                .firstOrNull { predicate(it) }
    }
}
