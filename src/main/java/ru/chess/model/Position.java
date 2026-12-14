package ru.chess.model;

/** Координаты клетки: row и col находятся в диапазоне от 0 до 7. */
public record Position(int row, int col) {
    public Position {
        if (row < 0 || row > 7 || col < 0 || col > 7) {
            throw new IllegalArgumentException("Координаты должны быть в диапазоне 0..7");
        }
    }
}
