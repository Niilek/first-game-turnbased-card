# PROJECT_ARCHITECTURE.md — Evolution Ascendant

## 1. Översikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter, builds och skärmar)
* **Roller:** Användaren (30+ års spelvana från MOBA/WoW/RL, studerar mjukvarutestning) är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver komplett kod, bevakar arkitektur och sammanfattar design-/balanseffekter).

### Långsiktig Progression & Framtida Klass-struktur
1. **Steg 1 — Grundkampanjen (Act 1–4, 16 nivåer):** Kärnmekanikerna (`Poison` med akt-skalat tak & dynamisk per-stack tick-resistans, `Dodge + Wind Strike` med 2–3t Armor Shred, `Armor + Iron Fortification + Bulwark Stance + Shield Bash`, negativ Armor ner till `-5` och `Attack/Combo`), isolerade Elites, unika bossmekaniker, strids-HUD, modulärt VFX-system (`CombatVfxEngine`), Shop med kontextuell Merchant-dialog (`NarrativeManager`), Victory Shop efter bossar, vägval, tutorial och in-game Codex.
2. **Steg 2 — Spelarklasser & Alternativa Biotoper:**
* **3 Klasser (Warrior, Rogue, Shaman):** Spelaren väljer klass vid start av grundkampanjen (Act 1–4) och låser upp varje klarad klass inför nästa spelläge.
* **Alternativa Biotoper (Act 1–4B):** Låses upp när samtliga tre klasser klarat grundkampanjen. Svårare akter (`Temple`, `Mountain` m.fl.) med nya mekaniker (t.ex. `Stealth`, utökade Elite-twists och nya bossar).
3. **Steg 3 — Maratonläget (Gauntlet / Ascension):** Låses upp efter Alternativa Biotoper. Startar direkt i de alternativa biotoperna (Act 1–4B) och fortsätter därefter in i en ny, svår slutbiotop (t.ex. `Space` / kosmisk final med `TIER_4`-kort) och en sista slutgiltig boss.

---

## 2. Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~13.5 KB) — `StackPane`-rot med full-bleed innehållsyta, svävande halvgenomskinlig toppbar och scenbyten (inkl. `showPostBossShopScreen` efter besegrad boss samt förberedande Rest/Shop inför strid 3).
* `SoundManager.java` (~10.2 KB) — Synkroniserad `MediaPlayer`-hantering för bakgrundsmusik (`bgm_*` med säker `stopBgm()`-rensning utan överlapp), miljöljud och `AudioClip`-ljudeffekter (`.wav`) med `35 ms` anti-spam-cooldown på `CARD_HOVER`.

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `GameBalance.java` (~3.8 KB) — Central sanningskälla för samtliga balanskonstanter, tak, Dodge Cash-In-kostnader (`20 %` starttak, `15 %` golvtak), Finisher-kvoter & debuff-trösklar (`Wind Strike`, `Shield Bash`, `Iron Fortification`), vinstbelöningar, akt-skalade poison-tak (`12 -> 16 -> 20 -> 25`), dynamisk fiende-resistans per Armor (`+10 %`), Ring of Regeneration-rundor och shop-priser.
* `NarrativeManager.java` (~2.5 KB) — Datadriven dialog- och hintmotor (`getShopkeeperLine`) som reagerar på spelarens guld, låga HP, kommande akt-boss och aktuell biotop.
* `Player.java` (~13.8 KB) — Stats, skadeberäkning, `combatDodge` vs. `savedRunDodge`, end-of-turn poison, buffs (inkl. flerrundors start-of-turn Block via `addMultiTurnBlockBuff`), `nextTurnCardBlockBonus` (`Bulwark stance`), `combatTurnCount` (`Ring of regeneration`), unika items (`Chainmail`, `Dragon scale`, `Wind cloak`, `Ring of regeneration`), guld (`Gold`) och inventory.
* `CardEffectResolver.java` (~6.5 KB) — Utför korteffekter (`Shield Bash` `1E` med `65 % Block + 1x Armor` + `2–3t` Armor Shred + `40 %` kill-refund; `Reckless Assault` `80 % Block + 1.5x Armor` + `3t` Armor Shred + `50 %` kill-refund; `Wind Strike` `3 + 50 % Dodge` / `Gale Tempest` `5 + 75 % Dodge` med `2–3t` Armor Shred; `Iron/Aegis Fortification` `+4/+6 Block` i `3t`; `Bulwark Stance`; `Juggernaut Slam`; `Zephyr Dance`; `Poison Catalyst`; `Poison Darts`; Elite-bonuseffekter; draw och energy).
* `CardType.java` (~13.4 KB) — Fast, strukturerad kortmatris (`STARTER` -> `TIER_3`, reserverad `TIER_4`, `ELITE`, `ELITE_EVOLVED`, inklusive `UTILITY_FORTIFY_1` & `UTILITY_FORTIFY_2`) och uppgraderingskedjor.
* `Enemy.java` (~14.8 KB) — Fiendeinstans, HP, `armorShred`-debuff med stöd för negativ Armor ner till `-5` (`+1` extra skada per minuspoäng), 6 intents, unika bossmönster (`Anglerfish`, `Ankylosaurus`, `Forge colossus`, `Starfire dragon`), skräddarsydda Elite-mönster, 100 % gift-applicering upp till akt-tak samt individuell rullning per stack mot dynamisk `Poison Resistance` (`base + positiveArmor * 10 %`) vid turstart.
* `EncounterLogic.java` (~6.2 KB) — Datadriven encounter-generering per `Biome` och nod (`MAX_ENEMIES_IN_COMBAT = 4`), med isolerade Elite-strider (`Elite + 1 vanlig följeslagare`) och ren vanlig fiendepool.
* `EnemyType.java` (~4.8 KB) — Fiendedefinitioner (inkl. `Electric eel`, `Venom viper`, `Steam hound`, `Void stalker`), basstats, `Poison Resistance`, `Biome` och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.8 KB) — Kopplar `Biome` till bakgrunder, bossbakgrunder, musik och gradienter.
* `ItemType.java` (~3.4 KB) — Föremålsdefinitioner, priser och effekter (inkl. `REGEN_GEAR` / `Ring of regeneration`).
* `Deck.java` (~3.2 KB) — Kortlekshantering (draw, discard, shuffle) samt akt-viktad kortdraft (`offerWeightedCardReward`).
* `ActiveBuff.java` (~0.7 KB) — Temporära buffar/debuffar i strid (hanterar `ARMOR`, `ENERGY`, `DODGE` och `BLOCK`).

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll, Prestanda & Animationer:**
  * `CombatController.java` — Stridsloop, animationslås med watchdog och tydlig stridsfeedback.
  * `CombatVfxEngine.java` — Modulärt VFX-system för kortkast, närstrid, projektil, sköldstöt och magi.
  * `CombatAnimator.java` — Smidiga stridsanimationer utan synkrona CSS-omräkningar och med `sceneProperty()`-städning av oändliga animationer.
  * `CombatViewBuilder.java`, `EnemyTurnExecutor.java` (visar både utdelad Poison-skada och antal motståndna stacks i banner och flytande text vid turstart), `CombatArenaComponents.java`, `EnemyArenaNode.java` (med solida träffytor och separata stat-/intent-tooltips), `CardView.java`.
* **Skärmar, Resurscache & Överlägg:**
  * `UIUtils.java` — Global `ConcurrentHashMap`-bildcache (`@full` / `@bg` för knivskarp grafik utan *humongous object*-minnesläckor), flimmerfri `attachRichTooltip` med `setOnShown`-offset och livscykelstädning av HP-bar-animationer.
  * `ArenaAtmosphereEffect.java` — Biotopspecifika väder-/partikeleffekter med automatisk `sceneProperty()`-nedstängning vid scenbyte.
  * `ShopScreen.java` (~16.0 KB) — Hyllbaserad butik med `MERCHANT'S WHISPER`, servicekort (`BURN CARD`, `UPGRADE TIER`, `LEAVE SHOP`), vitrinskåp med 4 unika reliker (inkl. `Ring of regeneration`), solida träffytor (`setPickOnBounds(true)`) och sidoplacerat flimmerfritt infokort.
  * `PathChoiceScreen.java` (~18.8 KB), `DodgeCashInScreen.java` (~9.5 KB), `CardDraftScreen.java` (~5.2 KB), `BossRelicRewardScreen.java` (~9.4 KB), `VictoryOverlay.java` (~4.8 KB), `RestScreen.java` (~3.4 KB), `TutorialScreen.java`, `MechanicsOverlay.java`, `DevLauncherConfig.java`, `GameDialogs.java`, `StartScreen.java`, `SpriteLoader.java`, `GameOverScreen.java`.

---

## 3. UI-anropskedjor & Beroendekarta

### A. Övergripande Skärmflöde (`GameUI`)
* `StartScreen` / `DevLauncherConfig` -> `TutorialScreen` -> `CardDraftScreen` (3 startval) -> `CombatController.startNextBattle()`
* **Efter strid (`CombatController` -> `GameUI.handleBattleVictory()`):**
  * `VictoryOverlay` -> *(om Dodge >= 15)* `DodgeCashInScreen` -> `CardDraftScreen` -> *(om Boss)* `BossRelicRewardScreen` -> `ShopScreen` *(Victory Shop)* -> `PathChoiceScreen`
* **Vägval (`PathChoiceScreen`):**
  * **Node 1 & 4:** `STANDARD BATTLE` / `ACT BOSS` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
  * **Node 2:** `STANDARD BATTLE` eller `ELITE BATTLE` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
  * **Node 3 (Förberedelse inför strid 3):** `CAMPFIRE REST` (`RestScreen`) eller `MERCHANT SHOP` (`ShopScreen`) -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`

---

## 4. Arbetsregler för AI
1. **Separation of Concerns:** Rör aldrig spellogik i `model/` vid rena UI-/layoutändringar i `ui/`. Låt aldrig JavaFX-klasser läcka in i `model/`.
2. **Centraliserad Balans:** Samtliga trösklar, kostnader, vinstbonusar och tak ska ligga i `GameBalance.java` och läsas därifrån av både `model/` och `ui/`.
3. **Klassernas storleksgräns (~300–350 rader):** Vid nya funktioner i större filer: bryt ut fokuserade hjälpklasser och behåll huvudklassens publika API-kontrakt intakt.
4. **Minnes- & Animationshygien i JavaFX:** Ladda aldrig bilder direkt via `new Image(...)` utan att gå genom `UIUtils.loadImageView(...)` (bildcachen). Samtliga `Animation.INDEFINITE`-övergångar och `Tooltip`-instanser måste kopplas till `sceneProperty()` för nedstängning när noden tas bort, och `applyCss()`/`layout()` får aldrig anropas manuellt mitt i stridsanimationer.
5. **Skalbarhet mot Steg 2 & 3:** Hårdkoda aldrig slutgiltiga "4-akts-tak" eller permanenta lek-resets. Bygg all akt-, klass-, fiende- och belöningslogik datadrivet via `Biome`, `ActTheme`, `EnemyType` och `EncounterLogic`.
6. **Kompletta kodblock & verifierade resurser:** Använd endast exakta sökvägar från `ASSETS_MANIFEST.md`. Leverera alltid hela, kompileringsbara filer eller metoder utan platshållare, följt av en kort pedagogisk design- och balanssammanfattning på svenska.
