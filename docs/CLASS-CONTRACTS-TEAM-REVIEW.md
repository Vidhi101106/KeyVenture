# KeyVenture Java class contracts - TEAM REVIEW DRAFT

These files scaffold the class names and much of the public API of the team's **Gameplay System UML**. The account, persistence, GUI, and result contracts are **proposals** based on the design document's feature descriptions, not exact UML transcriptions. Review together before parallel feature work. This skeleton **compiles but is not working gameplay**.

## Packages

| Package | Responsibility | Suggested lead (confirm in team) |
|---|---|---|
| `game` | Difficulty, level, enemy, challenges, GameSession, points | Jiya |
| `game` | TypingTracker + test coverage | Vidhi (coordinate with Jiya) |
| `account` | Player, AccountManager, Supervisor | Vaishnarvee |
| `data` | JSON persistence via Jackson | Vaishnarvee |
| `ui` | MainFrame and screen panels | Yanet |
| `audio` | Sound, if selected as feature | Zainab / team discussion |
| `App` | Desktop entry point | Integration / Zainab |

## Contracts copied from the gameplay UML

- `Level(int, Difficulty, int)`, `getOpponents()`, `getTimeLimit()`
- `Opponent(String, int, int)`, `takeDamage(int)`, `isDefeated()`, `getPointsValue()`
- `WordBank()`, `getRandomWord(Difficulty)`, `loadWords()`
- `TypingChallenge(String, double)`, `checkInput(String)`, `isExpired()`, `getErrorCount()`
- `TypingTracker()`, `recordInput(String, String)`, `calculateWPM()`, `calculateAccuracy()`, `getErrors()`, `createResult(int,int,boolean)`
- `GameSession(Player, Level)`, `start()`, `beginEncounter(Opponent)`, `submitWord(String,double)`, `loseHeart()`, `activatePowerUp(PowerUpType)`, `completeLevel()`, `failLevel()`
- `ScoreManager()`, `calculateOpponentPoints(Opponent)`, `calculateLevelPoints(List<Opponent>)`
- `PowerUp.activate(GameSession)` implemented by `ExtraTimePowerUp` and `HealthPowerUp`
- `Difficulty`: EASY, MEDIUM, HARD; `PowerUpType`: EXTRA_TIME, HEALTH

Note: UML omitted some return types (e.g. `Opponent.takeDamage`). This draft uses `void`. Extra getters and `GameResult` fields are proposed for integration.

## Important integration decisions to make first

1. Confirm **packages and API signatures**, including whether `login` returns null or throws on failure.
2. Agree on **GameSession's ownership of the timer, power-up inventory, heart cap, and scoring rules**.
3. Specify **WPM and accuracy formulas**, error-count rules, and whether paused time counts.
4. Confirm all `GameResult` fields required for the wireframe: average WPM, peak WPM, attempts, time, correct words, points, and highs. The record included here is deliberately minimal.
5. Define the **JSON schema** for `playerProfile.json`, `levelsConfig.json`, and `highScores.json`, including secure password handling. Do not store plaintext passwords.
6. Confirm controller → UI communication and Swing event thread rules. `MainFrame` still has placeholder screens; `LoginPanel` and `GamePanel` are not wired in.
7. Confirm sound / extra features and ownership before promising deliverables.

## Why methods throw UnsupportedOperationException

The exceptions are **deliberate**: no one should mistake an unimplemented feature for a working one. Replace TODOs with real logic and write tests as work is completed. A successful Maven build proves syntax and packaging, **not that these gameplay features work**.

## Next commands for teammates

```bash
mvn clean package
java -jar target/keyventure-1.0.0.jar
```

Do not merge to main without reviewing the shared contracts and running the build/tests. This overlay does not modify the existing `App.java`, `MainFrame.java`, `README.md`, or `pom.xml`.
