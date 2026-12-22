# ASSETS_MANIFEST.md — Evolution Ascendant

## Exakta Resurssökvägar (`src/main/resources/`)

* **Bakgrunder (`images/backgrounds/`):**
  * Act 1 (`OCEAN`): `bg_ocean.png`, `bg_oceanboss.png`
  * Act 2 (`FOREST`): `bg_forest.png`, `bg_forestboss.png`
  * Act 3 (`FORGE`): `bg_forge.png`, `bg_forgeboss.png`
  * Act 4 (`SPACE`): `bg_space.png`, `bg_spaceboss.png`
  * Framtida biotoper: `bg_mountain.png`, `bg_temple.png`, `bg_templeboss.png`
  * Övriga skärmar: `bg_title.png`, `bg_shop.jpg`, `bg_rest.jpg`

* **Hjältar (`images/hero/`):**
  * `hero_act1.png`, `hero_act2.png`, `hero_act3.png`, `hero_act4.png`

* **Fiender (`images/enemies/`):**
  * *Regel i `SpriteLoader`:* Letar automatiskt efter både kompakt namn (`brasssentinel.png`) och snake_case (`brass_sentinel.png`), samt mappar `velociraptor` -> `raptor.png`.
  * Act 1: `razorcrab.png`, `moray.png`, `electriceel.png`, `lionfish.png`, `anglerfish.png`, `anglerfish_submerged.png` *(Fas 2)*, `abyssaljelly.png` *(Fas 2)*, `luminousminnow.png` *(Fas 2)*
  * Act 2: `primalbear.png`, `raptor.png`, `venomviper.png`, `sabretooth.png`, `ankylosaurus.png`
  * Act 3: `clockworkscarab.png`, `brasssentinel.png`, `steamhound.png`, `archmechanic.png`, `forgecolossus.png`
  * Act 4: `starpangolin.png`, `astraloctopus.png`, `voidstalker.png`, `nebulamantis.png`, `starfiredragon.png`

* **Kort (`images/cards/`):**
  * `card_back.png`, `cat_attack.jpg`, `cat_block.jpg`, `cat_combo.jpg`, `cat_poison.jpg`, `cat_utility.jpg`, `icon_draw.png`

* **VFX-sprites (`images/vfx/` — valfria, `CombatVfxEngine` har automatisk vektor-fallback):**
  * `vfx_sword.png`, `vfx_dagger.png`, `vfx_arrow.png`, `vfx_shield.png`, `vfx_magic.png` *(rita frilagda och horisontellt pekande rakt åt höger)*

* **Ikoner (`images/icons/`):**
  * Stats & UI: `icon_armor.png`, `icon_attack.png`, `icon_backpack.png`, `icon_block.png`, `icon_dodge.png`, `icon_end_turn.png`, `icon_energy.png`, `icon_gold.png`, `icon_heart.png`, `icon_poison.png`, `icon_poison_res.png`, `icon_shieldbash.png`
  * Tiers: `tier_1.png`, `tier_2.png`, `tier_3.png`, `tier_elite.png`, `tier_elite_plus.png`
  * Shop & Items: `item_heal_potion.png`, `item_block_flask.png`, `item_armor_tonic.png`, `item_dodge_smoke.png`, `item_energy_stim.png`, `item_chainmail.png`, `item_dragonscale.png`, `item_wind_cloak.png`, `item_ring_regen.png` *(faller automatiskt tillbaka på `icon_heart.png`)*

* **Vägval (`images/paths/`):**
  * `path_battle.png`, `path_elite.png`, `path_boss.png`, `path_rest.png`, `path_shop.png`

* **Ljud (`sounds/`):**
  * Musik: `bgm_title.wav`, `bgm_act1.wav`, `bgm_act1_boss.wav`, `bgm_act2.wav`, `bgm_act2_boss.wav`, `bgm_act3.wav`, `bgm_act3_boss.wav`, `bgm_act4.wav`, `bgm_act4_boss.wav`
  * SFX: `attack.wav`, `block.wav`, `card_fan.wav`, `card_hover.wav`, `card_pick.wav`, `coin.wav`, `dodge.wav`, `energy.wav`, `heal.wav`, `hit.wav`, `poison.wav`, `rainthunder.wav`, `rest.wav`, `shop.wav`, `victory.wav`

* **Karaktärsporträtt (`images/portraits/` — används i Full-Art Hero & Enemy Intel-korten uppe i stridsvyn):**
  * Hjälte: `hero_act1.png`, `hero_act2.png`, `hero_act3.png`, `hero_act4.png`
  * Fiender: `<fiendenamn>.png` i kompakt gemener utan mellanslag (t.ex. `razorcrab.png`, `moray.png`, `electriceel.png`, `lionfish.png`, `anglerfish.png`, `abyssaljelly.png`, `luminousminnow.png`, `primalbear.png`, `velociraptor.png`, `venomviper.png`, `sabretooth.png`, `ankylosaurus.png`, `clockworkscarab.png`, `brasssentinel.png`, `steamhound.png`, `archmechanic.png`, `forgecolossus.png`, `starpangolin.png`, `astraloctopus.png`, `voidstalker.png`, `nebulamantis.png`, `starfiredragon.png`). Faller automatiskt tillbaka på frilagd sprite i `images/enemies/` om porträtt saknas.
