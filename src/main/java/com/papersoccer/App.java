package com.papersoccer;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Scanner;

public class App {

    private static final String BANNER = "Paper Soccer — console edition";

    public static void main(String[] args) {
        CliArguments options = CliArguments.parse(args);
        PaperSoccerGame game = new PaperSoccerGame(options.rows, options.cols, options.goalStart, options.goalEnd);
        BotStrategy bot = new GreedyBot(new Random(options.seed));
        boolean versusBot = options.mode == GameMode.PLAYER_VS_BOT;

        System.out.println(BANNER);
        System.out.printf("Board: %dx%d (goal columns %d-%d)%n", options.rows, options.cols, options.goalStart, options.goalEnd);
        System.out.printf("Mode: %s%n%n", versusBot ? "Player vs Bot" : "Player vs Player");

        try (Scanner scanner = new Scanner(System.in)) {
            while (game.getStatus() == GameStatus.ONGOING) {
                render(game);
                List<Direction> moves = game.getAvailableMoves();
                if (moves.isEmpty()) {
                    break;
                }

                Direction direction;
                if (versusBot && game.getCurrentPlayer() == Player.PLAYER_TWO) {
                    direction = bot.chooseMove(game.view(), moves);
                    System.out.printf("Bot chooses %s%n", direction);
                } else {
                    direction = promptForMove(scanner, moves, game.getCurrentPlayer());
                }

                MoveResult result = game.play(direction);
                if (result.keepsTurn()) {
                    System.out.println("Bounce! Same player goes again.");
                }
            }
        }

        announceWinner(game.getStatus());
    }

    private static Direction promptForMove(Scanner scanner, List<Direction> moves, Player player) {
        while (true) {
            System.out.printf("%s, choose a direction %s: ", player.displayName(), formatMoves(moves));
            String input = scanner.nextLine();
            Optional<Direction> parsed = Direction.fromInput(input);
            if (parsed.isPresent() && moves.contains(parsed.get())) {
                return parsed.get();
            }
            System.out.println("Invalid move. Use 1-8 or n/ne/e/se/s/sw/w/nw.");
        }
    }

    private static String formatMoves(List<Direction> moves) {
        return moves.stream()
                .map(d -> d.label().toLowerCase(Locale.ROOT) + "=" + d.code())
                .reduce((a, b) -> a + ", " + b)
                .orElse("none");
    }

    private static void render(PaperSoccerGame game) {
        System.out.printf("Current player: %s%n", game.getCurrentPlayer().displayName());
        System.out.printf("Ball position: (%d, %d)%n", game.getBallRow(), game.getBallCol());
        printBoard(game);
    }

    private static void printBoard(PaperSoccerGame game) {
        int rows = game.view().rows();
        int cols = game.view().cols();
        int goalStart = game.view().goalStart();
        int goalEnd = game.view().goalEnd();

        for (int r = 0; r < rows; r++) {
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < cols; c++) {
                if (r == game.getBallRow() && c == game.getBallCol()) {
                    line.append('O');
                } else if ((r == 0 || r == rows - 1) && c >= goalStart && c <= goalEnd) {
                    line.append('G');
                } else if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    line.append('#');
                } else {
                    line.append('.');
                }
            }
            System.out.println(line);
        }
        System.out.println();
    }

    private static void announceWinner(GameStatus status) {
        switch (status) {
            case PLAYER_ONE_WIN -> System.out.println("Player A scores! Player A wins.");
            case PLAYER_TWO_WIN -> System.out.println("Player B scores! Player B wins.");
            case DRAW -> System.out.println("No moves left. It's a draw.");
            default -> System.out.println("Game stopped.");
        }
    }

    enum GameMode {
        PLAYER_VS_PLAYER,
        PLAYER_VS_BOT
    }

    static class CliArguments {
        final int rows;
        final int cols;
        final int goalStart;
        final int goalEnd;
        final GameMode mode;
        final long seed;

        CliArguments(int rows, int cols, int goalStart, int goalEnd, GameMode mode, long seed) {
            this.rows = rows;
            this.cols = cols;
            this.goalStart = goalStart;
            this.goalEnd = goalEnd;
            this.mode = mode;
            this.seed = seed;
        }

        static CliArguments parse(String[] args) {
            int rows = 13;
            int cols = 9;
            int goalStart = 3;
            int goalEnd = 5;
            GameMode mode = GameMode.PLAYER_VS_BOT;
            long seed = System.currentTimeMillis();

            for (int i = 0; i < args.length; i++) {
                switch (args[i]) {
                    case "--rows" -> rows = Integer.parseInt(nextArg(args, ++i, "--rows"));
                    case "--cols" -> cols = Integer.parseInt(nextArg(args, ++i, "--cols"));
                    case "--goal-start" -> goalStart = Integer.parseInt(nextArg(args, ++i, "--goal-start"));
                    case "--goal-end" -> goalEnd = Integer.parseInt(nextArg(args, ++i, "--goal-end"));
                    case "--mode" -> mode = parseMode(nextArg(args, ++i, "--mode"));
                    case "--seed" -> seed = Long.parseLong(nextArg(args, ++i, "--seed"));
                    case "--help" -> {
                        printHelpAndExit();
                    }
                    default -> throw new IllegalArgumentException("Unknown argument: " + args[i]);
                }
            }

            return new CliArguments(rows, cols, goalStart, goalEnd, mode, seed);
        }

        private static String nextArg(String[] args, int index, String name) {
            if (index >= args.length) {
                throw new IllegalArgumentException("Missing value for " + name);
            }
            return args[index];
        }

        private static GameMode parseMode(String value) {
            return switch (value.toLowerCase(Locale.ROOT)) {
                case "bot", "pve", "ai" -> GameMode.PLAYER_VS_BOT;
                case "pvp", "player" -> GameMode.PLAYER_VS_PLAYER;
                default -> throw new IllegalArgumentException("Unknown mode: " + value);
            };
        }

        private static void printHelpAndExit() {
            System.out.println("Usage: java -jar paper-soccer.jar [options]\n" +
                    "Options:\n" +
                    "  --rows <n>          Board rows (default 13)\n" +
                    "  --cols <n>          Board columns (default 9)\n" +
                    "  --goal-start <n>    Inclusive goal start column (default 3)\n" +
                    "  --goal-end <n>      Inclusive goal end column (default 5)\n" +
                    "  --mode <bot|pvp>    Play against bot or another player (default bot)\n" +
                    "  --seed <n>          Seed for bot tie-breaking (default random)\n" +
                    "  --help              Show this help message");
            System.exit(0);
        }
    }
}
