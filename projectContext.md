# PROJECT_CONTEXT.md — Evolution Ascendant

## 1. Projektöversikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` (fat-JAR) -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter/strider)
* **Samarbetsmodell:** Användaren (30+ års spelvana från MOBA/WoW/RL, studerar mjukvarutestning) är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver all kod, bevakar arkitektur och förklarar ändringar ur ett speldesign-perspektiv).

### Långsiktig Spelvision & Progression (3-stegsstruktur)
1. **Steg 1 — Standardläget (Nuvarande huvudfokus):** Spela igenom **Act 1–4** (Forest, Ocean, Forge, Space). Fokus just nu ligger på att spika kärnmekanikerna (`Poison`, `Dodge`, `Armor`, `Block`), göra olika *builds* viabla, finslipa svårighetsgrad/skalning och höja visuell/ljudmässig finish.
2. **Steg 2 — Alternativa Biotoper (Upplåst efter Steg 1):** Alternativa akter/biotoper (t.ex. Mountain, Temple) med högre svårighetsgrad, globala akt-twists/debuffs och utökade fiendemekaniker.
3. **Steg 3 — Det Slutgiltiga Maratonläget (Gauntlet / Ascension):** Upplåst efter Steg 2. Spelaren spelar igenom Standard-akterna -> Alternativa biotoper -> en blandning + eventuell slutakt/slutboss i **samma sammanhängande run**, där man behåller sin kortlek och upplåsta **elitkort** genom hela klättringen.
* **Arkitekturkonsekvens för AI:** Hårdkoda aldrig slutgiltiga "4-akts-tak" eller permanenta lek-resets på ett sätt som hindrar oss från att återanvända och skala upp aktsystemet till Steg 2 och Steg 3 senare.

---

## 2. Spelmekanik & Balansöversikt (Systemkarta för AI)

### Kärnloop & Progression
* **Noder per akt (`PathChoiceScreen` / `EncounterLogic`):** Spelaren väljer väg genom encounters (`BATTLE`, `ELITE`, `REST`, `SHOP`) fram till aktens `BOSS`.
* **Belöningar:** Kort-draft (`CardDraftScreen`), guld, föremål/potions (`ShopScreen`), vila/uppgradering (`RestScreen`), bossreliker (`BossRelicRewardScreen`) samt *Dodge Cash-In* (`DodgeCashInScreen` — omvandlar sparad dodge till belöningar).

### Spelarens Grundvärden & Resurser (`Player.java`)
* **Stridsresurser:** HP, Energi per tur, `Block` (nollställs varje tur), `Armor` (permanent/långvarig skadereduktion), `Dodge` (chans/laddningar att undvika attacker och växla in för belöning), `Poison Resistance`, samt `ActiveBuff`-listor.
* **Meta-resurser:** Guld, kortlek (`Deck.java`: draghög, hand, kasthög), inventory (`ItemType.java`) och aktiva reliker.

### Kortsystem (`CardType.java`)
* **Kategorier:** `ATTACK`, `BLOCK`, `COMBO`, `POISON`, `UTILITY` (styr även kortramens grafik `cat_*.jpg`).
* **Build-arketyper & Mekaniker:** Direkt skada, multi-hit, block, armor-gain, dodge-gain, poison-applikation, kortdragning (`icon_draw.png`), energigenerering och `Shield Bash` (skada baserad på block/armor).

### Fiender & Skalning (`EnemyType.java`, `Enemy.java`, `EncounterLogic.java`)
* **Fiendetyper:** Vanliga fiender (solo eller grupp), `ELITE` (svårare mekaniker + bättre belöningar) och `BOSS` (1 per akt).
* **Tiers (`images/icons/tier_*.png`):** `tier_1`, `tier_2`, `tier_3`, `tier_elite`, `tier_elite_plus`.
* **Akt-roster (Standard Act 1–4):**
  * **Act 1 (Forest):** `raptor`, `sabretooth`, `primalbear`, `ankylosaurus` (Boss)
  * **Act 2 (Ocean):** `lionfish`, `moray`, `razorcrab`, `anglerfish` (Boss)
  * **Act 3 (Forge):** `clockwork_scarab`, `brass_sentinel`, `arch_mechanic`, `forge_colossus` (Boss)
  * **Act 4 (Space):** `starpangolin`, `nebulamantis`, `astraloctopus`, `starfiredragon` (Boss)

### Föremål (`ItemType.java`)
* `item_heal_potion`, `item_block_flask`, `item_armor_tonic`, `item_dodge_smoke`, `item_energy_stim`, `item_chainmail`, `item_dragonscale`.

---

## 3. Paket- och Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (11 KB) — Huvudkontroller för scenbyten och spelstatus mellan skärmar.
* `SoundManager.java` (9.5 KB) — Hanterar loopande bakgrundsmusik (`bgm_*`) och ljudeffekter (`.wav`).

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `Player.java` (16.6 KB) — Spelarens stats, skadeberäkning, buffs, reliker och inventory.
* `CardType.java` (10.2 KB) — Alla kortdefinitioner, kostnader och effekter.
* `Enemy.java` (8.8 KB) — Fiendeinstans, HP, intent-logik, poison och stat-skalning.
* `EncounterLogic.java` (5.7 KB) — Encounter-generering och fiendekomposition per akt/nod.
* `EnemyType.java` (4.3 KB) — Fiendedefinitioner, basstats och akt-tillhörighet.
* `ItemType.java` (3.0 KB) — Föremålsdefinitioner och effekter.
* `Deck.java` (2.6 KB) — Kortlekshantering (draw, discard, shuffle).
* `ActTheme.java` (1.4 KB) — Kopplar ihop aktnummer/biotop med bakgrunder, musik och hjälte-sprite.
* `ActiveBuff.java` (0.7 KB) — Temporära buffar/debuffar i strid.

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stora stridsklasser (Bevaka storlek!):**
  * `CombatController.java` (26.5 KB) — Orkestrerar turordning, kortspelande och stridsflöde.
  * `CombatArenaComponents.java` (23.3 KB) — Bygger stridsarenans UI-komponenter, HP-bars och intents.
  * `CardView.java` (19.2 KB) — Visuell rendering av spelkort, hover- och drageffekter.
  * `CombatAnimator.java` (17.5 KB) — Visuella attack-, träff- och partikelanimationer.
* **Skärmar & Överlägg:**
  * `PathChoiceScreen.java` (14.2 KB), `GameDialogs.java` (13.0 KB), `ShopScreen.java` (11.7 KB), `UIUtils.java` (10.6 KB), `BossRelicRewardScreen.java` (8.8 KB), `TutorialScreen.java` (8.4 KB), `ArenaAtmosphereEffect.java` (8.0 KB), `DodgeCashInScreen.java` (8.0 KB), `MechanicsOverlay.java` (7.2 KB), `CardDraftScreen.java` (5.2 KB), `StartScreen.java` (4.5 KB), `VictoryOverlay.java` (4.4 KB), `SpriteLoader.java` (3.6 KB), `RestScreen.java` (2.3 KB), `DevLauncherConfig.java` (1.6 KB), `GameOverScreen.java` (1.0 KB).

---

## 4. Exakta Resurssökvägar (`src/main/resources/`)

* **Bakgrunder (`images/backgrounds/`):**
  * Act 1: `bg_forest.png`, `bg_forestboss.png`
  * Act 2: `bg_ocean.png`, `bg_oceanboss.png`
  * Act 3: `bg_forge.png`, `bg_forgeboss.png` *(legacy: `bg_act3.png`)*
  * Act 4: `bg_space.png`, `bg_spaceboss.png`
  * Kommande/Alternativa biotoper: `bg_mountain.png`, `bg_temple.png`, `bg_templeboss.png`
  * Övriga: `bg_title.png`, `bg_shop.jpg`, `bg_rest.jpg`
* **Hjältar (`images/hero/`):** `hero_act1.png`, `hero_act2.png`, `hero_act3.png`, `hero_act4.png`
* **Fiender (`images/enemies/`):** `raptor.png`, `sabretooth.png`, `primalbear.png`, `ankylosaurus.png`, `lionfish.png`, `moray.png`, `razorcrab.png`, `anglerfish.png`, `clockwork_scarab.png`, `brass_sentinel.png`, `arch_mechanic.png`, `forge_colossus.png`, `starpangolin.png`, `nebulamantis.png`, `astraloctopus.png`, `starfiredragon.png`
* **Kort (`images/cards/`):** `card_back.png`, `cat_attack.jpg`, `cat_block.jpg`, `cat_combo.jpg`, `cat_poison.jpg`, `cat_utility.jpg`, `icon_draw.png`
* **Ikoner (`images/icons/`):** `icon_armor.png`, `icon_attack.png`, `icon_backpack.png`, `icon_block.png`, `icon_dodge.png`, `icon_end_turn.png`, `icon_energy.png`, `icon_heart.png`, `icon_poison.png`, `icon_poison_res.png`, `icon_shieldbash.png`, `tier_1.png`, `tier_2.png`, `tier_3.png`, `tier_elite.png`, `tier_elite_plus.png`, samt `item_*.png`
* **Vägval (`images/paths/`):** `path_battle.png`, `path_elite.png`, `path_boss.png`, `path_rest.png`, `path_shop.png`
* **Ljud (`sounds/`):** `attack.wav`, `bgm_act1.wav`, `bgm_act1_boss.wav`, `bgm_act2.wav`, `bgm_act2_boss.wav`, `bgm_act3.wav`, `bgm_act3_boss.wav`, `bgm_act4.wav`, `bgm_act4_boss.wav`, `bgm_title.wav`, `block.wav`, `card_fan.wav`, `card_hover.wav`, `card_pick.wav`, `coin.wav`, `dodge.wav`, `energy.wav`, `heal.wav`, `hit.wav`, `poison.wav`, `rainthunder.wav`, `rest.wav`, `shop.wav`, `victory.wav`

---

## 5. Arkitektur- & Arbetsregler för AI
1. **Separation of Concerns:** Rör aldrig spellogik i `model/` vid rena UI-/layoutändringar i `ui/`. Låt aldrig JavaFX-klasser läcka in i `model/`.
2. **Klassernas storleksgräns (~300–350 rader / max ~15 KB):** Undvik att göra redan stora filer (`CombatController`, `CombatArenaComponents`, `CardView`, `CombatAnimator`, `Player`) ännu större. Vid nya funktioner i dessa: föreslå och bryt ut ny logik/UI till fokuserade hjälpklasser.
3. **Skalbarhet mot Steg 2 & 3 (Inga återvändsgränder):** Bygg all akt-, fiende- och belöningslogik datadrivet (via `ActTheme`, `EnemyType`, `EncounterLogic`) så att framtida alternativa biotoper, akt-debuffs och upplåsbara elitkort kan kopplas in utan dubbelarbete.
4. **Helhetsperspektiv vid balansering:** Vid frågor om balans, skalning eller builds (`Poison`, `Dodge`, `Armor`, `Attack`), analysera alltid samspelet mellan `CardType`, `EnemyType`, `Enemy` och `Player` över hela Act 1–4.
5. **Kompletta kodblock & exakta filnamn:** Använd endast verifierade resursnamn från listan ovan. Leverera alltid hela, kompileringsbara metoder eller filer utan platshållare (`// ...`).
6. **Pedagogisk design-sammanfattning:** Avsluta alltid kodändringar med en kortfattad punktlista på svenska som förklarar *vad* som ändrades, *varför* det förbättrar spelet (inklusive balanseffekt), och *vilka filer* som uppdaterades.
