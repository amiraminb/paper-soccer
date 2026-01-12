package com.papersoccer;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

public class GreedyBot implements BotStrategy {

    private final Random random;

    public GreedyBot() {
        this(new Random());
    }

    public GreedyBot(Random random) {
        this.random = Objects.requireNonNull(random, "random");
    }

    @Override
    public Direction chooseMove(GameView view, List<Direction> availableMoves) {
        if (availableMoves.isEmpty()) {
            throw new IllegalStateException("No available moves for bot");
        }
        int targetRow = view.currentPlayer() == Player.PLAYER_ONE ? view.rows() - 1 : 0;
        int targetCol = view.goalCenterColumn();

        Comparator<Direction> comparator = Comparator.comparingDouble(direction ->
                distance(view.ballRow() + direction.deltaRow(), view.ballCol() + direction.deltaCol(), targetRow, targetCol)
        );

        double bestDistance = availableMoves.stream().min(comparator).map(dir ->
                distance(view.ballRow() + dir.deltaRow(), view.ballCol() + dir.deltaCol(), targetRow, targetCol)
        ).orElse(Double.MAX_VALUE);

        List<Direction> bestCandidates = availableMoves.stream()
                .filter(dir -> almostEqual(distance(view.ballRow() + dir.deltaRow(), view.ballCol() + dir.deltaCol(), targetRow, targetCol), bestDistance))
                .toList();

        return bestCandidates.get(random.nextInt(bestCandidates.size()));
    }

    private double distance(int row, int col, int targetRow, int targetCol) {
        int dr = row - targetRow;
        int dc = col - targetCol;
        return Math.sqrt(dr * dr + dc * dc);
    }

    private boolean almostEqual(double a, double b) {
        return Math.abs(a - b) < 1e-9;
    }
}
