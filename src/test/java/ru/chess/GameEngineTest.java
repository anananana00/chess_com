package ru.chess;

import org.junit.jupiter.api.Test;
import ru.chess.game.GameEngine;
import ru.chess.model.*;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {
    @Test
    void startsWithWhiteToMoveAndThirtyTwoPieces() {
        GameEngine game = new GameEngine();
        assertEquals(Color.WHITE, game.getTurn());
        int count = 0;
        for (int r=0;r<8;r++) for (int c=0;c<8;c++)
            if (game.getBoard().getPiece(new Position(r,c)) != null) count++;
        assertEquals(32, count);
    }

    @Test
    void acceptsLegalPawnMoveAndChangesTurn() {
        GameEngine game = new GameEngine();
        assertTrue(game.makeMove(new Move(new Position(6,4), new Position(4,4))));
        assertEquals(Color.BLACK, game.getTurn());
        assertNull(game.getBoard().getPiece(new Position(6,4)));
        assertNotNull(game.getBoard().getPiece(new Position(4,4)));
    }

    @Test
    void rejectsMoveOfOpponentsPiece() {
        GameEngine game = new GameEngine();
        assertFalse(game.makeMove(new Move(new Position(1,4), new Position(3,4))));
    }
}
