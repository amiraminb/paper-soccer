package com.papersoccer;

import java.util.List;

public interface BotStrategy {
    Direction chooseMove(GameView view, List<Direction> availableMoves);
}
