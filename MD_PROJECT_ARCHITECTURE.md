# PROJECT_ARCHITECTURE.md — Evolution Ascendant

## 1. Översikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter/strider)
* **Roller:** Användaren (30+ års spelvana från MOBA/WoW/RL, studerar mjukvarutestning) är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver komplett kod, bevakar arkitektur och sammanfattar design-/balanseffekter).

### Långsiktig Progression (3-stegsstruktur)
1. **Steg 1 — Standardläget (Nuvarande fokus):** Act 1–4 (`Ocean` -> `Forest` -> `Forge` -> `Space`). Spika kärnmekanikerna (`Poison`, `Dodge + Wind Strike`, `Armor + Shield Bash`, `Attack/Combo`), bygga viabla builds och finslipa ekonomi/skalning.
2. **Steg 2 — Alternativa Biotoper & Magic/Elemental (Upplåses efter Steg 1):** Alternativa akter (`Temple`, `Mountain`) är förberedda i `Biome`, `ActTheme`, `ArenaAtmosphereEffect` och `EnemyType`. Byggs ut med akt-twists/debuffs, utökade fiendemekaniker samt **Magic / Elemental damage** (med arketyp-viktad draft eller startval så att kortpoolen aldrig späds ut för tunt).
3. **Steg 3 — Gauntlet / Ascension (Upplåses efter Steg 2):** Sammanhängande maraton-run genom Standard-akter -> Alternativa biotoper -> slutakt, där spelaren behåller sin kortlek och upplåsta elitkort.

### Designfilosofi: Organiska Hybrider framför Låsta Klasser
* Spelaren ska inte tvingas in i stela klasslås. Istället ska kort, reliker och unika föremål (`Chainmail`, `Wind Cloak`, Boss Relics) belöna att spelaren läser brädet och bygger **ovanliga men kraftfulla hybrider** utifrån vad runnen erbjuder (t.ex. *Base Armor + Wind Strike* eller *Poison + Armor Shred*).
* Nya kortkategorier (som framtida *Magic / Elemental*) ska kopplas till smart viktning i `CardDraftScreen` (eller fler kortval vid belöning) så att spelaren alltid kan bygga konsekvent utan att drunkna i orelaterade kort.

---

## 2. Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~11 KB) — Huvudkontroller för scenbyten och spelstatus.
* `SoundManager.java` (~9.5 KB) — Bakgrundsmusik (`bgm_*`) och ljudeffekter (`.wav`).

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `GameBalance.java` (~2.0 KB) — Centrala balanskonstanter, tak, akt-skalade poison-tak och shop-priser.
* `Player.java` (~11.5 KB) — Stats, skadeberäkning, strids-dodge vs. sparad run-dodge, end-of-turn poison, buffs, unika items, guld (`Gold`) och inventory.
* `CardEffectResolver.java` (~4.0 KB) — Utför korteffekter (`Shield Bash`, `Wind Strike`, `Poison Catalyst`, `Poison Darts`, draw, energy, dodge, poison, damage).
* `CardType.java` (~11.0 KB) — Kortdefinitioner, kostnader, tiers och elitkort.
* `Enemy.java` (~12.3 KB) — Fiendeinstans, HP, debuffs (t.ex. Armor shred), 6 intents (`ATTACK`, `POISON_ATTACK`, `DEFEND`, `BUFF_ARMOR`, `MULTI_STRIKE`, `HEAVY_STRIKE`), unika bossmönster (inkl. 2-poison purge vid `DEFEND`) och gift-applicering.
* `EncounterLogic.java` (~6.0 KB) — Datadriven encounter-generering per `Biome` och nod.
* `EnemyType.java` (~4.3 KB) — Fiendedefinitioner, basstats, `Poison Resistance`, `Biome` och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.8 KB) — Kopplar `Biome` till bakgrunder, bossbakgrunder, musik och gradienter.
* `ItemType.java` (~3.0 KB) — Föremålsdefinitioner, priser och effekter (inkl. unika passiva föremål).
* `Deck.java` (~2.6 KB) — Kortlekshantering (draw, discard, shuffle).
* `ActiveBuff.java` (~0.7 KB) — Temporära buffar/debuffar i strid.

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll & Layout:**
  * `CombatController.java` (~13.3 KB) — Orkestrerar stridsflöde, kortspelande och animations-callbacks.
  * `CombatViewBuilder.java` (~9.5 KB) — Bygger stridsarenans JavaFX-layout, banner, bottenpanel och HUD-knappar.
  * `EnemyTurnExecutor.java` (~8.0 KB) — Exekverar fiendernas tursekvens, poison-ticks och intents.
  * `CombatArenaComponents.java` (~13.5 KB) — Energi-orb, hjälte-nod (inkl. aktiv `Poison`-badge), kort-solfjäder (`Fan Hand`) och draghög.
  * `EnemyArenaNode.java` (~14.4 KB) — Enskilda fiendenoder, slimmade mikro-intents (`15x15`), status-badges (`Poison X/Max`, `Armor`) och boss-tooltips.
  * `CardView.java` (~19.2 KB) — Visuell rendering av spelkort, energi-orb, ikoner och tiers.
  * `CombatAnimator.java` (~17.5 KB) — Attack-, träff- och partikelanimationer.
* **Skärmar & Överlägg:**
  * `PathChoiceScreen.java` (~18.5 KB) — `StackPane`-vy med akt-anpassad `ActTheme`-bakgrund, `ArenaAtmosphereEffect`-partiklar, spelarstats, klicklås (`selectionLocked`) och animerade fiende-/bossförhandsvisningar.
  * `TutorialScreen.java` (~12.7 KB) — 2-stegs interaktiv onboarding med klickbar stat-inspektör och `Skip Tutorial`.
  * `MechanicsOverlay.java` (~7.2 KB) — In-game Codex (`?`-knappen) med punktlistor och `GameBalance`-värden.
  * `DevLauncherConfig.java` (~6.5 KB) — Snabbtest med `START_LEVEL` och akt-skalade `TestBuild`-arktyper.
  * **Övriga:** `GameDialogs`, `ShopScreen`, `UIUtils`, `BossRelicRewardScreen`, `ArenaAtmosphereEffect`, `DodgeCashInScreen`, `CardDraftScreen`, `StartScreen`, `VictoryOverlay`, `SpriteLoader`, `RestScreen`, `GameOverScreen`.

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

---

## 4. Arbetsregler för AI
1. **Separation of Concerns:** Rör aldrig spellogik i `model/` vid rena UI-/layoutändringar i `ui/`. Låt aldrig JavaFX-klasser läcka in i `model/`.
2. **Klassernas storleksgräns (~300–350 rader):** Vid nya funktioner i större filer: bryt ut fokuserade hjälpklasser och behåll huvudklassens publika API-kontrakt intakt.
3. **Skalbarhet mot Steg 2 & 3:** Hårdkoda aldrig slutgiltiga "4-akts-tak" eller permanenta lek-resets. Bygg all akt-, fiende- och belöningslogik datadrivet via `Biome`, `ActTheme`, `EnemyType` och `EncounterLogic`.
4. **Helhetsperspektiv vid balansering:** Analysera alltid samspelet mellan `GameBalance`, `CardType`, `CardEffectResolver`, `EnemyType`, `Enemy` och `Player` över hela Act 1–4.
5. **Kompletta kodblock & verifierade resurser:** Använd endast exakta sökvägar från `ASSETS_MANIFEST.md`. Leverera alltid hela, kompileringsbara filer eller metoder utan platshållare, följt av en kort pedagogisk design- och balanssammanfattning på svenska.
