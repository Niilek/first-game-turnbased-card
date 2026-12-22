# GAME_BALANCE.md — Evolution Ascendant

## 1. Spelarens Kärnsystem & Resurser (`GameBalance.java` / `Player.java`)
* **Grundvärden:** Start-HP `30`, Start-Energi `3` (max `8`), Start-Max-Dodge: `20 %` (absolut tak `60 %`), Max-Armor `50`.
* **Stridsparametrar (`EncounterLogic.java`):** Max **`4` fiender** samtidigt i strid (`MAX_ENEMIES_IN_COMBAT = 4`), CP-budget `3 + (level / 2)`.
  * **Elite-isolering & Vinstbonus (`VictoryOverlay.java`):** Elite-fiender dyker **enbart** upp när spelaren aktivt väljer Elite-noden (`level % 4 == 2`), aldrig i vanliga strider. I Elite-strider kombineras aktens unika Elite med `1` utvald vanlig följeslagare (minion) från samma akt. En Elite-seger ger **`+60 %` guld**, **`+5 Max HP`** permanent samt ett garanterat **Elite-kort** (permanent Base Armor måste köpas i butiken eller väljas som Boss-relik).
* **Försvarslager & Offermekaniker:**
  * **Dodge (Evade, Cash-In & Wind Strike):**
    * Slumpchans att helt undvika inkommande fysiska attacker och gift-applicering. Sparad meta-dodge (`savedRunDodge`) ökar med `+5 %` per vunnen strid (upp till `maxDodge`) och kan växlas in via `DodgeCashInScreen` (när Dodge >= `15 %`), vilket sänker `savedRunDodge` ner till `baseDodge`-golvet inför kommande strider.
    * **Strids-Dodge vs. Sparad Dodge:** Spelaren kan bygga upp strids-dodge via kort (`Shadow step`, `Phantom veil`, `Zephyr dance`, `Feint/Agile/Phantom draw`). Offerkort (**Wind strike** `1 Energy` / **Gale tempest** `1 Energy`) förbrukar spelarens strids-dodge ner till `baseDodge` för att göra **`3 + 50 % av offrad Dodge`** skada (Tier 2: **`5 + 75 % av offrad Dodge`**) och applicera **`Weakened`** (sänker fiendens attackskada i steg baserat på offrad Dodge: `< 8 %` -> **`-10 %` i `1` tur**; `8–14 %` -> **`-20 %` i `2` turer**; `>= 15 %` -> **`-25 %` i `3` turer**, Tier 2 **`-30 %` i `3` turer**), **utan** att förstöra sparad meta-dodge för *Dodge Cash-In* efter striden.
  * **Dodge Cash-In (`DodgeCashInScreen.java` — styrd av `GameBalance.java`):**
    * **`15 %` Dodge:** `+5 % Permanent Base Dodge` (upp till Cash-In-taket **`15 %`**, vilket säkerställer att det alltid krävs minst 1 vunnen strid för att nå `20 %`-taket igen; kan höjas ytterligare via `Wind cloak` och `Zephyr Swiftness`).
    * **`20 %` Dodge:** `+10 % Max Dodge Cap` (upp till `60 %` — krävs från starttaket `20 %` för att nå `25 %`-belöningarna).
    * **`25 %` Dodge:** Lås upp **`2x Dodge Boost`** (aktiv förmåga, 1 gång per strid).
    * **`25 %` Dodge:** `+1 Permanent Base Energy` (max **`1` uppgradering** per run via Dodge Cash-In).
  * **Block (Temporary Shield):** Nollställs varje tur. Absorberar direkt skada och förbrukas av `Shield bash` / `Reckless assault`.
  * **Armor (Permanent Reduction, Negative Armor & Poison Res):**
    * Långvarig skadereduktion som dras efter Block och ger spelaren **`20 % Poison Resistance` per poäng** (max `75 %`).
    * **Negativ Armor på fiender (`min -5`):** Armor Shred (`Shield bash`, `Reckless assault`, `Clockwork Wrench`) kan driva en fiendes effektiva Armor ner till **`-5`**, vilket gör att efterföljande fysiska attacker utdelar **`+1` extra skada per minuspoäng** och sänker fiendens effektiva Poison Resistance (`-10 %` per poäng).
    * **Armor- & Preparation-kort:** `Chitin plating` (`2E`: `5–6 Block` + `+1 Armor`), `Iron carapace` (`2E`: `8–10 Block` + `+2 Armor`), `Iron fortification` (`1E`, Tier 1: `+4 Block` i starten av dina nästa `3` turer; Tier 2 `Aegis fortification`: `+6 Block` i `3` turer — varaktigheten stackar upp till **max `6` turer**), `Bulwark stance` (`1E`: `4 Block` + ger `+4 extra Block` på alla `Block`- och `Combo`-kort nästa tur) samt `Juggernaut slam` (`2E`, Tier 3: `+2 Armor` och gör `3x Armor` skada utan att offra Block).
    * **Shield Bash-synergi (`Armor Shred`):** `Shield bash` (`1 Energy`) förbrukar all Block och gör **`50 % av förbrukad Block + 1x Armor`** skada, ger **`40 %` Block-återbetalning** vid Killing Blow samt stegvis **Armor Shred** (`< 6 Block` -> **`-1 Armor` i `1` tur**; `6–11 Block` -> **`-2 Armor` i `2` turer**; `>= 12 Block` -> **`-3 Armor` i `3` turer**). Tier 2 (`Reckless assault`, `1 Energy`) gör **`65 % av förbrukad Block + 1x Armor`** skada, ger **`50 %` Block-återbetalning** vid Killing Blow samt stegvis **Armor Shred** (`-1` / `-3` / **`-4 Armor`** i `1–3` turer).
* **Poison-mekanik:**
  * **På spelaren:** Gift tickar i **slutet av spelarens egen tur** (`Player.endTurn()`) och minskar med `1` (max `20` stacks). Kan **inte** dodgas när det väl ligger i blodet.
  * **Mot fiendens `POISON_ATTACK`:** `Dodge` stoppar allt gift; full `Block` (0 HP-skada) **halverar** gift-stacksen; oblockad träff applicerar fullt gift (**`3`** i Act 1, **`4`** i Act 2, **`5`** i Act 3–4), som sedan prövas mot spelarens `Armor`-resistans.
  * **På fiender (Resistans vid applicering, synergi med `Armor Shred` & `-2` decay):**
    * **Applicering (`Enemy.applyPoison`):** Varje ny gift-stack rullas individuellt vid träff mot fiendens aktuella totalresistans (`basresistans + (effektiv Armor × 10 %)`, klämd mellan `0 %` och `75 %`) upp till aktens stack-tak (**`10` i Act 1 -> `13` i Act 2 -> `16` i Act 3 -> `20` i Act 4**; `Venom burst` / Catalyst tillåter `+5` över aktens tak). När `Armor Shred` sänker fiendens Armor sjunker även dess Poison Resistance i samma runda, vilket öppnar ett taktiskt fönster för tunga giftkort.
    * **Garanterad Tick & Snabbare Avklingning (`Enemy.triggerPoison`):** De stacks som väl fastnar utdelar **100 % garanterad true damage** vid början av fiendens tur (ignorerar Block & Armor) och klingar därefter av med **`-2` stacks per tur** (`ENEMY_POISON_DECAY_PER_TURN = 2`), vilket belönar aktivt underhåll snarare än passivt sköldpaddsspel.

---

## 2. Kortmatris, Lek-tak & Kortdragning (`CardType.java` / `Deck.java`)
* **Startlek (12 kort) & Handstorlek:** Spelaren startar med `2x` av varje Attack-, Block- och Combo-kort i `STARTER` (**`12` rena baskort, `0` utility-kort vid start**). Spelaren drar **`5` kort** vid varje turs start och kastar ospelade kort vid rundans slut (`discardPile`).
* **Lek-tak (Max `2` kopior per kedja i leken):**
  * Fem nyckelkedjor är begränsade till **max `2` kopior per kedja** i spelarens lek (`Deck.isCappedInDeck`): **Energy-kedjan**, **Block + Draw-kedjan**, **Dodge + Draw-kedjan**, **Shield Bash-kedjan** och **Wind Strike-kedjan**. Dessutom erbjuds högst **`1` utility-kort** (Energy/Draw) per kortdraft (inklusive startdraften).
* **Tydlig `1E -> 2E -> 3E -> 4E` Energiskala för Baskort:**
  * **Attack:** `Quick blows` (`1E`: `3–5`) -> `Solid blows` (`2E`: `6–9`) -> `Heavy blows` (`3E`, Tier 1: `10–13`) -> `Crushing strike` (`4E`, Tier 2: `14–18`) -> `Cosmic annihilation` (`4E`, Tier 3: `18–22`).
  * **Block:** `Quick block` (`1E`: `4–5`) -> `Solid block` (`2E`: `7–9`) -> `Heavy block` (`3E`, Tier 1: `11–14`) -> `Fortress wall` (`4E`, Tier 2: `15–19`) -> `Aegis barrier` (`4E`, Tier 3: `20–24`).
  * **Combo:** `Quick combo` (`1E`: `2–3 / 2`) -> `Solid combo` (`2E`: `4–6 / 4`) -> `Heavy combo` (`3E`, Tier 1: `6–8 / 5–7`) -> `Apex assault` (`4E`, Tier 2: `10–12 / 9–11`) -> `Transcendent fury` (`4E`, Tier 3: `13–15 / 12–14`).
* **Defensiva Draw-kedjor (`1 Energy` — max `2` av varje i leken):**
  * **Block + Draw:** Tier 1 `Tactical draw` (`1E`: Draw `2` + `3 Block`) -> Tier 2 `Masterful draw` (`1E`: Draw `3` + `5 Block`) -> Tier 3 `Deep draw` (`1E`: Draw `4` + `7 Block`).
  * **Dodge + Draw:** Tier 1 `Feint draw` (`1E`: Draw `2` + `+4 % Combat Dodge`) -> Tier 2 `Agile draw` (`1E`: Draw `3` + `+6 % Combat Dodge`) -> Tier 3 `Phantom draw` (`1E`: Draw `4` + `+8 % Combat Dodge`).
* **Energy-kort (`0 Energy` — max `+1 Energy` per kort, max `2` i leken):**
  * Tier 1: `Adrenaline rush` (`0E`: `Energy +1 & Draw 1 card`) -> Tier 2: `Overdrive` (`0E`: `Energy +1 & Draw 2 cards`) -> Tier 3: `Astral surge` (`0E`: `Energy +1 & Draw 3 cards`).
* **`TIER_3` Exklusiv för Shop Upgrade (`Deck.rollTierForAct`):** Kort i `TIER_3` dyker **aldrig** upp i vanliga drafts eller boss-drafts (där rullas enbart `TIER_1` och `TIER_2`), utan låses upp exklusivt via **`UPGRADE TIER`** i butiken för att ge guld en tydlig lategame-funktion.
* **Elite-kort (Garanterat val efter Elite-strid):**
  * `Lionfish Spine` (`2E`): `6–8 Poison` + `5 Block` *(Evolved: `8–10 Poison` + `7 Block`)*
  * `Sabre Fang` (`2E`): `9–12 dmg` + `6 Block` + `+6 % Combat Dodge` *(Evolved: `12–16 dmg` + `8 Block` + `+9 % Combat Dodge`)*
  * `Clockwork Wrench` (`2E`): `11–14 dmg` + `7 Block` + `-2 Enemy Armor (3t)` *(Evolved: `15–19 dmg` + `9 Block` + `-3 Enemy Armor (3t)`)*
  * `Mantis Scythe` (`3E`): `18–23 dmg` + `8 Block` + `Draw 1 card` *(Evolved: `23–29 dmg` + `10 Block` + `Draw 2 cards`)*

---

## 3. Akt-rosters, Resistanser & Fasbaserade Bossmönster (`EnemyType.java` / `Enemy.java`)
*(Notera: Nedan anges fiendens **basresistans** mot Poison; vid applicering tillkommer **`+10 %` dynamisk Poison Resistance per poäng effektiv Armor** klämd mellan `0 %` och `75 %`.)*
* **Act 1 (`Biome.OCEAN`):**
  * Vanliga: `Razor crab` (`13 HP`, `1 Armor`, `2 Block`, `2–4 dmg`), `Moray` (`10 HP`, `3–5 dmg`, `15 %` Poison Res), `Electric eel` (`14 HP`, `4–6 dmg`).
  * **Elite — `Lionfish` (`26 HP`, `1 Armor`, `4 Start-Block`, `25 %` Poison Res):** Växlar mellan giftangrepp (`5 dmg + 3☠`) och tagg-salva (`2x4 dmg`) -> belönar `Lionfish Spine`.
  * **Boss — `Anglerfish` (`34 HP`, `1 Armor`, `15 %` Poison Res — Solo + Fas 2 *Abyssal Lure*):**
    * **Fas 1 (Ytan):** `POISON_ATTACK (4 + 3☠)` -> `DEFEND (+8 Block, +1 Armor upp till 2)` -> `HEAVY_STRIKE (10 dmg, +5 Ambush-skada = 15 dmg om spelaren har Poison)`.
* Fas 2 — Abyssal Lure (triggas vid <= 50 % HP, dvs. 17 HP): Anglerfish dyker ner under ytan (anglerfish_submerged.png) så att bara det lysande betet (Anglerfish Lure, 13 HP egen Lure-mätare) syns och lockar fram Abyssal jelly (11 HP, 2 Block, 25 % Poison Res, växlar mellan 3 dmg + 2☠ och +6 Block) samt Luminous minnow (8 HP, 3–4 dmg, ger +1 Aura-skada till allierade så länge den lever). Varje runda betet lever laddar det upp Abyssal Eruption med +3 skada och +3 Block.
* Fas 3 (Uppstigning): När betets 13 HP slås ner (eller efter max 3 rundor) bryter Anglerfish upp till ytan igen och släpper lös Abyssal Eruption (11 + laddningsstacks skada). Kvarvarande Abyssal jelly och Luminous minnow stannar kvar på brädet om de inte besegrades under Fas 2.
  • Act 2 (Biome.FOREST):
  • Vanliga: Primal bear (20 HP, 2 Armor, 2 Block, 4–7 dmg), Velociraptor (16 HP, 6–8 dmg), Venom viper (15 HP, 4–6 dmg, 20 % Poison Res).
  • Elite — Sabre tooth (30 HP, 1 Armor, 4 Start-Block, 15 % Poison Res): Snabb rotation med hög fysisk skada, giftbett och sköld -> belönar Sabre Fang.
  • Boss — Ankylosaurus (48 HP, 2 Armor, 6 Start-Block, 30 % Poison Res): DEFEND (+14 Block, +1 Armor upp till 4) -> HEAVY_STRIKE (15 dmg med Block kvar, 6 dmg "Guard Broken" om spelaren spräcker skölden) -> MULTI_STRIKE (2x5 dmg) (nästa boss att få dedikerad Fas 2).
  • Act 3 (Biome.FORGE):
  • Vanliga: Clockwork scarab (34 HP, 3 Armor, 2 Block, 7–10 dmg, 35 % Poison Res), Brass sentinel (32 HP, 1 Armor, 4 Block, 9–13 dmg, 35 % Poison Res), Steam hound (26 HP, 1 Armor, 8–11 dmg, 25 % Poison Res).
  • Elite — Arch mechanic (48 HP, 2 Armor, 6 Start-Block, 10–14 dmg, 35 % Poison Res): Bygger pansar (+1 Armor), slår tunga slag (12 dmg) och blockerar (10 Block) -> belönar Clockwork Wrench.
  • Boss — Forge colossus (80 HP, 3 Armor, 6 Start-Block, 12–16 dmg, 45 % Poison Res): DEFEND (+8 Block, +2 Armor upp till 6) -> MULTI_STRIKE (2x8 dmg) -> HEAVY_STRIKE (18 dmg Vent Steam — tappar 2 Armor efter smällen).
  • Act 4 (Biome.SPACE):
  • Vanliga: Star pangolin (40 HP, 4 Armor, 9–12 dmg, 20 % Poison Res), Astral octopus (35 HP, 1 Armor, 6 Block, 12–15 dmg, 25 % Poison Res), Void stalker (38 HP, 2 Armor, 13–17 dmg, 15 % Poison Res).
  • Elite — Nebula mantis (58 HP, 1 Armor, 4 Start-Block, 16–22 dmg, 15 % Poison Res): MULTI_STRIKE (2x8 dmg) -> DEFEND (11 Block) -> HEAVY_STRIKE (19 dmg) -> belönar Mantis Scythe.
  • Boss — Starfire dragon (96 HP, 3 Armor, 8 Start-Block, 17–22 dmg, 40 % Poison Res): 4-turscykel med POISON_ATTACK (9 + 4☠) -> MULTI_STRIKE (3x5 dmg) -> DEFEND (+16 Block, +1 Armor upp till 5) -> HEAVY_STRIKE (26 dmg Supernova).
  • Sparade Alternativa Biotoper (Steg 2):
  • Biome.TEMPLE: Temple golem (26 HP), Temple basilisk (20 HP), Relic sentinel (Elite, 36 HP -> Relic Sentinel), Solar archon (Boss, 56 HP).
  • Biome.MOUNTAIN: Ogre (26 HP), Mountain yeti (20 HP), Ogre chief (Elite, 36 HP -> Ogre Cleaver), Warrior monk (Boss, 56 HP).

4. Aktflöde, Boss-belöningar, Ekonomi & Shop (PathChoiceScreen.java / ShopScreen.java / ItemType.java)

• Aktstruktur (4 strider + strategiska stopp per akt):
• Node 1: Standard Battle (startstrid).
• Node 2: Val mellan Standard Battle och Elite Battle (+60 % guld + +5 Max HP + Elite-kort).
• Node 3: Förberedande stopp före strid 3 — val mellan Campfire Rest (+10 HP + valfri card burn för 10g) och Merchant Shop.
• Node 4: Act Boss -> följt av Victory Merchant Shop innan nästa akt påbörjas.
• Boss-belöningar (BossRelicRewardScreen.java):
• Automatisk Evolution Bonus efter varje boss: +5 Max HP permanent.
• Val av 1 permanent relik:
• Essence of Tempo: +1 Base Energy
• Carapace Mutation: +1 Base Armor
• Zephyr Swiftness: +8 % Base & Max Dodge
• Vital Regeneration: Full Heal & +25 Gold
• Valuta: Gold (g). Elites ger 1.6x guld, Bossar ger +5g bonus, Skip Card i draft ger +5g.
• Consumables (Max 1 per strid):
• Small healing potion (12g): +10 HP & renar upp till 3 Poison.
• Medium healing potion (20g): +16 HP & renar upp till 3 Poison.
• Large healing potion (30g): +24 HP & renar upp till 3 Poison.
• Small energy stim (16g): +2 Energy | Adrenaline vial (28g): +4 Energy.
• Smoke bomb (18g): +15 % Combat Dodge (3 turer) | Aegis flask (16g): +15 Block.
• Iron juice (22g): +3 Armor (3 turer).
• Unika Passiva Föremål:
• Ring of regeneration (26g, helar +1 HP i början av de första 3 turerna i varje strid)
• Chainmail (38g, +1 Permanent Base Armor)
• Wind cloak (38g, +5 % Permanent Base Dodge & +5 % Max Dodge Cap)
• Dragon scale (58g, +2 Permanent Base Armor)
• Tjänster i Shop & Rest:
• Shop Burn Card: 14g + (act - 1) * 4g (14g -> 18g -> 22g -> 26g).
• Shop Upgrade Tier: 22g + (act - 1) * 5g (22g -> 27g -> 32g -> 37g) — enda sättet att låsa upp TIER_3-kort.
• Rest Burn Card: 10g (samt helar upp till 10 HP).
