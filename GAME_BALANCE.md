# GAME_BALANCE.md — Evolution Ascendant

## 1. Spelarens Kärnsystem & Resurser (`GameBalance.java` / `Player.java`)
* **Grundvärden:** Start-HP `30`, Start-Energi `4` (max `8`), Start-Max-Dodge `25 %` (absolut tak `75 %`), Max-Armor `50`.
* **Försvarslager:**
    * **Dodge:** Slumpchans att helt undvika inkommande fysiska attacker och gift-applicering. Kan även växlas in via `DodgeCashInScreen`.
    * **Block:** Nollställs varje tur. Absorberar direkt skada och förbrukas av `Shield Bash`.
    * **Armor:** Långvarig/permanent skadereduktion som dras efter Block och ger **`20 % Poison Resistance` per poäng** (max `75 %`).
* **Poison-mekanik:**
    * **På spelaren:** Gift tickar i **slutet av spelarens egen tur** (`Player.endTurn()` när `END TURN` klickas) och minskar med `1`. Kan **inte** dodgas när det väl ligger i blodet.
    * **Mot fiendens `POISON_ATTACK`:** `Dodge` stoppar allt gift; full `Block` (0 HP-skada) **halverar** gift-stacksen; oblockad träff applicerar fullt gift (**`3`** i Act 1, **`4`** i Act 2, **`5`** i Act 3–4), som sedan prövas mot spelarens `Armor`-resistans.
    * **På fiender:** Tickar i början av fiendens tur och prövas vid applicering mot fiendens `poisonResistance`.

---

## 2. Akt-rosters & Bossmönster (`EnemyType.java` / `Enemy.java`)
* **Act 1 (`Biome.OCEAN`):** `Razor crab`, `Moray`, `Lionfish` (Elite -> `Lionfish Spine`), `Anglerfish` (Boss: Poison Attack -> Defend -> Attack).
* **Act 2 (`Biome.FOREST`):** `Primal bear`, `Velociraptor`, `Sabre tooth` (Elite -> `Sabre Fang`), `Ankylosaurus` (Boss: Buff Armor -> Defend -> Heavy Attack).
* **Act 3 (`Biome.FORGE`):** `Clockwork scarab`, `Brass sentinel`, `Arch mechanic` (Elite -> `Clockwork Wrench`), `Forge colossus` (Boss: Buff Armor -> Defend -> Overheated Slam).
* **Act 4 (`Biome.SPACE`):** `Star pangolin`, `Astral octopus`, `Nebula mantis` (Elite -> `Mantis Scythe`), `Starfire dragon` (Boss: Defend -> Attack -> Supernova).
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
    * `Smoke bomb` (`26g`): +15 % Dodge (3 turer) | `Aegis flask` (`24g`): +15 Block.
    * `Iron juice` (`32g`): +3 Armor (3 turer).
* **Unika Passiva Föremål:** `Chainmail` (`40g`, +1 Base Armor), `Dragon scale` (`60g`, +2 Base Armor).
* **Tjänster i Shop & Rest:**
    * Shop `Burn Card`: `14g + (act - 1) * 4g` (`14g` -> `26g`).
    * Shop `Upgrade Tier`: `22g + (act - 1) * 5g` (`22g` -> `37g`).
    * Rest `Burn Card`: `10g` (samt helar upp till 10 HP).
