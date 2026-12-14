package ru.chess;

import org.junit.jupiter.api.Test;
import ru.chess.game.GameEngine;
import ru.chess.model.*;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {
    @Test
    void pawnHasOneAndTwoSquareOpeningMoves() {
        GameEngine game = new GameEngine();
        assertEquals(2, game.getLegalMoves(new Position(6,4)).size());
    }
}
