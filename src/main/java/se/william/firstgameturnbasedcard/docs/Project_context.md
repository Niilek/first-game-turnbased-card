# Projektkontext: Evolution: Card Roguelike

## Överblick
Ett turbaserat deckbuilder-roguelike i **Java 17+** och **JavaFX** (Maven). Spelaren reser genom 4 akter (*Deep Ocean*, *The Wildlands*, *High Mountains*, *Outer Space*), bygger sin kortlek och använder en unik **Cash-in Dodge**-mekanik för att byta tillfällig Dodge mot permanenta uppgraderingar mellan strider.

## Arkitektur & Mappstruktur
Projektet är strikt uppdelat mellan spellogik (`model`) och gränssnitt (`ui`):
```text
src/main/java/se/william/firstgameturnbasedcard/
├── engine/      # Konsolhjälpare och spelmotor-verktyg
├── model/       # All spellogik (helt frikopplad från JavaFX)
│   ├── Player.java, Enemy.java, Deck.java, EncounterLogic.java
│   ├── CardType.java, EnemyType.java, ItemType.java, ActiveBuff.java
├── ui/          # Modulära JavaFX-vyer och komponenter (ca 70–200 rader/fil)
│   ├── StartScreen, CardDraftScreen, BossRelicRewardScreen, PathChoiceScreen
│   ├── RestScreen, ShopScreen, DodgeCashInScreen, GameOverScreen
│   ├── CombatArenaComponents, CardView, CombatAnimator, GameDialogs
│   ├── SpriteLoader, UIUtils
├── GameUI.java  # Tunn huvudkontroller/navigator och stridsflöde (~440 rader)
└── Launcher.java
```

## Arbetsregler för AI-assistans
1. **Håll filerna små:** Lägg aldrig ny grafik eller långa metoder direkt i `../GameUI.java`. Skapa hellre en ny klass i `ui` eller uppdatera rätt delkomponent.
2. **En fil i taget:** Ge alltid fullständig, körbar kod för den specifika filen vi jobbar med (inga `// ... resten av koden`-genvägar).
3. **Resurser:** Bilder laddas från `/images/cards/`, `/images/enemies/`, `/images/hero/`, `/images/backgrounds/` och `/images/paths/`. Ljud hanteras via `SoundManager`.
