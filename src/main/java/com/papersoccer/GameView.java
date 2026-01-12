package com.papersoccer;

public record GameView(
        int rows,
        int cols,
        int goalStart,
        int goalEnd,
        int ballRow,
        int ballCol,
        Player currentPlayer
) {
    public int goalCenterColumn() {
        return (goalStart + goalEnd) / 2;
    }
}
