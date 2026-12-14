package ru.chess.model;

public record Move(Position from, Position to, PieceType promotion) {
