package ru.chess.model;

/** Координаты клетки: row и col находятся в диапазоне от 0 до 7. */
public record Position(int row, int col) {
    public Position {
