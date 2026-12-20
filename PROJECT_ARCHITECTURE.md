# PROJECT_ARCHITECTURE.md — Evolution Ascendant

## 1. Översikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter/strider)
* **Roller:** Användaren är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver komplett kod, bevakar arkitektur och sammanfattar design-/balanseffekter).

### Långsiktig Progression (3-stegsstruktur)
1. **Steg 1 — Standardläget (Nuvarande fokus):** Act 1–4 (`Ocean` -> `Forest` -> `Forge` -> `Space`). Spika kärnmekaniker, bygga viabla builds och finslipa ekonomi/skalning.
2. **Steg 2 — Alternativa Biotoper (Upplåses efter Steg 1):** Alternativa akter (`Temple`, `Mountain`) är redan förberedda i `Biome`, `ActTheme`, `ArenaAtmosphereEffect` och `EnemyType`. Kan byggas ut med akt-twists/debuffs och utökade fiendemekaniker.
3. **Steg 3 — Gauntlet / Ascension (Upplåses efter Steg 2):** Sammanhängande maraton-run genom Standard-akter -> Alternativa biotoper -> slutakt, där spelaren behåller sin kortlek och upplåsta elitkort.

---

## 2. Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~11 KB) — Huvudkontroller för scenbyten och spelstatus.
* `SoundManager.java` (~9.5 KB) — Bakgrundsmusik (`bgm_*`) och ljudeffekter (`.wav`).

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `GameBalance.java` (~2.0 KB) — Centrala balanskonstanter, tak, poison-skalning och shop-priser.
* `Player.java` (~9.5 KB) — Stats, skadeberäkning, end-of-turn poison, buffs, unika items, guld (`Gold`) och inventory.
* `CardEffectResolver.java` (~3.8 KB) — Utför korteffekter (`Shield Bash`, `Poison Catalyst`, `Poison Darts`, draw, energy, dodge, poison, damage).
* `CardType.java` (~10.5 KB) — Kortdefinitioner, kostnader, tiers och elitkort.
* `Enemy.java` (~9.2 KB) — Fiendeinstans, HP, 3-turs bossmönster, intents och gift-applicering.
* `EncounterLogic.java` (~5.8 KB) — Datadriven encounter-generering per `Biome` och nod.
* `EnemyType.java` (~4.8 KB) — Fiendedefinitioner, basstats, `Biome` och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.3 KB) — Kopplar `Biome` till bakgrunder, bossbakgrunder, musik och gradienter.
* `ItemType.java` (~3.2 KB) — Föremålsdefinitioner, priser och effekter.
* `Deck.java` (~2.6 KB) — Kortlekshantering (draw, discard, shuffle).
* `ActiveBuff.java` (~0.7 KB) — Temporära buffar/debuffar i strid.

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll & Layout:**
  * `CombatController.java` (~10.8 KB) — Orkestrerar stridsflöde, kortspelande och animations-callbacks.
  * `CombatViewBuilder.java` (~7.5 KB) — Bygger stridsarenans JavaFX-layout, banner, bottenpanel och HUD-knappar.
  * `EnemyTurnExecutor.java` (~6.2 KB) — Exekverar fiendernas tursekvens, poison-ticks och intents.
  * `CombatArenaComponents.java` (~8.5 KB) — Energi-orb, hjälte-nod, kort-solfjäder (`Fan Hand`) och draghög.
  * `EnemyArenaNode.java` (~7.5 KB) — Enskilda fiendenoder, intents, status-badges och tooltips.
  * `CardView.java` (~19.2 KB) — Visuell rendering av spelkort, energi-orb, ikoner och tiers.
  * `CombatAnimator.java` (~17.5 KB) — Attack-, träff- och partikelanimationer.
* **Skärmar & Överlägg:** `PathChoiceScreen`, `GameDialogs`, `ShopScreen`, `UIUtils`, `BossRelicRewardScreen`, `TutorialScreen`, `ArenaAtmosphereEffect`, `DodgeCashInScreen`, `MechanicsOverlay`, `CardDraftScreen`, `StartScreen`, `VictoryOverlay`, `SpriteLoader`, `RestScreen`, `DevLauncherConfig`, `GameOverScreen`.

---

## 3. UI-anropskedjor & Beroendekarta

### A. Övergripande Skärmflöde (`GameUI`)
* `StartScreen` / `DevLauncherConfig` -> `TutorialScreen` -> `CardDraftScreen` (3 startval) -> `CombatController.startNextBattle()`
* **Efter strid (`CombatController` -> `GameUI.handleBattleVictory()`):**
  * `VictoryOverlay` -> *(om Dodge >= 15)* `DodgeCashInScreen` -> `CardDraftScreen` -> *(om Boss)* `BossRelicRewardScreen` -> `PathChoiceScreen`
* **Vägval (`PathChoiceScreen`):**
  * `STANDARD BATTLE` / `ELITE BATTLE` / `ACT BOSS` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
  * `CAMPFIRE REST` -> `RestScreen` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
  * `MERCHANT SHOP` -> `ShopScreen` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`

### B. Stridsarenans Rendering & Turordning
* **Uppbyggnad av vy:** `CombatController.refreshCombatScreen()` -> `CombatViewBuilder.buildCombatLayout()`
  * `CombatViewBuilder` -> `SpriteLoader` + `ArenaAtmosphereEffect` (bakgrund & partiklar)
  * `CombatViewBuilder` -> `CombatArenaComponents.createHeroArenaNode()` -> `SpriteLoader` + `CombatAnimator` + `UIUtils`
  * `CombatViewBuilder` -> `CombatArenaComponents.createEnemyArenaNode()` -> `EnemyArenaNode.create()` -> `SpriteLoader` + `CombatAnimator` + `UIUtils`
  * `CombatViewBuilder` -> `CombatArenaComponents.createEnergyOrbNode()` / `createDrawPileNode()` / `createFanHandNode()` -> `CardView`
* **Spelarens kortspel:** `CardView` (klick) -> `CombatController.handlePlayCard()` -> `Player.playCard()` -> `CardEffectResolver` -> `CombatAnimator.playCardCastAnimation()`
* **Fiendens tur:** `CombatViewBuilder` (`END TURN`) -> `CombatController.handleEndTurn()` -> `Player.endTurn()` -> `EnemyTurnExecutor.executeEnemyTurn()` -> `CombatAnimator`

---

## 4. Arbetsregler för AI
1. **Separation of Concerns:** Låt aldrig JavaFX-klasser läcka in i `model/`.
2. **Klassernas storleksgräns (~300–350 rader):** Vid nya funktioner i större filer: bryt ut fokuserade hjälpklasser och behåll huvudklassens publika API-kontrakt intakt.
3. **Skalbarhet mot Steg 2 & 3:** Bygg all akt-, fiende- och belöningslogik datadrivet via `Biome`, `ActTheme`, `EnemyType` och `EncounterLogic`.
4. **Kompletta kodblock:** Leverera alltid hela, kompileringsbara filer eller metoder utan platshållare (`// ...`), följt av en kort design- och balanssammanfattning på svenska.
