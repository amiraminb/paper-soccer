package com.papersoccer;

public enum Player {
    PLAYER_ONE("Player A"),
    PLAYER_TWO("Player B");

    private final String displayName;

    Player(String displayName) {
        this.displayName = displayName;
    }

    public Player opponent() {
        return this == PLAYER_ONE ? PLAYER_TWO : PLAYER_ONE;
    }

    public String displayName() {
        return displayName;
    }
}
