package ru.chess.game;

import ru.chess.model.*;
import ru.chess.pieces.Piece;

import java.util.List;

/** Управляет состоянием партии; GUI обращается к игре только через этот класс. */
public class GameEngine {
    private Board board = new Board();
    private final MoveValidator validator = new MoveValidator();
    private Color turn = Color.WHITE;
    private GameStatus status = GameStatus.ACTIVE;
    private boolean whiteKingMoved, blackKingMoved;
    private boolean whiteQueenRookMoved, whiteKingRookMoved, blackQueenRookMoved, blackKingRookMoved;
    private Position enPassantTarget;

    public Board getBoard() { return board; }
    public Color getTurn() { return turn; }
    public GameStatus getStatus() { return status; }
    public Position getEnPassantTarget() { return enPassantTarget; }

    public List<Move> getLegalMoves(Position from) {
        return validator.legalMoves(board, from, turn, whiteKingMoved, blackKingMoved,
                whiteQueenRookMoved, whiteKingRookMoved, blackQueenRookMoved, blackKingRookMoved,
                enPassantTarget);
    }

    public boolean makeMove(Move move) {
        if (status == GameStatus.WHITE_WON || status == GameStatus.BLACK_WON || status == GameStatus.DRAW)
            return false;
        if (!getLegalMoves(move.from()).contains(move)) return false;

        Piece moving = board.getPiece(move.from());
        if (moving.getType() == PieceType.KING) {
            if (turn == Color.WHITE) whiteKingMoved = true; else blackKingMoved = true;
        }
        if (moving.getType() == PieceType.ROOK) markRookMoved(move.from(), turn);
        if (move.to().equals(new Position(turn == Color.WHITE ? 0 : 7, 0))) markCapturedRook(turn.opposite(), false);
        if (move.to().equals(new Position(turn == Color.WHITE ? 0 : 7, 7))) markCapturedRook(turn.opposite(), true);

        Position oldEp = enPassantTarget;
        enPassantTarget = null;
        if (moving.getType() == PieceType.PAWN && Math.abs(move.to().row()-move.from().row()) == 2)
            enPassantTarget = new Position((move.to().row()+move.from().row())/2, move.from().col());
        validator.applyBasic(board, move, oldEp);
        turn = turn.opposite();
        updateStatus();
        return true;
    }

    private void markRookMoved(Position p, Color color) {
        if (color == Color.WHITE && p.row()==7 && p.col()==0) whiteQueenRookMoved=true;
        if (color == Color.WHITE && p.row()==7 && p.col()==7) whiteKingRookMoved=true;
        if (color == Color.BLACK && p.row()==0 && p.col()==0) blackQueenRookMoved=true;
        if (color == Color.BLACK && p.row()==0 && p.col()==7) blackKingRookMoved=true;
    }

    private void markCapturedRook(Color color, boolean kingSide) {
        if (color == Color.WHITE) { if (kingSide) whiteKingRookMoved=true; else whiteQueenRookMoved=true; }
        else { if (kingSide) blackKingRookMoved=true; else blackQueenRookMoved=true; }
    }

    private void updateStatus() {
        boolean check = validator.isInCheck(board, turn);
        boolean hasMove = false;
        for (int r=0;r<8 && !hasMove;r++) for (int c=0;c<8 && !hasMove;c++) {
            Piece p = board.getPiece(new Position(r,c));
            if (p != null && p.getColor()==turn && !getLegalMoves(new Position(r,c)).isEmpty()) hasMove=true;
        }
        if (!hasMove) {
            if (check) status = turn == Color.WHITE ? GameStatus.BLACK_WON : GameStatus.WHITE_WON;
            else status = GameStatus.DRAW;
        } else status = check ? GameStatus.CHECK : GameStatus.ACTIVE;
    }

    public void newGame() {
        board = new Board();
        turn = Color.WHITE;
        status = GameStatus.ACTIVE;
        whiteKingMoved=blackKingMoved=whiteQueenRookMoved=whiteKingRookMoved=false;
        blackQueenRookMoved=blackKingRookMoved=false;
        enPassantTarget=null;
    }
}
