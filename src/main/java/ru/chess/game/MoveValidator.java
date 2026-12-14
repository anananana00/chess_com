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
    private static final int[][] KNIGHT = {{-2,-1},{-2,1},{-1,-2},{-1,2},{1,-2},{1,2},{2,-1},{2,1}};
    private static final int[][] KING = {{-1,-1},{-1,0},{-1,1},{0,-1},{0,1},{1,-1},{1,0},{1,1}};
    private static final int[][] BISHOP = {{-1,-1},{-1,1},{1,-1},{1,1}};
    private static final int[][] ROOK = {{-1,0},{1,0},{0,-1},{0,1}};

    public List<Move> legalMoves(Board board, Position from, Color turn,
                                 boolean whiteKingMoved, boolean blackKingMoved,
                                 boolean whiteQueenRookMoved, boolean whiteKingRookMoved,
                                 boolean blackQueenRookMoved, boolean blackKingRookMoved,
                                 Position enPassantTarget) {
        Piece piece = board.getPiece(from);
        if (piece == null || piece.getColor() != turn) return List.of();

        List<Move> candidates = pseudoMoves(board, from, piece, enPassantTarget);
        if (piece.getType() == PieceType.KING) {
            addCastling(board, from, piece, candidates, whiteKingMoved, blackKingMoved,
                    whiteQueenRookMoved, whiteKingRookMoved, blackQueenRookMoved, blackKingRookMoved);
        }

        List<Move> legal = new ArrayList<>();
        for (Move move : candidates) {
            Board simulated = board.copy();
            applyBasic(simulated, move, enPassantTarget);
            if (!isInCheck(simulated, turn)) legal.add(move);
        }
        return legal;
    }

    public List<Move> pseudoMoves(Board board, Position from, Piece piece, Position enPassantTarget) {
        List<Move> moves = new ArrayList<>();
        int r = from.row(), c = from.col();
        switch (piece.getType()) {
            case PAWN -> pawnMoves(board, from, piece, moves, enPassantTarget);
            case KNIGHT -> leapMoves(board, from, piece, moves, KNIGHT);
            case KING -> leapMoves(board, from, piece, moves, KING);
            case BISHOP -> slideMoves(board, from, piece, moves, BISHOP);
            case ROOK -> slideMoves(board, from, piece, moves, ROOK);
            case QUEEN -> {
                slideMoves(board, from, piece, moves, BISHOP);
                slideMoves(board, from, piece, moves, ROOK);
            }
        }
        return moves;
    }

    private void pawnMoves(Board b, Position from, Piece p, List<Move> out, Position ep) {
        int dir = p.getColor().pawnDirection();
        int next = from.row() + dir, col = from.col();
        if (inside(next, col) && b.getPiece(new Position(next, col)) == null) {
            addPawnMove(from, new Position(next, col), p, out);
            int start = p.getColor() == Color.WHITE ? 6 : 1;
            int twice = from.row() + 2 * dir;
            if (from.row() == start && b.getPiece(new Position(twice, col)) == null)
                out.add(new Move(from, new Position(twice, col)));
        }
        for (int dc : new int[]{-1, 1}) {
            int nc = col + dc;
            if (!inside(next, nc)) continue;
            Position to = new Position(next, nc);
            Piece target = b.getPiece(to);
            if (target != null && target.getColor() != p.getColor()) addPawnMove(from, to, p, out);
            else if (ep != null && ep.equals(to)) out.add(new Move(from, to));
        }
    }

    private void addPawnMove(Position from, Position to, Piece p, List<Move> out) {
        if (to.row() == 0 || to.row() == 7) {
            for (PieceType type : new PieceType[]{PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT})
                out.add(new Move(from, to, type));
        } else out.add(new Move(from, to));
    }

    private void leapMoves(Board b, Position from, Piece p, List<Move> out, int[][] offsets) {
        for (int[] d : offsets) {
            int r = from.row() + d[0], c = from.col() + d[1];
            if (!inside(r,c)) continue;
            Piece target = b.getPiece(new Position(r,c));
            if (target == null || target.getColor() != p.getColor())
                out.add(new Move(from, new Position(r,c)));
        }
    }

    private void slideMoves(Board b, Position from, Piece p, List<Move> out, int[][] directions) {
        for (int[] d : directions) {
            int r = from.row() + d[0], c = from.col() + d[1];
            while (inside(r,c)) {
                Position to = new Position(r,c);
                Piece target = b.getPiece(to);
                if (target == null) out.add(new Move(from,to));
                else {
                    if (target.getColor() != p.getColor()) out.add(new Move(from,to));
                    break;
                }
                r += d[0]; c += d[1];
            }
        }
    }

    private void addCastling(Board b, Position from, Piece king, List<Move> out,
                             boolean wkm, boolean bkm, boolean wqr, boolean wkr, boolean bqr, boolean bkr) {
        boolean white = king.getColor() == Color.WHITE;
        int row = white ? 7 : 0;
        if (from.row() != row || from.col() != 4 || (white ? wkm : bkm) || isInCheck(b, king.getColor())) return;
        boolean leftMoved = white ? wqr : bqr, rightMoved = white ? wkr : bkr;
        Color enemy = king.getColor().opposite();
        if (!rightMoved && b.getPiece(new Position(row,7)) instanceof Rook
                && b.getPiece(new Position(row,7)).getColor() == king.getColor()
                && b.getPiece(new Position(row,5)) == null && b.getPiece(new Position(row,6)) == null
                && !isSquareAttacked(b,new Position(row,5),enemy) && !isSquareAttacked(b,new Position(row,6),enemy))
            out.add(new Move(from,new Position(row,6)));
        if (!leftMoved && b.getPiece(new Position(row,0)) instanceof Rook
                && b.getPiece(new Position(row,0)).getColor() == king.getColor()
                && b.getPiece(new Position(row,1)) == null && b.getPiece(new Position(row,2)) == null
                && b.getPiece(new Position(row,3)) == null
                && !isSquareAttacked(b,new Position(row,3),enemy) && !isSquareAttacked(b,new Position(row,2),enemy))
            out.add(new Move(from,new Position(row,2)));
    }

    public boolean isInCheck(Board board, Color color) {
        return isSquareAttacked(board, board.findKing(color), color.opposite());
    }

    public boolean isSquareAttacked(Board board, Position square, Color byColor) {
        for (int r=0;r<8;r++) for (int c=0;c<8;c++) {
            Position from = new Position(r,c);
            Piece p = board.getPiece(from);
            if (p == null || p.getColor() != byColor) continue;
            if (p.getType() == PieceType.PAWN) {
                int rr = r + p.getColor().pawnDirection(), dc = Math.abs(c-square.col());
                if (rr == square.row() && dc == 1) return true;
            } else {
                List<Move> attacks = pseudoMovesForAttack(board, from, p);
                if (attacks.stream().anyMatch(m -> m.to().equals(square))) return true;
            }
        }
        return false;
    }

    private List<Move> pseudoMovesForAttack(Board b, Position from, Piece p) {
        List<Move> result = new ArrayList<>();
        if (p.getType() == PieceType.KING) leapMoves(b,from,p,result,KING);
        else if (p.getType() == PieceType.KNIGHT) leapMoves(b,from,p,result,KNIGHT);
        else if (p.getType() == PieceType.BISHOP) slideMoves(b,from,p,result,BISHOP);
        else if (p.getType() == PieceType.ROOK) slideMoves(b,from,p,result,ROOK);
        else if (p.getType() == PieceType.QUEEN) {
            slideMoves(b,from,p,result,BISHOP); slideMoves(b,from,p,result,ROOK);
        }
        return result;
    }

    public void applyBasic(Board board, Move move, Position enPassantTarget) {
        Piece moving = board.getPiece(move.from());
        Piece captured = board.getPiece(move.to());
        board.setPiece(move.from(), null);
        // Взятие на проходе снимает пешку с соседней клетки, а не с клетки назначения.
        if (moving.getType() == PieceType.PAWN && enPassantTarget != null
                && move.to().equals(enPassantTarget) && captured == null) {
            board.setPiece(new Position(move.to().row() - moving.getColor().pawnDirection(), move.to().col()), null);
        }
        if (moving.getType() == PieceType.KING && Math.abs(move.to().col()-move.from().col()) == 2) {
            int rookFrom = move.to().col() == 6 ? 7 : 0;
            int rookTo = move.to().col() == 6 ? 5 : 3;
            Piece rook = board.getPiece(new Position(move.from().row(),rookFrom));
            board.setPiece(new Position(move.from().row(),rookFrom),null);
            board.setPiece(new Position(move.from().row(),rookTo),rook);
        }
        if (move.promotion() != null) {
            moving = switch (move.promotion()) {
                case QUEEN -> new Queen(moving.getColor());
                case ROOK -> new Rook(moving.getColor());
                case BISHOP -> new Bishop(moving.getColor());
                case KNIGHT -> new Knight(moving.getColor());
                default -> moving;
            };
        }
        board.setPiece(move.to(), moving);
    }

    private boolean inside(int r,int c) { return r>=0 && r<8 && c>=0 && c<8; }
}
