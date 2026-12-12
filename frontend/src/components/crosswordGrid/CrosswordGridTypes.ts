enum ClueDirection {
    ACROSS,
    DOWN,
}

enum SquareType {
    /**
     * A blocked off square.
     */
    BLOCK,
    /**
     * A fillable square.
     */
    FILLABLE,
    /**
     * A square that has been verified to be correct.
     */
    VERIFIED,
    /**
     * A square in a clue that has been verified to be incorrect. Still fillable - the solver has to
     * be able to correct it.
     */
    VERIFIED_INCORRECT,
}

/**
 * A letter square as it is stored, holding the letter itself and any clue number, with nothing
 * about how it has been solved. Solve information reaches a square only by being combined in to
 * make a `LetterSquare`.
 */
type LetterSquareContent = {
    fill: String;
    number?: number;
};

/**
 * Type representing a square in a puzzle as it is stored, with no solve information.
 */
type PuzzleSquareContent = LetterSquareContent | SquareType.BLOCK;

/**
 * A letter square nothing is yet known about, which may be freely edited.
 */
type FillableSquare = LetterSquareContent & {
    squareType: SquareType.FILLABLE;
};

/**
 * A letter square in a clue verified incorrect, which may still be edited.
 */
type VerifiedIncorrectSquare = LetterSquareContent & {
    squareType: SquareType.VERIFIED_INCORRECT;
};

/**
 * A letter square verified correct, whose fill is fixed.
 */
type VerifiedSquare = LetterSquareContent & {
    squareType: SquareType.VERIFIED;
};

/**
 * A letter square whose fill may still be edited, as opposed to one verified correct. Solving works
 * from this type, so a square that cannot be edited has to be narrowed away before one is reached.
 */
type EditableSquare = FillableSquare | VerifiedIncorrectSquare;

/**
 * Type representing a letter square combined with how the clues it belongs to have been solved.
 */
type LetterSquare = EditableSquare | VerifiedSquare;

/**
 * The type a letter square takes once combined with how its clues have been solved.
 */
type LetterSquareType = LetterSquare['squareType'];

/**
 * Type representing a square in a puzzle, not including information on user interactions.
 */
type PuzzleSquare = LetterSquare | SquareType.BLOCK;

/**
 * A letter square that only corresponds to an across clue.
 */
type AcrossLetterSquareWithClue = LetterSquare & {
    acrossClueNumber: number;
    downClueNumber: undefined;
};

/**
 * A letter square that only corresponds to a down clue.
 */
type DownLetterSquareWithClue = LetterSquare & {
    acrossClueNumber: undefined;
    downClueNumber: number;
};

/**
 * A letter square that has both across and down clues.
 */
type LetterSquareWithBothClues = LetterSquare & {
    acrossClueNumber: number;
    downClueNumber: number;
};

/**
 * Type representing a letter square as well as the clues that the individual square is part of.
 */
type LetterSquareWithClues = AcrossLetterSquareWithClue | DownLetterSquareWithClue | LetterSquareWithBothClues;

/**
 * Type representing any square as well as it's clue information.
 */
type PuzzleSquareWithClues = LetterSquareWithClues | SquareType.BLOCK;

/**
 * Type representing a letter square with it's clue and index information, useful for when we are
 * mapping the clue to it's associated letter squares.
 */
type LetterSquareWithCluesAndIdxes = LetterSquareWithClues & {
    rowIdx: number;
    colIdx: number;
};

/**
 * For all squares, indicates the different highlight states that can occur.
 */
enum HighlightType {
    /**
     * An unhighlighted square
     */
    UNHIGHLIGHTED,
    /**
     * A square that is part of the focused clue, but not the current keyboard focus
     */
    CLUE_HIGHLIGHTED,
    /**
     * The currently focused square
     */
    FOCUSED_SQUARE,
}

/**
 * Type representing a puzzle square as well as information about whether it is highlighted.
 */
type PuzzleSquareWithHighlight =
    | SquareType.BLOCK
    | (LetterSquare & {
          highlightType?: HighlightType;
      });

/**
 * A border framing the squares corresponding to a clue that is answered incorrectly. Since incorrectness refers to
 * the whole clue, it is possible that an individual letter in these squares is still answered correctly.
 */
type ClueBorder = {
    direction: ClueDirection;
    startRowIdx: number;
    startColIdx: number;
    length: number;
};

export {
    ClueDirection,
    SquareType,
    LetterSquareContent,
    PuzzleSquareContent,
    EditableSquare,
    LetterSquare,
    LetterSquareType,
    PuzzleSquare,
    PuzzleSquareWithClues,
    LetterSquareWithClues,
    LetterSquareWithCluesAndIdxes,
    HighlightType,
    PuzzleSquareWithHighlight,
    ClueBorder,
};
