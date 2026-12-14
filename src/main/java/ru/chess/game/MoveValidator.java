package ru.chess.game;

import ru.chess.model.*;
import ru.chess.pieces.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Проверяет правила перемещения. После генерации псевдолегальных ходов
 * каждый ход проверяется симуляцией: собственный король не должен остаться под шахом.
 */
public class MoveValidator {
