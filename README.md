# Paper Soccer

Paper Soccer with a simple heuristic bot. Built with Maven, Java 17, and structured for easy development, testing, and distribution.

## Requirements
- Java 17+
- Maven 3.9+

## Getting started
```bash
mvn clean package
java -jar target/paper-soccer-1.0.0.jar --mode bot
```

### Controls
- Directions use the classic numeric keypad layout: `1=NW`, `2=N`, `3=NE`, `4=W`, `5=E`, `6=SW`, `7=S`, `8=SE`.
- You can also type short names (e.g., `n`, `se`, `w`).
- The active player is shown each turn. Enter a direction to move the ball along an unused edge. If you land on a previously visited node, you keep the turn (a bounce).

### Game options
Run with optional flags to tweak the board:
```
--rows <n>          Board rows (default 13)
--cols <n>          Board columns (default 9)
--goal-start <n>    Inclusive goal start column (default 3)
--goal-end <n>      Inclusive goal end column (default 5)
--mode <bot|pvp>    Play vs bot or another player (default bot)
--seed <n>          Seed for deterministic bot tie-breaking
```

### Run tests
```bash
mvn test
```

## Notes
- The bot uses a simple greedy heuristic toward the appropriate goal; ties are broken randomly (seedable for deterministic runs).
- Goal bands sit on the top and bottom borders; Player A scores at the bottom band, Player B at the top band.
