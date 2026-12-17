# Utvecklingsplan & Sprint-backlog

## Pinned: Att göra härnäst
- [ ] **Shield bash kort** Ska ge tillbaka 50% block efter killing blow


## Sprint 1: Färdigställ Kärnloopen (Akt 1–4)
- [ ] **Akt 4 (Outer Space):** Lägg till 4 rymdfiender (inkl. boss) i `EnemyType.java` och ändra taket till akt 4 i `EncounterLogic.java`. Generera/lägg till porträtt i `resources/images/enemies/`.
- [ ] **Kortbelöningar:** Justera i `GameUI.handleBattleVictory()` hur ofta kortbelöningar ges (t.ex. efter Elite Battles eller var 3:e nivå, inte bara efter bossar).
- [ ] **Vägval (`PathChoiceScreen.java`):** Slumpa fram 2–3 vägval per steg istället för alla 4, och begränsa *Elite Battle* till steg 2 och 3 i varje akt.

## Sprint 2: Taktik, Visuellt & "Game Juice"
- [ ] **Enemy Intents & Abilities:** Visa ikoner över fienden i `CombatArenaComponents.java` för vad den tänker göra nästa runda (attack, block eller poison-förmåga).
- [ ] **Hjältens HUD (`CombatArenaComponents.java`):** Placera försvarsbrickorna (Dodge, Armor, Block) vertikalt vid sidan av hjälteporträttet.
- [ ] **Ljud & Effekter (`../SoundManager.java` & `CombatAnimator.java`):** Byt ut generiska ljud mot kategorispecifika ljudfiler + slumpad pitch-variation (`setRate`), samt lägg till Hero Lunge och Hit Flash vid träff.
- [ ] **Kortbilder:** Lägg till ikoner/bilder i `resources/images/cards/<cardtype_lowercase>.png`.

## Sprint 3: Balans, Kvalitet & Endless-läge
- [ ] **Speltesta:** Kör igenom hela Akt 1–4 och balansera guldpriser (skala priser och *Card Burn*-kostnad med akt/antal köp).
- [ ] **Nya kort & synergier:** Fyll på `TIER_2` och `TIER_3` i `CardType.java` (t.ex. kort som dubblar Poison eller behåller Block).
- [ ] **JUnit 5-tester (`src/test/java`):** Skriv automatiska tester för `Player.takeDamage()`, `Enemy.triggerPoison()`, `Deck` och `EncounterLogic`.
- [ ] **Ascension / Cosmic Loop:** Lägg till val efter Akt 4-bossen att fortsätta i en svårare loop (+HP/skada på fiender).

## Nästa mekaniska justering (Sprint 1)
- [ ] **Shield Bash – Block-återbäring vid Killing Blow:**
    - *Shield bash* (Tier 1) och *Reckless assault* (Tier 2) förbrukar fortfarande all nuvarande Block vid användning.
    - Om attacken dödar fienden (*killing blow*) återfår spelaren **50 %** (Tier 1) respektive **75 %** (Tier 2) av den förbrukade blocken. Gör kortet till ett taktiskt räknekort snarare än ren nödlösning.

## -------------------- Framtida idéer & Expansion (Post-1.0)---------------------------

### 1. Värld, Biotoper & Fiendevariation
- [ ] **Utbyggt Evolutionstema & Biotoper (2 miljöer per akt):**
    - Låt resan gå från havsbotten (*Hydrothermal Vents*) upp mot ytan (*Sunlit Reef/Shallows*), upp på land (*Desert* / *Jungle* / *Mountains*) och ut i rymden (*Outer Space*).
    - Slumpa mellan två biotoper per akt som styr både bakgrundsbild och fiendepool.
- [ ] **Stealth / Ambush-fiender (t.ex. Djungel):**
    - Fiender med lågt HP men hög attackskada som börjar striden i *Stealth* (kan inte väljas som mål av enskilda attacker förrän de har attackerat en gång).
- [ ] **Biotop-vandring & Mutationer (Cross-Biome Encounters):**
    - *Överlappning:* På högre svårighetsgrader kan fiender från angränsande biotoper dyka upp (t.ex. djuphavsvarelser på grundare vatten), vilket tvingar spelaren att bygga en mer mångsidig lek.
    - *Kosmiska/kaotiska mutationer:* Specialhändelser eller höga svårighetsgrader där arter muterar in i nya miljöer (t.ex. en *Stealth Space Crab*).
    - *Unika Mutationskort (Loot):* Besegra vandrande/muterade fiender för att låsa upp speciella hybridkort (t.ex. kombinationer av Armor + Poison eller belöningar för Dodge) som inte finns i den vanliga kortpoolen.
- [ ] **Guldätar-mekanik (*Gold Eater* på fiender):**
    - Fiender som börjar med låg attackskada men **äter upp** krediter (t.ex. 3–5g) vid oblockerad skada.
    - Guldet går inte att plundra tillbaka, utan omvandlas direkt till **permanent ökad attackskada** under resten av striden.
    - Tvingar spelaren till ett högt tempo (offra HP eller bränna Dodge-potions) och motverkar att man enkelt sparar ihop guld genom passivt försvar.

### 2. Belöningar & Taktiska Val
- [ ] **Elit-belöning (3-vägsval efter Elit-strid):**
    - Spelaren väljer en av tre belöningar:
        1. *Absorbera Eliten:* Få eliten som ett kraftfullt engångskort (gör en stor attack eller placeras som allierad sköld/*meat shield* på spelplanen som absorberar nästa slag).
        2. *Mindre permanent uppgradering:* T.ex. +Max HP, +Base Armor eller +Max Dodge Cap.
        3. *Krigsbyte:* En större summa krediter inför kommande butik.
- [ ] **Boss-belöning (Slumpade unika reliker):**
    - Utöver kortval får spelaren ett slumpat unikt föremål från en boss-pool med passiva effekter som formar spelstilen resten av rundan.
- [ ] **Taktisk "Scouting"-starthand (Akt 4 / Hög svårighetsgrad):**
    - Fiendekort läggs ut med baksidan uppåt vid stridsstart. Ett kort vänds upp i taget, och för varje fiende (upp till 3) får spelaren välja 1 valfritt kort ur sin lek till starthanden innan resterande kort dras slumpvis upp till 5.

### 3. Progression & Svårighetsgrader
- [ ] **Sammanhängande Progression (Ascension-trappa i `progress.json`):**
    - Ett enhetligt system (inga splittrade spellägen) där avklarade rundor låser upp nästa svårighetsgrad och sparas lokalt.
    - *Visuellt skifte & balans:* Gå från ljus och färgglad ton (*Easy*) till mörkare och mer hotfull estetik på högre nivåer. Skala fienders HP/skada procentuellt (undvik platt damage reduction så att lågkostnadskort förblir spelbara).
- [ ] **Hemligt Nyckel-item i Butiken (True Ending / Sista svårighetsgraden):**
    - Lägg till ett mycket dyrt unikt föremål i butiken (t.ex. *Ascension Core* / *Cosmic Key*).
    - Kräver att spelaren snålar med guld och avstår från potions under rundan för att ha råd innan slutbossen — fungerar som en självvald "Hard Mode"-utmaning som låser upp den högsta svårighetsgraden vid vinst.
