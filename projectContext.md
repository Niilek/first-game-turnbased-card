# PROJECT_CONTEXT.md — Evolution Ascendant

## 1. Projektöversikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` (fat-JAR) -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter/strider)
* **Samarbetsmodell:** Användaren (30+ års spelvana från MOBA/WoW/RL, studerar mjukvarutestning) är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver all kod, bevakar arkitektur och förklarar ändringar ur ett speldesign-perspektiv).

### Långsiktig Spelvision & Progression (3-stegsstruktur)
1. **Steg 1 — Standardläget (Nuvarande huvudfokus):** Spela igenom **Act 1–4** (`Ocean` -> `Forest` -> `Forge` -> `Space`). Fokus just nu ligger på att spika kärnmekanikerna (`Poison`, `Dodge`, `Armor`, `Block`), göra olika *builds* viabla, finslipa svårighetsgrad/skalning och höja visuell/ljudmässig finish.
2. **Steg 2 — Alternativa Biotoper (Upplåst efter Steg 1):** Alternativa akter/biotoper (`Temple`, `Mountain`) ligger redan förberedda i `Biome`, `ActTheme`, `ArenaAtmosphereEffect` och `EnemyType`. Kan byggas ut med högre svårighetsgrad, globala akt-twists/debuffs och utökade fiendemekaniker.
3. **Steg 3 — Det Slutgiltiga Maratonläget (Gauntlet / Ascension):** Upplåst efter Steg 2. Spelaren spelar igenom Standard-akterna -> Alternativa biotoper -> en blandning + eventuell slutakt/slutboss i **samma sammanhängande run**, där man behåller sin kortlek och upplåsta **elitkort** genom hela klättringen.
* **Arkitekturkonsekvens för AI:** Hårdkoda aldrig slutgiltiga "4-akts-tak" eller permanenta lek-resets på ett sätt som hindrar oss från att återanvända och skala upp aktsystemet till Steg 2 och Steg 3 senare.

---

## 2. Spelmekanik & Balansöversikt (Systemkarta för AI)

### Kärnloop & Progression
* **Noder per akt (`PathChoiceScreen` / `EncounterLogic`):** Spelaren väljer väg genom encounters (`BATTLE`, `ELITE`, `REST`, `SHOP`) fram till aktens `BOSS`.
* **Belöningar:** Kort-draft (`CardDraftScreen`), guld (`Gold`, med bakåtkompatibla `Credits`-alias), föremål/potions (`ShopScreen`), vila/uppgradering (`RestScreen`), bossreliker (`BossRelicRewardScreen`) samt *Dodge Cash-In* (`DodgeCashInScreen` — omvandlar sparad dodge till belöningar).

### Spelarens Grundvärden & Resurser (`Player.java` + `CardEffectResolver.java`)
* **Stridsresurser:** HP, Energi per tur, `Block` (nollställs varje tur), `Armor` (permanent/långvarig skadereduktion), `Dodge` (chans/laddningar att undvika attacker och växla in för belöning), `Poison Resistance`, samt `ActiveBuff`-listor.
* **Meta-resurser:** Guld (`getGold()`/`gainGold()`/`spendGold()`), kortlek (`Deck.java`: draghög, hand, kasthög), inventory (`ItemType.java`) och aktiva reliker.

### Kortsystem (`CardType.java`)
* **Kategorier:** `ATTACK`, `BLOCK`, `COMBO`, `POISON`, `UTILITY`, `UTILITY_TARGET` (styr även kortramens grafik `cat_*.jpg`).
* **Build-arketyper & Mekaniker:** Direkt skada, multi-hit, block, armor-gain, dodge-gain, poison-applikation (`Poison Darts`, `Poison Catalyst`), kortdragning (`icon_draw.png`), energigenerering och `Shield Bash` (skada baserad på block + armor).

### Fiender & Skalning (`Biome.java`, `EnemyType.java`, `Enemy.java`, `EncounterLogic.java`)
* **Fiendetyper:** Vanliga fiender (solo eller grupp), `ELITE` (svårare mekaniker + elitkort vid seger) och `BOSS` (1 per akt + minion).
* **Tiers (`images/icons/tier_*.png`):** `tier_1`, `tier_2`, `tier_3`, `tier_elite`, `tier_elite_plus`.
* **Akt-roster (Standard Act 1–4):**
  * **Act 1 (`Biome.OCEAN`):** `razorcrab`, `moray`, `lionfish` (Elite), `anglerfish` (Boss)
  * **Act 2 (`Biome.FOREST`):** `primalbear`, `velociraptor` (`raptor.png`), `sabretooth` (Elite), `ankylosaurus` (Boss)
  * **Act 3 (`Biome.FORGE`):** `clockworkscarab`, `brasssentinel`, `archmechanic` (Elite -> `Clockwork Wrench`), `forgecolossus` (Boss)
  * **Act 4 (`Biome.SPACE`):** `starpangolin`, `astraloctopus`, `nebulamantis` (Elite), `starfiredragon` (Boss)
* **Sparade Alternativa Biotoper (Steg 2):**
  * **`Biome.TEMPLE`:** `templegolem`, `templebasilisk`, `relicsentinel` (Elite), `solararchon` (Boss)
  * **`Biome.MOUNTAIN`:** `ogre`, `mountainyeti`, `ogrechief` (Elite), `warriormonk` (Boss)

### Föremål (`ItemType.java`)
* `item_heal_potion` (helar HP + renar 3 Poison), `item_block_flask`, `item_armor_tonic`, `item_dodge_smoke`, `item_energy_stim`, `item_chainmail`, `item_dragonscale`.

---

## 3. Paket- och Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~11 KB) — Huvudkontroller för scenbyten och spelstatus mellan skärmar.
* `SoundManager.java` (~9.5 KB) — Hanterar loopande bakgrundsmusik (`bgm_*`) och ljudeffekter (`.wav`).

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `Player.java` (~9.5 KB) — Spelarens stats, skadeberäkning, buffs, reliker, guld och inventory.
* `CardEffectResolver.java` (~3.8 KB) — Utför korteffekter (`Shield Bash`, `Poison Catalyst`, `Poison Darts`, draw, energy, dodge, poison och damage).
* `CardType.java` (~10.5 KB) — Alla kortdefinitioner, kostnader, tiers och elitkort.
* `Enemy.java` (~8.8 KB) — Fiendeinstans, HP, intent-logik, poison och stat-skalning.
* `EncounterLogic.java` (~5.8 KB) — Datadriven encounter-generering per `Biome` och nod.
* `EnemyType.java` (~4.8 KB) — Fiendedefinitioner, basstats, `Biome`-tillhörighet och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Definierar biotoper och skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.3 KB) — Kopplar ihop `Biome` med bakgrunder, bossbakgrunder, musik och fallback-gradienter.
* `ItemType.java` (~3.0 KB) — Föremålsdefinitioner och effekter.
* `Deck.java` (~2.6 KB) — Kortlekshantering (draw, discard, shuffle).
* `ActiveBuff.java` (~0.7 KB) — Temporära buffar/debuffar i strid.

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll & Layout (Nyligen modulariserat):**
  * `CombatController.java` (~10.5 KB) — Orkestrerar stridsflöde, kortspelande och animations-callbacks.
  * `CombatViewBuilder.java` (~7.5 KB) — Bygger stridsarenans JavaFX-layout, banner, bottenpanel och HUD-knappar.
  * `EnemyTurnExecutor.java` (~6.5 KB) — Exekverar fiendernas tursekvens, poison-ticks, intents och stridsfeedback.
  * `CombatArenaComponents.java` (~8.5 KB) — Bygger energi-orb, hjälte-nod, kort-solfjäder (`Fan Hand`) och draghög.
  * `EnemyArenaNode.java` (~7.5 KB) — Renderar enskilda fiender, intents, rustning/block/poison-badges och tooltips.
  * `CardView.java` (~19.2 KB) — Visuell rendering av spelkort, energi-orb, ikoner och tiers.
  * `CombatAnimator.java` (~17.5 KB) — Visuella attack-, träff- och partikelanimationer.
* **Skärmar & Överlägg:**
  * `PathChoiceScreen.java` (14.2 KB), `GameDialogs.java` (13.0 KB), `ShopScreen.java` (11.7 KB), `UIUtils.java` (10.6 KB), `BossRelicRewardScreen.java` (8.8 KB), `TutorialScreen.java` (8.4 KB), `ArenaAtmosphereEffect.java` (8.5 KB — nu kopplad till `Biome`), `DodgeCashInScreen.java` (8.0 KB), `MechanicsOverlay.java` (7.2 KB), `CardDraftScreen.java` (5.2 KB), `StartScreen.java` (4.5 KB), `VictoryOverlay.java` (4.4 KB), `SpriteLoader.java` (3.8 KB), `RestScreen.java` (2.3 KB), `DevLauncherConfig.java` (1.6 KB), `GameOverScreen.java` (1.0 KB).

---

## 4. Exakta Resurssökvägar (`src/main/resources/`)

* **Bakgrunder (`images/backgrounds/`):**
  * Act 1: `bg_ocean.png`, `bg_oceanboss.png`
  * Act 2: `bg_forest.png`, `bg_forestboss.png`
  * Act 3: `bg_forge.png`, `bg_forgeboss.png`
  * Act 4: `bg_space.png`, `bg_spaceboss.png`
  * Kommande/Alternativa biotoper: `bg_mountain.png`, `bg_temple.png`, `bg_templeboss.png`
  * Övriga: `bg_title.png`, `bg_shop.jpg`, `bg_rest.jpg`
* **Hjältar (`images/hero/`):** `hero_act1.png`, `hero_act2.png`, `hero_act3.png`, `hero_act4.png`
* **Fiender (`images/enemies/`):** `SpriteLoader` letar automatiskt efter både kompakt namn (`brasssentinel.png`) och snake_case (`brass_sentinel.png`), samt mappar `velociraptor` -> `raptor.png`:
  * Act 1: `razorcrab.png`, `moray.png`, `lionfish.png`, `anglerfish.png`
  * Act 2: `primalbear.png`, `raptor.png`, `sabretooth.png`, `ankylosaurus.png`
  * Act 3: `clockworkscarab.png`, `brasssentinel.png`, `archmechanic.png`, `forgecolossus.png`
  * Act 4: `starpangolin.png`, `astraloctopus.png`, `nebulamantis.png`, `starfiredragon.png`
* **Kort (`images/cards/`):** `card_back.png`, `cat_attack.jpg`, `cat_block.jpg`, `cat_combo.jpg`, `cat_poison.jpg`, `cat_utility.jpg`, `icon_draw.png`
* **Ikoner (`images/icons/`):** `icon_armor.png`, `icon_attack.png`, `icon_backpack.png`, `icon_block.png`, `icon_dodge.png`, `icon_end_turn.png`, `icon_energy.png`, `icon_heart.png`, `icon_poison.png`, `icon_poison_res.png`, `icon_shieldbash.png`, `tier_1.png`, `tier_2.png`, `tier_3.png`, `tier_elite.png`, `tier_elite_plus.png`, samt `item_*.png`
* **Vägval (`images/paths/`):** `path_battle.png`, `path_elite.png`, `path_boss.png`, `path_rest.png`, `path_shop.png`
* **Ljud (`sounds/`):** `attack.wav`, `bgm_act1.wav`, `bgm_act1_boss.wav`, `bgm_act2.wav`, `bgm_act2_boss.wav`, `bgm_act3.wav`, `bgm_act3_boss.wav`, `bgm_act4.wav`, `bgm_act4_boss.wav`, `bgm_title.wav`, `block.wav`, `card_fan.wav`, `card_hover.wav`, `card_pick.wav`, `coin.wav`, `dodge.wav`, `energy.wav`, `heal.wav`, `hit.wav`, `poison.wav`, `rainthunder.wav`, `rest.wav`, `shop.wav`, `victory.wav`

---

## 5. Arkitektur- & Arbetsregler för AI
1. **Separation of Concerns:** Rör aldrig spellogik i `model/` vid rena UI-/layoutändringar i `ui/`. Låt aldrig JavaFX-klasser läcka in i `model/`.
