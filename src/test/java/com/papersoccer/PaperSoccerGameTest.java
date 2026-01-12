package com.papersoccer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PaperSoccerGameTest {

    @Test
    void preventsReusingEdges() {
        PaperSoccerGame game = new PaperSoccerGame(5, 5, 1, 3);
        MoveResult first = game.play(Direction.EAST);
        assertEquals(Player.PLAYER_TWO, game.getCurrentPlayer());
        List<Direction> options = game.getAvailableMoves();
        assertFalse(options.contains(Direction.WEST), "Edge back to origin should be blocked");
        assertEquals(GameStatus.ONGOING, first.status());
    }

    @Test
    void detectsTopGoalForPlayerTwo() {
        PaperSoccerGame game = new PaperSoccerGame(3, 3, 1, 1);
        MoveResult result = game.play(Direction.NORTH);
        assertEquals(GameStatus.PLAYER_TWO_WIN, result.status());
    }

    @Test
    void detectsBottomGoalForPlayerOne() {
        PaperSoccerGame game = new PaperSoccerGame(3, 3, 1, 1);
        game.play(Direction.SOUTH);
        assertEquals(GameStatus.PLAYER_ONE_WIN, game.getStatus());
    }
}
