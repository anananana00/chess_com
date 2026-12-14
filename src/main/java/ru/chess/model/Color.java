package ru.chess.model;

public enum Color {
    WHITE, BLACK;

    public Color opposite() {
        return this == WHITE ? BLACK : WHITE;
    }

    /** Направление движения пешки по строкам массива доски. */
    public int pawnDirection() {
        return this == WHITE ? -1 : 1;
    }
}
