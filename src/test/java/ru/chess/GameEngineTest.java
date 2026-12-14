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
