# PROJECT_ARCHITECTURE.md — Evolution Ascendant

## 1. Översikt, Vision & Rollfördelning
* **Speltitel:** Evolution Ascendant (`first-game-turnbased-card`)
* **Genre:** Turbaserad roguelike deckbuilder med evolutions- och aktprogression
* **Tech Stack:** Java 25, JavaFX 21.0.6 (`javafx-controls`, `javafx-media`, `javafx-fxml`), Maven + `maven-shade-plugin`
* **Entry Points:** `Launcher.java` -> `HelloApplication.java` -> `GameUI.java` (samt `ui/DevLauncherConfig.java` för snabbtest av specifika akter, builds och skärmar)
* **Roller:** Användaren (30+ års spelvana från MOBA/WoW/RL, studerar mjukvarutestning) är **Game Director & Designer** (fokus på spelkänsla, builds, balans och vision). AI:n är **Lead Programmer & Systems Designer** (skriver komplett kod, bevakar arkitektur och sammanfattar design-/balanseffekter).

### Långsiktig Progression (3-stegsstruktur)
1. **Steg 1 — Standardläget v1.0 (Slutfört / Release-redo):** Act 1–4 (`Ocean` -> `Forest` -> `Forge` -> `Space`). Kärnmekanikerna (`Poison` med akt-skalat tak, `Dodge + Wind Strike` med Armor Shred, `Armor + Shield Bash`, `Attack/Combo`), strids-HUD, modulärt VFX-system (`CombatVfxEngine`), Shop med kontextuell Merchant-dialog (`NarrativeManager`), vägval, tutorial och in-game Codex är färdigställda.
2. **Steg 2 — Alternativa Biotoper & Magic/Elemental (Nästa fas):** Alternativa akter (`Temple`, `Mountain`) är förberedda i `Biome`, `ActTheme`, `ArenaAtmosphereEffect` och `EnemyType`. Byggs ut med akt-twists/debuffs, utökade fiendemekaniker samt **Magic / Elemental damage** (med arketyp-viktad draft eller fler kortval i `CardDraftScreen` så att kortpoolen aldrig späds ut för tunt).
3. **Steg 3 — Gauntlet / Ascension (Upplåses efter Steg 2):** Sammanhängande maraton-run genom Standard-akter -> Alternativa biotoper -> slutakt, där spelaren behåller sin kortlek och upplåsta elitkort.

### Designfilosofi: Organiska Hybrider framför Låsta Klasser
* Spelaren ska inte tvingas in i stela klasslås, utan kunna luta sig mot tre naturliga spelstilar — **Strength/Warrior** (förlåtande basförsvar, `Base Armor`, `Shield Bash`), **Agility/Rogue** (högt tempo, `Dodge + Wind Strike`, `Poison`, guld/consumables) och framtida **Intelligence/Mage** (uppbyggnad och urladdning under försvar) — samtidigt som kort, reliker och unika föremål (`Chainmail`, `Wind Cloak`, `Dragon Scale`, Boss Relics) belönar att man bygger **ovanliga men kraftfulla hybrider** utifrån vad runnen erbjuder.

---

## 2. Klassarkitektur (`src/main/java/se/william/firstgameturnbasedcard/`)

### Root & Ljud
* `GameUI.java` (~13.0 KB) — `StackPane`-rot med full-bleed innehållsyta, svävande halvgenomskinlig toppbar (`34 px` enhetliga glaskapslar: biotop-anpassad akt-badge, centrerad `LEVEL`- & nod-progresskapsel, `?`-Codex samt biotop-färgade volymreglage längst ut till höger) och scenbyten.
* `SoundManager.java` (~10.2 KB) — Synkroniserad `MediaPlayer`-hantering för bakgrundsmusik (`bgm_*` med säker `stopBgm()`-rensning utan överlapp), miljöljud och `AudioClip`-ljudeffekter (`.wav`) med `35 ms` anti-spam-cooldown på `CARD_HOVER`.

### `model/` (Ren spellogik — 100 % fri från JavaFX)
* `GameBalance.java` (~2.2 KB) — Centrala balanskonstanter, tak, akt-skalade poison-tak (`12 -> 16 -> 20 -> 25`) och shop-priser.
* `NarrativeManager.java` (~2.5 KB) — Datadriven dialog- och hintmotor (`getShopkeeperLine`) som reagerar på spelarens guld, låga HP, kommande akt-boss och aktuell biotop.
* `Player.java` (~12.0 KB) — Stats, skadeberäkning, `combatDodge` vs. `savedRunDodge` (för *Wind Strike* utan att förstöra *Dodge Cash-In*), end-of-turn poison, buffs, unika items (`Chainmail`, `Dragon Scale`, `Wind Cloak`), guld (`Gold`) och inventory.
* `CardEffectResolver.java` (~4.5 KB) — Utför korteffekter (`Shield Bash` med `2x Armor`, `Wind Strike` / `Gale Tempest` med Armor Shred, `Chitin Plating`, `Poison Catalyst`, `Poison Darts`, draw, energy, dodge, poison, damage).
* `CardType.java` (~11.5 KB) — Kortdefinitioner, kostnader, tiers (`STARTER` -> `TIER_3`, `ELITE`, `ELITE_EVOLVED`) och uppgraderingskedjor.
* `Enemy.java` (~12.8 KB) — Fiendeinstans, HP, `armorShred`-debuff, 6 intents (`ATTACK`, `POISON_ATTACK`, `DEFEND`, `BUFF_ARMOR`, `MULTI_STRIKE`, `HEAVY_STRIKE`), unika bossmönster (inkl. 2-poison purge vid `DEFEND`) och akt-begränsad gift-applicering.
* `EncounterLogic.java` (~6.0 KB) — Datadriven encounter-generering per `Biome` och nod (`MAX_ENEMIES_IN_COMBAT = 4`).
* `EnemyType.java` (~4.3 KB) — Fiendedefinitioner, basstats, `Poison Resistance`, `Biome` och `isElite`/`isBoss`.
* `Biome.java` (~1.2 KB) — Skiljer Standard-akterna (Steg 1) från Alternativa biotoper (Steg 2).
* `ActTheme.java` (~2.8 KB) — Kopplar `Biome` till bakgrunder, bossbakgrunder, musik och gradienter.
* `ItemType.java` (~3.2 KB) — Föremålsdefinitioner, priser och effekter (inkl. unika passiva föremål).
* `Deck.java` (~2.6 KB) — Kortlekshantering (draw, discard, shuffle).
* `ActiveBuff.java` (~0.7 KB) — Temporära buffar/debuffar i strid.

### `ui/` (JavaFX-vyer, animationer & kontroller)
* **Stridskontroll & Layout:**
  * `CombatController.java` (~11.5 KB) — Orkestrerar stridsflöde, kortspelande, kort-nedtoning/låsning under animation och synkad träff-feedback.
  * `CombatVfxEngine.java` (~14.5 KB) — GPU-vänlig 3-fas VFX-motor för kortupplösning, trefas-svärdssving runt hjaltet med huggspår (`Melee`), energipilar med chockvåg (`Ranged/Poison`), framstötande energisköld (`Shield Bash`), dynamisk färgtoning (`ColorAdjust` + `DropShadow`) av neutrala PNG-sprites samt förberedd `OVERHEAD_MAGIC`-profil inför Steg 2.
  * `CombatAnimator.java` (~8.5 KB) — Nod-animationer (`startIdleAnimation`, `playHeroLungeAnimation`, `playLungeAnimation`, `playShakeAnimation`) och flytande stridstext (`spawnFloatingText`, `spawnComboText`, `spawnPlayerCenterText`).
  * `CombatViewBuilder.java` (~17.5 KB) — Full-bleed 2D-arena med **Full-Art Intel-kort** (porträtt över hela kortytan, fullbreddsnamn, primärstats i övre hörnen, genomskinliga bottenpiller och tier-badges) centrerade 1:1 ovanför respektive figur med flimmerfri `1.45x` hover-zoom (`viewOrder` + fast `hitZone`), bottenjusterad stridslinje dikt an mot den halvgenomskinliga glas-bottenpanelen, frilagd Energy-/Deck-sektion och dubbelringade runda action-medaljonger (`END TURN`, `ITEMS`, `2X DODGE`).
  * `EnemyTurnExecutor.java` (~8.0 KB) — Exekverar fiendernas tursekvens, poison-ticks och intents.
  * `CombatArenaComponents.java` (~15.5 KB) — Hjälte-nod med mjuk 2-lagers kontur, slimmad topp (endast aktiva stridsbuffar), enradig glas-fotplatta med låst radhöjd (`27 px`), animerad **gyllene kristallkula för Energy** (dynamisk vätskenivå, spegelreflexer och stigande energibubblor), flimmerfri kort-solfjäder (`Fan Hand` med separata statiska `hitZones`) och draghög.
  * `EnemyArenaNode.java` (~11.8 KB) — Fiendenoder med 2-lagers kontur, slimmad topp (enbart Intent-bricka) samt glas-fotplatta med fast bredd och låst radhöjd (`27 px`) där `Armor` och `Block` alltid visas (kompletterat med kompakt `-Xt` `Armor Shred` och `Poison` vid `> 0`) så att samtliga fiender delar exakt samma marklinje.
  * `CardView.java` (~19.8 KB) — Visuell rendering av spelkort med halvgenomskinliga glasboxar (`rgba(14, 18, 30, 0.62)`), energi-orb, formler (`Wind Strike`, `Shield Bash`, `Chitin Plating`) och tiers.


* **Skärmar & Överlägg:**
  * `ShopScreen.java` (~15.5 KB) — Hyllbaserad butik med klickbar `MERCHANT'S WHISPER`-dialogruta (`NarrativeManager`), servicekort (`BURN CARD`, `UPGRADE TIER`, `LEAVE SHOP`) och flimmerfritt svävande infokort.
  * `VictoryOverlay.java` (~4.8 KB) — Halvgenomskinligt glas-överlägg (`rgba(14, 17, 29, 0.78)`) med guld-uppräkning, stat-piller och Elite-uppgraderingar.
  * `PathChoiceScreen.java` (~18.8 KB) — `StackPane`-vy med cirkulära glödande medaljonger, PNG-belöningsbadges, akt-tidslinje, klicklås (`selectionLocked`) och animerade fiende-/bossförhandsvisningar.
  * `TutorialScreen.java` (~12.7 KB) — 2-stegs interaktiv onboarding med klickbar stat-inspektör och `Skip Tutorial`.
  * `MechanicsOverlay.java` (~7.2 KB) — In-game Codex (`?`-knappen) med punktlistor och `GameBalance`-värden.
  * `UIUtils.java` (~13.0 KB) — Delade UI-fabriker, globala glaspanel-hjälpare (`getBiomePanelCss`, `getTranslucentPanelCss`, `getGlassPillCss`), rundad **glastub-HP-bar** med djup livsvätska, meniscus och långsamt svävande mikrobubblor, `createRichTooltipCard` och biotop-stilar.
  * `DevLauncherConfig.java` (~7.0 KB) — Snabbtest med `START_LEVEL`, `START_SCREEN` (`COMBAT`, `SHOP`, `PATH_CHOICE`, `CARD_DRAFT`, `DODGE_CASH_IN`, `BOSS_RELIC`, `REST`) och akt-skalade `TestBuild`-arktyper (`POISON`, `SHIELD_BASH`, `WIND_DODGE`, `TEMPO_COMBO`).
  * **Övriga:** `GameDialogs`, `BossRelicRewardScreen`, `ArenaAtmosphereEffect`, `DodgeCashInScreen`, `CardDraftScreen`, `StartScreen`, `SpriteLoader`, `RestScreen`, `GameOverScreen`.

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