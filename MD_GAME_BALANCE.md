# GAME_BALANCE.md — Evolution Ascendant

## 1. Spelarens Kärnsystem & Resurser (`GameBalance.java` / `Player.java`)
* **Grundvärden:** Start-HP `30`, Start-Energi `4` (max `8`), Start-Max-Dodge: `20 %` (absolut tak `60 %`), Max-Armor `50`.
* **Stridsparametrar (`EncounterLogic.java`):** Max **`4` fiender** samtidigt i strid (`MAX_ENEMIES_IN_COMBAT = 4`), CP-budget `3 + (level / 2)`.
  * **Elite-isolering:** Elite-fiender dyker **enbart** upp när spelaren aktivt väljer Elite-noden (`level % 4 == 2`), aldrig i vanliga strider. I Elite-strider kombineras aktens unika Elite med `1` utvald vanlig följeslagare (minion) från samma akt.
* **Försvarslager & Offermekaniker:**
  * **Dodge (Evade, Cash-In & Wind Strike):**
    * Slumpchans att helt undvika inkommande fysiska attacker och gift-applicering. Sparad meta-dodge (`savedRunDodge`) ökar med `+5 %` per vunnen strid (upp till `maxDodge`) och kan växlas in via `DodgeCashInScreen` (när Dodge >= `15 %`), vilket sänker `savedRunDodge` ner till `baseDodge`-golvet inför kommande strider.
    * **Strids-Dodge vs. Sparad Dodge:** Spelaren kan bygga upp strids-dodge via kort (`Shadow step`, `Phantom veil`, `Zephyr dance`). Offerkort (**Wind strike** `1 Energy` / **Gale tempest** `1 Energy`) förbrukar spelarens strids-dodge ner till `baseDodge` för att göra `4 + 75 % av offrad Dodge` skada (Tier 2: `6 + 100 % av offrad Dodge`) och strimla fiendens Armor (`-2` / `-3 Armor` i 2 turer), **utan** att förstöra sparad meta-dodge för *Dodge Cash-In* efter striden.
  * **Dodge Cash-In (`DodgeCashInScreen.java` — styrd av `GameBalance.java`):**
    * **`15 %` Dodge:** `+5 % Permanent Base Dodge` (upp till Cash-In-taket **`15 %`**, vilket säkerställer att det alltid krävs minst 1 vunnen strid för att nå `20 %`-taket igen; kan höjas ytterligare via `Wind cloak` och `Zephyr Swiftness`).
    * **`20 %` Dodge:** `+10 % Max Dodge Cap` (upp till `60 %` — krävs från starttaket `20 %` för att nå `25 %`-belöningarna).
    * **`25 %` Dodge:** Lås upp **`2x Dodge Boost`** (aktiv förmåga, 1 gång per strid).
    * **`25 %` Dodge:** `+1 Permanent Base Energy` (max **`1` uppgradering** per run via Dodge Cash-In).
  * **Block (Temporary Shield):** Nollställs varje tur. Absorberar direkt skada och förbrukas av `Shield bash` / `Reckless assault`.
  * **Armor (Permanent Reduction & Poison Res):** Långvarig skadereduktion som dras efter Block och ger **`20 % Poison Resistance` per poäng** (max `75 %`).
    * **Armor- & Preparation-kort:** `Chitin plating` (`2E`: `5–6 Block` + `+1 Armor`), `Iron carapace` (`2E`: `8–10 Block` + `+2 Armor`), `Bulwark stance` (`1E`: `4 Block` + ger `+4 extra Block` på alla `Block`- och `Combo`-kort nästa tur) samt `Juggernaut slam` (`2E`: `+2 Armor` och gör `3x Armor` skada utan att offra Block).
    * **Shield Bash-synergi:** `Shield bash` (`1 Energy`) och `Reckless assault` (`1 Energy`) förbrukar all Block och gör **`Block + (Armor × 2)`** skada (`+4` bonus på Tier 2, samt `50 %` Block-återbetalning vid Killing Blow).
* **Poison-mekanik:**
  * **På spelaren:** Gift tickar i **slutet av spelarens egen tur** (`Player.endTurn()`) och minskar med `1` (max `20` stacks). Kan **inte** dodgas när det väl ligger i blodet.
  * **Mot fiendens `POISON_ATTACK`:** `Dodge` stoppar allt gift; full `Block` (0 HP-skada) **halverar** gift-stacksen; oblockad träff applicerar fullt gift (**`3`** i Act 1, **`4`** i Act 2, **`5`** i Act 3–4), som sedan prövas mot spelarens `Armor`-resistans.
  * **På fiender, Per-Stack Resistance & Akt-skalat tak:** Tickar i början av fiendens tur (ignorerar `Block` och `Armor`). Vid applicering prövas **varje enskild stack individuellt** mot fiendens `poisonResistance` (och stridstexten visar tydligt hur många stacks som fastnade kontra motstods, t.ex. `+2 Poison (3 resisted)`). **Max Poison-stacks per fiende skalar per akt (`12` i Act 1 -> `16` i Act 2 -> `20` i Act 3 -> `25` i Act 4; `Venom burst` / Catalyst tillåter `+5` över aktens tak).** Bossar renar **inte** längre Poison automatiskt vid `DEFEND`.

---

## 2. Kortmatris & Kortdragning (`CardType.java` / `Deck.java`)
* **Handstorlek & Dragning:** Spelaren drar **`5` kort** vid varje turs start och kastar ospelade kort vid rundans slut (`discardPile`). Draw-kort drar `2` (`Tactical draw`, `1E`), `3` (`Masterful draw`, `1E`) respektive `4` kort (`Deep draw`, `1E`).
* **Viktad Draft (`Deck.offerWeightedCardReward`):** Istället för hårt byte mellan Tiers blandas korten viktat utifrån aktuell akt och om det är en Boss-belöning (så att viktiga arketypkort från lägre Tiers fortfarande kan dyka upp i senare akter).
* **Elite-kort (Garanterat val efter Elite-strid):**
  * `Lionfish Spine` (`2E`): `5–7 Poison` + `4 Block` *(Evolved: `7–9 Poison` + `6 Block`)*
  * `Sabre Fang` (`2E`): `8–11 dmg` + `5 Block` + `+5 % Combat Dodge` *(Evolved: `11–15 dmg` + `7 Block` + `+8 % Combat Dodge`)*
  * `Clockwork Wrench` (`2E`): `10–13 dmg` + `6 Block` + `-2 Enemy Armor (2t)` *(Evolved: `14–18 dmg` + `8 Block` + `-3 Enemy Armor (2t)`)*
  * `Mantis Scythe` (`3E`): `16–21 dmg` + `6 Block` + `Draw 1 card` *(Evolved: `21–27 dmg` + `9 Block` + `Draw 2 cards`)*

---

## 3. Akt-rosters, Resistanser & Bossmönster (`EnemyType.java` / `Enemy.java`)
* **Act 1 (`Biome.OCEAN`):**
  * Vanliga: `Razor crab` (`13 HP`, `1 Armor`, `2 Block`), `Moray` (`10 HP`, `15 %` Poison Res), `Electric eel` (`11 HP`, `4–6 dmg`).
  * **Elite — `Lionfish` (`22 HP`, `3 Start-Block`, `20 %` Poison Res):** Växlar mellan giftangrepp (`4 dmg + 3☠`) och taggigt försvar (`6 Block`) -> belönar `Lionfish Spine`.
  * **Boss — `Anglerfish` (`34 HP`, `1 Armor`, `15 %` Poison Res):** `POISON_ATTACK (4 + 3☠)` -> `DEFEND (+8 Block, +1 Armor upp till 2)` -> `HEAVY_STRIKE (10 dmg, +6 Ambush-skada = 16 dmg om spelaren har Poison)`.
* **Act 2 (`Biome.FOREST`):**
  * Vanliga: `Primal bear` (`20 HP`, `2 Armor`, `2 Block`), `Velociraptor` (`16 HP`, `6–8 dmg`), `Venom viper` (`15 HP`, `20 %` Poison Res).
  * **Elite — `Sabre tooth` (`30 HP`, `1 Armor`, `4 Start-Block`, `15 %` Poison Res):** Snabb rotation med hög fysisk skada, giftbett och sköld -> belönar `Sabre Fang`.
  * **Boss — `Ankylosaurus` (`48 HP`, `2 Armor`, `6 Start-Block`, `30 %` Poison Res):** `DEFEND (+14 Block, +1 Armor upp till 4)` -> `HEAVY_STRIKE (15 dmg med Block kvar, 6 dmg "Guard Broken" om spelaren spräcker skölden)` -> `MULTI_STRIKE (2x5 dmg)`.
* **Act 3 (`Biome.FORGE`):**
  * Vanliga: `Clockwork scarab` (`26 HP`, `3 Armor`, `2 Block`, `35 %` Poison Res), `Brass sentinel` (`24 HP`, `1 Armor`, `4 Block`, `35 %` Poison Res), `Steam hound` (`20 HP`, `1 Armor`, `7–9 dmg`, `25 %` Poison Res).
  * **Elite — `Arch mechanic` (`38 HP`, `2 Armor`, `6 Start-Block`, `35 %` Poison Res):** Bygger pansar (`+1 Armor`), slår tunga slag (`12 dmg`) och blockerar (`10 Block`) -> belönar `Clockwork Wrench`.
  * **Boss — `Forge colossus` (`62 HP`, `3 Armor`, `6 Start-Block`, `45 %` Poison Res):** `DEFEND (+8 Block, +2 Armor upp till 6)` -> `MULTI_STRIKE (2x8 dmg)` -> `HEAVY_STRIKE (18 dmg Vent Steam — tappar 2 Armor efter smällen)`.
* **Act 4 (`Biome.SPACE`):**
  * Vanliga: `Star pangolin` (`30 HP`, `4 Armor`, `20 %` Poison Res), `Astral octopus` (`26 HP`, `1 Armor`, `6 Block`, `25 %` Poison Res), `Void stalker` (`28 HP`, `2 Armor`, `11–14 dmg`, `15 %` Poison Res).
  * **Elite — `Nebula mantis` (`45 HP`, `1 Armor`, `4 Start-Block`, `15 %` Poison Res):** `MULTI_STRIKE (2x8 dmg)` -> `DEFEND (11 Block)` -> `HEAVY_STRIKE (19 dmg)` -> belönar `Mantis Scythe`.
  * **Boss — `Starfire dragon` (`74 HP`, `3 Armor`, `8 Start-Block`, `40 %` Poison Res):** 4-turscykel med `POISON_ATTACK (9 + 4☠)` -> `MULTI_STRIKE (3x5 dmg)` -> `DEFEND (+16 Block, +1 Armor upp till 5)` -> `HEAVY_STRIKE (26 dmg Supernova)`.
* **Sparade Alternativa Biotoper (Steg 2):**
  * **`Biome.TEMPLE`:** `Temple golem` (`26 HP`), `Temple basilisk` (`20 HP`), `Relic sentinel` (Elite, `36 HP` -> `Relic Sentinel`), `Solar archon` (Boss, `56 HP`).
  * **`Biome.MOUNTAIN`:** `Ogre` (`26 HP`), `Mountain yeti` (`20 HP`), `Ogre chief` (Elite, `36 HP` -> `Ogre Cleaver`), `Warrior monk` (Boss, `56 HP`).

---

## 4. Aktflöde, Boss-belöningar, Ekonomi & Shop (`PathChoiceScreen.java` / `ShopScreen.java` / `ItemType.java`)
* **Aktstruktur (4 strider + strategiska stopp per akt):**
  * **Node 1:** `Standard Battle` (startstrid).
  * **Node 2:** Val mellan `Standard Battle` och `Elite Battle` (`+60 %` guld + Elite-kort).
  * **Node 3:** Förberedande stopp *före* strid 3 — val mellan `Campfire Rest` (`+8 HP` + valfri card burn för `10g`) och `Merchant Shop`.
  * **Node 4:** `Act Boss` -> följt av **Victory Merchant Shop** innan nästa akt påbörjas.
* **Boss-belöningar (`BossRelicRewardScreen.java`):**
  * Automatisk Evolution Bonus efter varje boss: **`+5 Max HP`** permanent.
  * Val av 1 permanent relik:
    * `Essence of Tempo`: **`+1 Base Energy`**
    * `Carapace Mutation`: **`+1 Base Armor`**
    * `Zephyr Swiftness`: **`+8 % Base & Max Dodge`**
    * `Vital Regeneration`: **`Full Heal & +25 Gold`**
* **Valuta:** `Gold` (`g`). Elites ger `1.6x` guld, Bossar ger `+5g` bonus, Skip Card i draft ger `+5g`.
* **Consumables (Max 1 per strid):**
  * `Small healing potion` (`12g`): +10 HP & renar upp till `3 Poison`.
  * `Medium healing potion` (`20g`): +16 HP & renar upp till `3 Poison`.
  * `Large healing potion` (`30g`): +24 HP & renar upp till `3 Poison`.
  * `Small energy stim` (`16g`): +2 Energy | `Adrenaline vial` (`28g`): +4 Energy.
  * `Smoke bomb` (`18g`): +15 % Combat Dodge (3 turer) | `Aegis flask` (`16g`): +15 Block.
  * `Iron juice` (`22g`): +3 Armor (3 turer).
* **Unika Passiva Föremål:**
  * `Ring of regeneration` (`26g`, helar `+1 HP` i början av de första `3` turerna i varje strid)
  * `Chainmail` (`38g`, +1 Permanent Base Armor)
  * `Wind cloak` (`38g`, +5 % Permanent Base Dodge & +5 % Max Dodge Cap)
  * `Dragon scale` (`58g`, +2 Permanent Base Armor)
* **Tjänster i Shop & Rest:**
  • Shop Burn Card: 14g + (act - 1) * 4g (14g -> 18g -> 22g -> 26g).
  • Shop Upgrade Tier: 22g + (act - 1) * 5g (22g -> 27g -> 32g -> 37g).
  • Rest Burn Card: 10g (samt helar upp till 8 HP).
