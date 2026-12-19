# Class responsibility draft — REVIEW WITH TEAM BEFORE IMPLEMENTING

The following names come from the KeyVenture design UML. This file **does not finalize** method signatures or class ownership. Agree on shared contracts, then edit it.

| Component | Purpose | Owner to confirm |
|---|---|---|
| App / MainFrame | Start GUI, navigate screens | Vidhi scaffold / Yanet GUI |
| GameSession | Coordinate a single active level and its state | Jiya |
| Level / Opponent | Level settings and enemy health | Jiya |
| WordBank / TypingChallenge | Supply target words and validate typing | Jiya |
| ScoreManager | Calculate gameplay points | Jiya or Vidhi |
| TypingTracker / GameResult | WPM, accuracy, errors, elapsed time, outcomes | Vidhi or Jiya |
| Player / AccountManager | Player accounts, settings, login | Vaishnarvee |
| JsonDataStore | Local save and load data | Vaishnarvee |
| PowerUp interface + implementations | Extra-time and health effects | Vaishnarvee / Jiya |
| AudioManager | Optional extra audio feature if confirmed | Team to decide |

**Do not mark features Done just because the class name exists.** Each issue needs real working code, tests where appropriate, and integration into `main`.
