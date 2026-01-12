package com.papersoccer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class PaperSoccerGame {

    private final int rows;
    private final int cols;
    private final int goalStart;
    private final int goalEnd;
    private final boolean[][] visited;
    private final boolean[][][] usedEdges;

    private int ballRow;
    private int ballCol;
    private Player currentPlayer = Player.PLAYER_ONE;
    private GameStatus status = GameStatus.ONGOING;

    public PaperSoccerGame(int rows, int cols, int goalStart, int goalEnd) {
        if (rows < 3 || cols < 3) {
            throw new IllegalArgumentException("Board must be at least 3x3");
        }
        if (goalStart < 1 || goalEnd >= cols - 1 || goalStart > goalEnd) {
            throw new IllegalArgumentException("Goal range must stay inside top/bottom borders");
        }
        this.rows = rows;
        this.cols = cols;
        this.goalStart = goalStart;
        this.goalEnd = goalEnd;
        this.visited = new boolean[rows][cols];
        this.usedEdges = new boolean[rows][cols][Direction.values().length];
        this.ballRow = rows / 2;
        this.ballCol = cols / 2;
        this.visited[ballRow][ballCol] = true;
    }

    public PaperSoccerGame() {
        this(13, 9, 3, 5);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public GameStatus getStatus() {
        return status;
    }

    public int getBallRow() {
        return ballRow;
    }

    public int getBallCol() {
        return ballCol;
    }

    public List<Direction> getAvailableMoves() {
        if (status != GameStatus.ONGOING) {
            return Collections.emptyList();
        }
        List<Direction> moves = new ArrayList<>();
        for (Direction direction : Direction.values()) {
            int nextRow = ballRow + direction.deltaRow();
            int nextCol = ballCol + direction.deltaCol();
            if (isInside(nextRow, nextCol) && !usedEdges[ballRow][ballCol][direction.ordinal()]) {
                moves.add(direction);
            }
        }
        return moves;
    }

    public MoveResult play(Direction direction) {
        Objects.requireNonNull(direction, "direction");
        if (status != GameStatus.ONGOING) {
            throw new IllegalStateException("Game is already finished");
        }
        if (!getAvailableMoves().contains(direction)) {
            throw new IllegalArgumentException("Direction " + direction + " is not available");
        }

        int nextRow = ballRow + direction.deltaRow();
        int nextCol = ballCol + direction.deltaCol();

        markEdge(ballRow, ballCol, direction);

        boolean destinationVisited = visited[nextRow][nextCol];
        visited[nextRow][nextCol] = true;

        ballRow = nextRow;
        ballCol = nextCol;

        status = evaluateStatus();

        boolean keepsTurn = destinationVisited;
        Player nextPlayer = keepsTurn ? currentPlayer : currentPlayer.opponent();

        if (status == GameStatus.ONGOING && getAvailableMoves().isEmpty()) {
            status = GameStatus.DRAW;
        }

        currentPlayer = status == GameStatus.ONGOING ? nextPlayer : currentPlayer;

        return new MoveResult(direction, ballRow, ballCol, currentPlayer, status, keepsTurn);
    }

    private void markEdge(int fromRow, int fromCol, Direction direction) {
        usedEdges[fromRow][fromCol][direction.ordinal()] = true;
        int toRow = fromRow + direction.deltaRow();
        int toCol = fromCol + direction.deltaCol();
        usedEdges[toRow][toCol][direction.opposite().ordinal()] = true;
    }

    private GameStatus evaluateStatus() {
        if (ballRow == 0 && ballCol >= goalStart && ballCol <= goalEnd) {
            return GameStatus.PLAYER_TWO_WIN;
        }
        if (ballRow == rows - 1 && ballCol >= goalStart && ballCol <= goalEnd) {
            return GameStatus.PLAYER_ONE_WIN;
        }
        return GameStatus.ONGOING;
    }

    private boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public GameView view() {
        return new GameView(rows, cols, goalStart, goalEnd, ballRow, ballCol, currentPlayer);
    }
}
