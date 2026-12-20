# GAME_BALANCE.md — Evolution Ascendant

## 1. Spelarens Kärnsystem & Resurser (`GameBalance.java` / `Player.java`)
* **Grundvärden:** Start-HP `30`, Start-Energi `4` (max `8`), Start-Max-Dodge `20 %` (absolut tak `75 %`), Max-Armor `50`.
* **Stridsparametrar (`EncounterLogic.java`):** Max **`4` fiender** samtidigt i strid (`MAX_ENEMIES_IN_COMBAT = 4`), med garanterad Elite i Elite-noder.
* **Försvarslager & Offermekaniker:**
  * **Dodge (Evade, Cash-In & Wind Strike):**
    * Slumpchans att helt undvika inkommande fysiska attacker och gift-applicering. Kan växlas in via `DodgeCashInScreen` (när Dodge >= `15 %`).
    * **Strids-Dodge vs. Sparad Dodge:** Spelaren kan bygga upp strids-dodge via kort (`Shadow Step`, `Phantom Veil`). Offerkort (**Wind Strike** `1 Energy` / **Gale Tempest** `1 Energy`) förbrukar spelarens strids-dodge ner till `baseDodge` för att göra `4 + (offrad Dodge / 2)` skada (Tier 2: `6 + (offrad Dodge / 2)`) och strimla fiendens Armor (`-2` / `-3 Armor` i 2 turer), **utan** att förstöra sparad meta-dodge för *Dodge Cash-In* efter striden.
    * **Strategisk dualitet:** Att investera i **Max Dodge** ger högre burst på Wind Strike till priset av högre risk (står nära `0 %` Dodge efter avfyrning), medan **Base Dodge** ger ett säkert försvarsgolv kvar efter att man offrat sin strids-dodge.
  * **Block (Temporary Shield):** Nollställs varje tur. Absorberar direkt skada och förbrukas av `Shield Bash`.
  * **Armor (Permanent Reduction & Poison Res):** Långvarig skadereduktion som dras efter Block och ger **`20 % Poison Resistance` per poäng** (max `75 %`).
    * **Armor-kort (`Chitin Plating` / `Iron Carapace`):** Ger `4–6 Block` + `+1 Armor` för striden (Tier 2: `7–9 Block` + `+2 Armor`), samt `+2` / `+3` bonus-Block om spelaren redan har `Base Armor > 0`.
    * **Shield Bash-synergi:** `Shield Bash` och `Reckless Assault` förbrukar all Block och gör **`Block + (Armor × 2)`** skada (+ tierbonus), och återbetalar `50–75 %` av förbrukad Block vid Killing Blow.
* **Poison-mekanik:**
  * **På spelaren:** Gift tickar i **slutet av spelarens egen tur** (`Player.endTurn()` när `END TURN` klickas) och minskar med `1` (max `20` stacks). Kan **inte** dodgas när det väl ligger i blodet.
  * **Mot fiendens `POISON_ATTACK`:** `Dodge` stoppar allt gift; full `Block` (0 HP-skada) **halverar** gift-stacksen; oblockad träff applicerar fullt gift (**`3`** i Act 1, **`4`** i Act 2, **`5`** i Act 3–4), som sedan prövas mot spelarens `Armor`-resistans.
  * **På fiender & Akt-skalat tak:** Tickar i början av fiendens tur (ignorerar `Block` och `Armor`) och prövas vid applicering mot fiendens `poisonResistance`. **Max Poison-stacks per fiende skalar per akt (`12` i Act 1 -> `16` i Act 2 -> `20` i Act 3 -> `25` i Act 4; Catalyst tillåter `+5` över aktens tak)** och visas öppet på fienden i arenan (`☠ X/Max`). **Alla bossar renar `2 Poison` under sin `DEFEND`-fas.**

---

## 2. Akt-rosters, Resistanser & Bossmönster (`EnemyType.java` / `Enemy.java`)
* **Act 1 (`Biome.OCEAN`):**
  * Vanliga & Elite: `Razor crab`, `Moray`, `Lionfish` (Elite -> belönar `Lionfish Spine`).
  * **Boss — `Anglerfish` (`28 HP`, `15 %` Poison Res):** `POISON_ATTACK (3 + 3☠)` -> `DEFEND (+6 Block, +1 Armor, -2 Poison)` -> `HEAVY_STRIKE (9 dmg, +3 Ambush-skada om spelaren har Poison)`.
* **Act 2 (`Biome.FOREST`):**
  * Vanliga & Elite: `Primal bear`, `Velociraptor`, `Sabre tooth` (Elite -> belönar `Sabre Fang`).
  * **Boss — `Ankylosaurus` (`42 HP`, `35 %` Poison Res):** `DEFEND (+10 Block, +1 Armor, -2 Poison)` -> `HEAVY_STRIKE (13 dmg med Block kvar, 6 dmg "Guard Broken" om spelaren spräcker skölden)` -> `ATTACK (6–11 dmg)`.
* **Act 3 (`Biome.FORGE`):**
  * Vanliga & Elite: `Clockwork scarab` (`40 %` Poison Res), `Brass sentinel` (`40 %` Poison Res), `Arch mechanic` (Elite, `40 %` Poison Res -> belönar `Clockwork Wrench`).
  * **Boss — `Forge colossus` (`54 HP`, `50 %` Poison Res):** `ATTACK (8 dmg + 1 Armor)` -> `DEFEND (+12 Block, -2 Poison)` -> `MULTI_STRIKE (2x8 dmg Overheated Slam — Armor dras av per träff)`.
* **Act 4 (`Biome.SPACE`):**
  * Vanliga & Elite: `Star pangolin`, `Astral octopus`, `Nebula mantis` (Elite -> belönar `Mantis Scythe`).
  * **Boss — `Starfire dragon` (`72 HP`, `45 %` Poison Res):** 4-turscykel med `POISON_ATTACK (8 + 4☠)` -> `MULTI_STRIKE (2x9 dmg)` -> `DEFEND (+14 Block, +1 Armor, -2 Poison)` -> `HEAVY_STRIKE (24 dmg Supernova)`.
* **Sparade Alternativa Biotoper (Steg 2):**
  * **`Biome.TEMPLE`:** `Temple golem`, `Temple basilisk`, `Relic sentinel` (Elite), `Solar archon` (Boss).
  * **`Biome.MOUNTAIN`:** `Ogre`, `Mountain yeti`, `Ogre chief` (Elite), `Warrior monk` (Boss).

---

## 3. Ekonomi & Shop (`ShopScreen.java` / `ItemType.java` / `GameBalance.java`)
* **Valuta:** `Gold` (`g`). Elites ger `1.6x` guld, Bossar ger `+5g` bonus.
* **Consumables (Max 1 per strid):**
  * `Small healing potion` (`18g`): +10 HP & renar upp till `3 Poison`.
  * `Medium healing potion` (`28g`): +16 HP & renar upp till `3 Poison`.
  * `Large healing potion` (`40g`): +24 HP & renar upp till `3 Poison`.
  * `Small energy stim` (`22g`): +2 Energy | `Adrenaline vial` (`36g`): +4 Energy.
  * `Smoke bomb` (`26g`): +15 % Combat Dodge (3 turer) | `Aegis flask` (`24g`): +15 Block.
  * `Iron juice` (`32g`): +3 Armor (3 turer).
* **Unika Passiva Föremål:**
  * `Chainmail` (`40g`, +1 Permanent Base Armor)
  * `Dragon scale` (`60g`, +2 Permanent Base Armor)
  * `Wind cloak` (`40g`, +5 % Permanent Base Dodge & +5 % Max Dodge Cap)
* **Tjänster i Shop & Rest:**
  * Shop `Burn Card`: `14g + (act - 1) * 4g` (`14g` -> `26g`).
  * Shop `Upgrade Tier`: `22g + (act - 1) * 5g` (`22g` -> `37g`).
  * Rest `Burn Card`: `10g` (samt helar upp till `10 HP`).
