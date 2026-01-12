package com.papersoccer;

public record MoveResult(
        Direction direction,
        int row,
        int col,
        Player nextPlayer,
        GameStatus status,
        boolean keepsTurn
) {
}
