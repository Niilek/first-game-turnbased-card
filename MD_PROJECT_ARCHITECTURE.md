# PROJECT_ARCHITECTURE.md — Evolution Ascendant

## 1. Översikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter, builds och skärmar)
* **Roller:** Användaren är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver komplett kod, bevakar arkitektur och sammanfattar design-/balanseffekter).

### Långsiktig Progression & Framtida Klass-struktur
1. **Steg 1 — Grundkampanjen (Act 1–4, 16 nivåer):** Kärnmekanikerna (`Poison` med akt-skalat tak, resistansrullning vid applicering sänkt av `Armor Shred` och `-2` decay per tur, `Dodge + Wind Strike` med stegvis `Weakened`-debuff, `Armor + stackbar Iron Fortification + Bulwark Stance + Shield Bash` med stegvis `Armor Shred`, negativ Armor ner till `-5` och `1E–4E` Attack/Combo-trappa där `TIER_3` är exklusiv för Shop Upgrade), isolerade Elites, fasbaserade bossmekaniker (bl.a. `Anglerfish` Fas 2 *Abyssal Lure*), allierade aura-effekter, strids-HUD (`HeroBuffBar` & intent-debuffs), modulärt VFX-system (`CombatVfxEngine`), Shop med kontextuell Merchant-dialog (`NarrativeManager`), Victory Shop efter bossar, vägval, tutorial och in-game Codex.
2. **Steg 2 — Spelarklasser & Alternativa Biotoper:**
  * **3 Klasser (Warrior, Rogue, Shaman):** Spelaren väljer klass vid start av grundkampanjen (Act 1–4) och låser upp varje klarad klass inför nästa spelläge.
  * **Alternativa Biotoper (Act 1–4B):** Låses upp när samtliga tre klasser klarat grundkampanjen. Svårare akter (`Temple`, `Mountain` m.fl.) med nya mekaniker (t.ex. `Stealth`, utökade Elite-twists och nya bossar som `Abyssal Leviathan`).
3. **Steg 3 — Maratonläget (Gauntlet / Ascension):** Låses upp efter Alternativa Biotoper. Startar direkt i de alternativa biotoperna (Act 1–4B) och fortsätter därefter in i en ny, svår slutbiotop (t.ex. `Space` / kosmisk final med `TIER_4`-kort) och en sista slutgiltig boss.

---

## 2. Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~13.5 KB) — `StackPane`-rot med full-bleed innehållsyta, svävande halvgenomskinlig toppbar och scenbyten (inkl. `showPostBossShopScreen` efter besegrad boss samt förberedande Rest/Shop inför strid 3).
* `SoundManager.java` (~10.2 KB) — Synkroniserad `MediaPlayer`-hantering för bakgrundsmusik (`bgm_*` med säker `stopBgm()`-rensning utan överlapp), miljöljud och `AudioClip`-ljudeffekter (`.wav`) med `35 ms` anti-spam-cooldown på `CARD_HOVER`.

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `GameBalance.java` (~5.4 KB) — Central sanningskälla för samtliga balanskonstanter, lek-tak (`MAX_*_CARDS_IN_DECK = 2`), Dodge Cash-In-kostnader (`20 %` starttak, `15 %` golvtak), defensiva Draw-kedjor (`Block + Draw` & `Dodge + Draw`), Finisher-kvoter & stegvisa debuff-trösklar (`Wind Strike` -> `Weakened`, `Shield Bash` -> `Armor Shred`), stackbar Fortification (`max 6t`), vinstbelöningar, akt-skalade poison-tak (`10 -> 13 -> 16 -> 20`), avklingning (`ENEMY_POISON_DECAY_PER_TURN = 2`), dynamisk fiende-resistans per Armor (`+10 %`), Ring of Regeneration-rundor och shop-priser.
* `NarrativeManager.java` (~2.5 KB) — Datadriven dialog- och hintmotor (`getShopkeeperLine`) som reagerar på spelarens guld, låga HP, kommande akt-boss och aktuell biotop.
* `Player.java` (~14.5 KB) — Stats, skadeberäkning, `combatDodge` vs. `savedRunDodge`, end-of-turn poison, buffs (inkl. stackbar flerrundors start-of-turn Block upp till `6` turer via `addMultiTurnBlockBuff`), `nextTurnCardBlockBonus` (`Bulwark stance`), `combatTurnCount` (`Ring of regeneration`), unika items (`Chainmail`, `Dragon scale`, `Wind cloak`, `Ring of regeneration`), guld (`Gold`) och inventory.
* `CardEffectResolver.java` (~7.8 KB) — Utför korteffekter (`Shield Bash` `1E` med `50 % Block + 1x Armor` + stegvis `-1` till `-3` Armor Shred `1–3t` + `40 %` kill-refund; `Reckless Assault` `65 % Block + 1x Armor` + stegvis `-1` till `-4` Armor Shred `1–3t` + `50 %` kill-refund; `Wind Strike` `3 + 50 % Dodge` / `Gale Tempest` `5 + 75 % Dodge` med stegvis `Weakened` `-10 %` till `-25 %/-30 %` fiendeskada i `1–3t`; defensiva draw-kort `Block + Draw` och `Dodge + Draw`; `Iron/Aegis Fortification` `+4/+6 Block` i `3t`, stackbart upp till `6t`; `Bulwark Stance`; `Juggernaut Slam`; `Zephyr Dance`; `Poison Catalyst`; `Poison Darts`; Elite-bonuseffekter; draw och energy).
* `CardType.java` (~14.8 KB) — Strukturerad kortmatris (`STARTER` 12 baskort -> `TIER_3`, reserverad `TIER_4`, `ELITE`, `ELITE_EVOLVED`), `1E -> 2E -> 3E -> 4E` energitrappa för baskort, kedjeklassificering (`isEnergyChainCard`, `isBlockDrawChainCard`, `isDodgeDrawChainCard`, `isShieldBashChainCard`, `isWindStrikeChainCard`) och uppgraderingskedjor.
* `Enemy.java` (~17.2 KB) — Fiendeinstans, HP, fasövergångar (`shouldTriggerSubmergePhase`, `enterSubmergePhase`, `surfaceFromAbyss` med egen `lureHp`-mätare, `lureChargeStacks` och `getSpriteKey()`/`getDisplayName()`), `getDamageAuraBonus()`, `armorShred`-debuff ner till `-5` (som både ökar fysisk skada och sänker `getEffectivePoisonResistance()`), `weakened`-debuff (`weakenedPercent`/`weakenedTurns`), per-stack resistansrullning vid giftapplicering (`applyPoison`) samt garanterad true damage med `-2` decay vid turstart (`triggerPoison`).
* `EncounterLogic.java` (~7.0 KB) — Datadriven encounter-generering per `Biome` och nod (`MAX_ENEMIES_IN_COMBAT = 4`), filtrerar bort `spawnOnly`-fiender från vanliga strider, hanterar solo-bossstart för `Anglerfish` samt `spawnAnglerfishLureAdds()` (`Abyssal jelly` + `Luminous minnow`) och `getAllyDamageAuraBonus()`.
* `EnemyType.java` (~5.2 KB) — Fiendedefinitioner (inkl. `Abyssal jelly` och `Luminous minnow` med `spawnOnly = true`), basstats, `Poison Resistance`, `Biome` och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.8 KB) — Kopplar `Biome` till bakgrunder, bossbakgrunder, musik och gradienter.
* `ItemType.java` (~3.4 KB) — Föremålsdefinitioner, priser och effekter (inkl. `REGEN_GEAR` / `Ring of regeneration`).
* `Deck.java` (~4.5 KB) — Kortlekshantering (12 rena startkort, draw, discard, shuffle), lek-takskontroll (`isCappedInDeck` med max `2` kort per kedja) samt akt-viktad kortdraft (`offerStartingDraft` och `offerWeightedCardReward` med max `1` utility-val per draft; `TIER_3` är låst exklusivt till Shop `UPGRADE TIER`).
* `ActiveBuff.java` (~1.0 KB) — Temporära buffar/debuffar i strid (hanterar `ARMOR`, `ENERGY`, `DODGE` och stackbar `BLOCK` via `stackWith`).

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll, Prestanda & Animationer:**
  * `CombatController.java` — Stridsloop, fasövergångskontroll (`shouldTriggerSubmergePhase` -> `spawnAnglerfishLureAdds`), feedback på giftresistans vid applicering och animationslås.
  * `CombatVfxEngine.java` — Modulärt VFX-system för kortkast, närstrid, projektil, sköldstöt och magi.
  * `CombatAnimator.java` — Smidiga stridsanimationer, `2.45s` flytande skade-/status-badges med vertikal anti-överlappningsstagger (`existing * 42px`) och `sceneProperty()`-städning.
  * `CombatViewBuilder.java`, `EnemyTurnExecutor.java` (hanterar `LURE_CHARGE`, aura-bonusar i skadeutdelning och `160ms` stagger på sekundära gifttexter), `CombatArenaComponents.java`, `HeroBuffBar.java` (kompakt ikonrad ovanför hjälten med grön uppåtpil och kvarvarande rundor), `EnemyArenaNode.java` (visar `LURE: X/Y HP` och `Charge +3` vid submerged bossfas samt `Weakened`-, `Armor Shred`- och `+1 Ally Dmg`-badges), `CardView.java` (ikonrader för defensiva draw-kort och stegvisa finisher-debuffar).
* **Skärmar, Resurscache & Överlägg:**
  * `UIUtils.java` — Global `ConcurrentHashMap`-bildcache (`@full` / `@bg` för knivskarp grafik utan *humongous object*-minnesläckor), flimmerfri `attachRichTooltip` med `setOnShown`-offset och livscykelstädning av HP-bar-animationer.
  * `ArenaAtmosphereEffect.java` — Biotopspecifika väder-/partikeleffekter med automatisk `sceneProperty()`-nedstängning vid scenbyte.
  * `ShopScreen.java` (~16.0 KB) — Hyllbaserad butik med `MERCHANT'S WHISPER`, servicekort (`BURN CARD`, `UPGRADE TIER` som enda väg till `TIER_3`, `LEAVE SHOP`), vitrinskåp med 4 unika reliker (inkl. `Ring of regeneration`), solida träffytor och sidoplacerat flimmerfritt infokort.
  * `PathChoiceScreen.java` (~18.8 KB), `DodgeCashInScreen.java` (~9.5 KB), `CardDraftScreen.java` (~5.2 KB), `BossRelicRewardScreen.java` (~9.4 KB), `VictoryOverlay.java` (~4.8 KB), `RestScreen.java` (~3.4 KB), `TutorialScreen.java`, `MechanicsOverlay.java`, `DevLauncherConfig.java`, `GameDialogs.java`, `StartScreen.java`, `SpriteLoader.java`, `GameOverScreen.java`.

---

## 3. UI-anropskedjor & Beroendekarta

### A. Övergripande Skärmflöde (`GameUI`)
* `StartScreen` / `DevLauncherConfig` -> `TutorialScreen` -> `CardDraftScreen` (3 startval, max 1 utility) -> `CombatController.startNextBattle()`
* **Efter strid (`CombatController` -> `GameUI.handleBattleVictory()`):**
  * `VictoryOverlay` -> *(om Dodge >= 15)* `DodgeCashInScreen` -> `CardDraftScreen` -> *(om Boss)* `BossRelicRewardScreen` -> `ShopScreen` *(Victory Shop)* -> `PathChoiceScreen`
* **Vägval (`PathChoiceScreen`):**
  * **Node 1 & 4:** `STANDARD BATTLE` / `ACT BOSS` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
  * **Node 2:** `STANDARD BATTLE` eller `ELITE BATTLE` -> `encounter.lvlIncrease()` -> `CombatController.startNextBattle()`
    • Node 3 (Förberedelse inför strid 3): CAMPFIRE REST (RestScreen) eller MERCHANT SHOP (ShopScreen) -> encounter.lvlIncrease() -> CombatController.startNextBattle()

4. Arbetsregler för AI

1. Separation of Concerns: Rör aldrig spellogik i model/ vid rena UI-/layoutändringar i ui/. Låt aldrig JavaFX-klasser läcka in i model/.
2. Centraliserad Balans: Samtliga trösklar, kostnader, vinstbonusar, lek-tak och debuff-steg ska ligga i GameBalance.java och läsas därifrån av både model/ och ui/.
3. Klassernas storleksgräns (~300–350 rader): Vid nya funktioner i större filer: bryt ut fokuserade hjälpklasser och behåll huvudklassens publika API-kontrakt intakt.
4. Minnes- & Animationshygien i JavaFX: Ladda aldrig bilder direkt via new Image(...) utan att gå genom UIUtils.loadImageView(...) (bildcachen). Samtliga Animation.INDEFINITE-övergångar och Tooltip-instanser måste kopplas till sceneProperty() för nedstängning när noden tas bort, och applyCss()/layout() får aldrig anropas manuellt mitt i stridsanimationer.
5. Skalbarhet mot Steg 2 & 3: Hårdkoda aldrig slutgiltiga "4-akts-tak" eller permanenta lek-resets. Bygg all akt-, klass-, fiende- och belöningslogik datadrivet via Biome, ActTheme, EnemyType och EncounterLogic.
6. Kodleverans: Leverera kompletta, kompileringsbara kodblock direkt i chatten (eller fokuserade metoder vid mindre ändringar) utan platshållare, följt av en kort pedagogisk design- och balanssammanfattning på svenska.
