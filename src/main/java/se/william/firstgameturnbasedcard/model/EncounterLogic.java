package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class EncounterLogic {
    public static final int MAX_ACTS = 4;
    public static final int MAX_ENEMIES_IN_COMBAT = 4;
    public static final int MAX_SAME_ENEMY_TYPE = 2;

    private final List<Enemy> livingEnemies;
    private int level;
    private boolean eliteBattle = false;

    // Starfire Dragon Fas 2 — Astral Rift
    private Enemy stashedStarfireDragon = null;
    private int astralRiftTurns = 0;

    public EncounterLogic() {
        this.livingEnemies = new ArrayList<>();
        this.level = 1;
    }

    public List<Enemy> prepareNextBattle(Player player) {
        boolean isBossNext = (level % 4 == 0);
        if (!isEliteChoiceAvailable() || isBossNext) {
            this.eliteBattle = false;
        }

        int cpBudget = 3 + (level / 2);
        generateEncounter(cpBudget);
        player.getHand().clear();
        player.getDeck().shuffleDeck();
        player.prepareBattleFlags();
        return livingEnemies;
    }

    public void generateEncounter(int maxCp) {
        livingEnemies.clear();
        this.stashedStarfireDragon = null;
        this.astralRiftTurns = 0;

        Random rand = new Random();
        Biome currentBiome = getCurrentBiome();

        // 1. BOSSFIGHT (Level 4, 8, 12, 16)
        if (level % 4 == 0) {
            List<EnemyType> biomeNonBosses = new ArrayList<>();
            Enemy bossInstance = null;
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome) {
                    if (type.isBoss()) {
                        bossInstance = new Enemy(type);
                        livingEnemies.add(bossInstance);
                    } else if (!type.isElite() && !type.isSpawnOnly()) {
                        biomeNonBosses.add(type);
                    }
                }
            }

            // Bossar med dedikerad Fas 2 startar solo så att plats finns för deras adds / portaler
            if (bossInstance != null && (bossInstance.getType() == EnemyType.ANGLERFISH
                    || bossInstance.getType() == EnemyType.STARFIRE_DRAGON)) {
                return;
            }
            if (bossInstance != null && bossInstance.getType() == EnemyType.ANKYLOSAURUS) {
                livingEnemies.add(0, new Enemy(EnemyType.VELOCIRAPTOR));
                return;
            }

            biomeNonBosses.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
            List<EnemyType> minionPool = biomeNonBosses.subList(0, Math.min(2, biomeNonBosses.size()));

            if (!minionPool.isEmpty()) {
                EnemyType chosenMinion = minionPool.get(rand.nextInt(minionPool.size()));
                livingEnemies.add(new Enemy(chosenMinion));
            }
            return;
        }

        // Pool med enbart vanliga fiender (Elites, Bossar och spawnOnly exkluderas)
        List<EnemyType> regularPool = new ArrayList<>();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite() && !type.isSpawnOnly()) {
                regularPool.add(type);
            }
        }

        // 2. ELITE-STRIDER (Level 2, 6, 10, 14 — Unik Elite + 1 följeslagare)
        if (eliteBattle) {
            EnemyType eliteType = getActEliteEnemy();
            livingEnemies.add(new Enemy(eliteType));

            if (eliteType == EnemyType.LIONFISH) {
                livingEnemies.add(new Enemy(EnemyType.ABYSSAL_JELLY));
            } else if (eliteType == EnemyType.SABRE_TOOTH) {
                livingEnemies.add(new Enemy(EnemyType.THORNBACK_BEETLE));
            } else if (!regularPool.isEmpty()) {

                regularPool.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
                List<EnemyType> companionPool = regularPool.subList(0, Math.min(2, regularPool.size()));
                EnemyType companion = companionPool.get(rand.nextInt(companionPool.size()));
                livingEnemies.add(new Enemy(companion));
            }

            Collections.shuffle(livingEnemies);
            return;
        }


        // 3. VANLIGA STRIDER (Max 2 av samma fiendetyp per strid)
        int stepInAct = ((level - 1) % 4) + 1;
        int act = getCurrentAct();

        int cpBudget = switch (act) {
            case 1 -> (stepInAct == 1) ? 3 : 4;
            case 2 -> (stepInAct == 1) ? 4 : 5;
            case 3 -> (stepInAct == 1) ? 5 : 7;
            default -> (stepInAct == 1) ? 6 : 8;
        };

        int maxEnemies = (stepInAct == 1) ? 2 : (act >= 4 ? 4 : 3);
        int remainingCp = cpBudget;

        Map<EnemyType, Integer> typeCounts = new HashMap<>();

        while (remainingCp > 0 && !regularPool.isEmpty() && livingEnemies.size() < maxEnemies) {

            EnemyType randomType = regularPool.get(rand.nextInt(regularPool.size()));
            int currentCount = typeCounts.getOrDefault(randomType, 0);

            if (randomType.getCp() <= remainingCp && currentCount < MAX_SAME_ENEMY_TYPE) {
                livingEnemies.add(new Enemy(randomType));
                typeCounts.put(randomType, currentCount + 1);
                remainingCp -= randomType.getCp();

                if (currentCount + 1 >= MAX_SAME_ENEMY_TYPE) {
                    regularPool.remove(randomType);
                }
            } else {
                regularPool.remove(randomType);
            }
        }

        if (livingEnemies.isEmpty()) {
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite() && !type.isSpawnOnly()) {
                    livingEnemies.add(new Enemy(type));
                    break;
                }
            }
        }
    }

    // ==========================================
    // BOSS FAS 2 — STARFIRE DRAGON (ASTRAL RIFT)
    // ==========================================
    public void enterAstralRift(Enemy dragon) {
        if (dragon == null || dragon.getType() != EnemyType.STARFIRE_DRAGON) return;
        this.stashedStarfireDragon = dragon;
        this.astralRiftTurns = 0;
        livingEnemies.remove(dragon);

        // Spawna 3 Astral Portals i bakgrundslagret
        for (int i = 0; i < 3; i++) {
            livingEnemies.add(new Enemy(EnemyType.ASTRAL_PORTAL));
        }
    }

    public boolean isInAstralRift() {
        return stashedStarfireDragon != null;
    }

    public int getAstralRiftTurns() {
        return astralRiftTurns;
    }

    public void incrementAstralRiftTurn() {
        if (stashedStarfireDragon != null) {
            this.astralRiftTurns++;
        }
    }

    public boolean checkAndReturnStarfireDragon() {
        if (stashedStarfireDragon == null) return false;

        boolean portalsAlive = false;
        for (Enemy e : livingEnemies) {
            if (e.isAlive() && e.getType() == EnemyType.ASTRAL_PORTAL) {
                portalsAlive = true;
                break;
            }
        }

        if (!portalsAlive) {
            int chargeBonus = Math.min(3, astralRiftTurns / 2);
            if (chargeBonus > 0) {
                stashedStarfireDragon.addPermanentDamageBonus(chargeBonus);
            }
            livingEnemies.add(stashedStarfireDragon);
            this.stashedStarfireDragon = null;
            this.astralRiftTurns = 0;
            return true;
        }
        return false;
    }

    public List<Enemy> spawnBossPhase2Adds(Enemy boss) {
        if (boss == null) return Collections.emptyList();
        return switch (boss.getType()) {
            case ANGLERFISH -> spawnAddTypes(EnemyType.ABYSSAL_JELLY, EnemyType.LUMINOUS_MINNOW);
            case ANKYLOSAURUS -> spawnAddTypes(EnemyType.THORNBACK_BEETLE, EnemyType.VELOCIRAPTOR);
            default -> Collections.emptyList();
        };
    }

    // Behålls för bakåtkompatibilitet med nuvarande CombatController-anrop
    public List<Enemy> spawnAnglerfishLureAdds() {
        return spawnAddTypes(EnemyType.ABYSSAL_JELLY, EnemyType.LUMINOUS_MINNOW);
    }

    private List<Enemy> spawnAddTypes(EnemyType... addTypes) {
        List<Enemy> spawned = new ArrayList<>();
        for (EnemyType addType : addTypes) {
            long aliveCount = livingEnemies.stream()
                    .filter(e -> e.isAlive() && e.getType() != EnemyType.ASTRAL_PORTAL)
                    .count();
            if (aliveCount >= MAX_ENEMIES_IN_COMBAT) break;
            Enemy add = new Enemy(addType);
            livingEnemies.add(add);
            spawned.add(add);
        }
        return spawned;
    }

    public int getAllyDamageAuraBonus(Enemy actingEnemy) {
        int bonus = 0;
        for (Enemy other : livingEnemies) {
            if (other != actingEnemy && other.isAlive()) {
                bonus += other.getDamageAuraBonus();
            }
        }
        return bonus;
    }
    public List<Enemy> applyAllyBuff(Enemy source, int blockAmount, int armorAmount, boolean includeSelf) {
        List<Enemy> buffed = new ArrayList<>();
        if (source == null || !source.isAlive()) {
            return buffed;
        }
        for (Enemy ally : livingEnemies) {
            if (!ally.isAlive() || ally.getType() == EnemyType.ASTRAL_PORTAL) {
                continue;
            }
            if (!includeSelf && ally == source) {
                continue;
            }
            boolean changed = false;
            if (blockAmount > 0) {
                ally.gainBlock(blockAmount);
                changed = true;
            }
            if (armorAmount > 0) {
                int cap = switch (ally.getType().getAct()) {
                    case 1 -> 2;
                    case 2 -> 3;
                    case 3 -> 4;
                    default -> 5;
                };
                if (ally.getArmor() < cap) {
                    ally.gainArmor(armorAmount);
                    changed = true;
                }
            }
            if (changed) {
                buffed.add(ally);
            }
        }
        return buffed;
    }

    public int getCurrentAct() {
        return Math.min(MAX_ACTS, ((level - 1) / 4) + 1);
    }

    public Biome getCurrentBiome() {
        return Biome.getStandardBiomeForAct(getCurrentAct());
    }

    public boolean isGameCompleted() {
        return level > MAX_ACTS * 4;
    }

    public boolean isEliteChoiceAvailable() {
        return level % 4 == 2;
    }

    public EnemyType getActEliteEnemy() {
        Biome currentBiome = getCurrentBiome();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && type.isElite()) {
                return type;
            }
        }
        return EnemyType.LIONFISH;
    }

    public List<CardType> getActEliteCards() {
        EnemyType eliteEnemy = getActEliteEnemy();
        List<CardType> eliteCards = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.ELITE && card.getSourceEnemy() == eliteEnemy) {
                eliteCards.add(card);
            }
        }
        if (eliteCards.isEmpty()) {
            eliteCards.add(CardType.ELITE_LIONFISH);
        }
        return eliteCards;
    }


    public void lvlIncrease() {
        this.level++;
    }

    public void setEliteBattle(boolean eliteBattle) {
        this.eliteBattle = eliteBattle;
    }

    public void resetEncounterFlags() {
        this.eliteBattle = false;
    }

    public List<Enemy> getLivingEnemies() {
        return livingEnemies;
    }

    public boolean hasAliveEnemies() {
        if (stashedStarfireDragon != null && stashedStarfireDragon.isAlive()) {
            return true;
        }
        for (Enemy enemy : livingEnemies) {
            if (enemy.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public List<Enemy> getEnemies() {
        return livingEnemies;
    }

    public boolean isEliteBattle() {
        return eliteBattle;
    }

    public int getLevel() {
        return level;
    }

    public int getBattleGoldReward() {
        int total = 0;
        for (Enemy enemy : livingEnemies) {
            total += enemy.getCreditReward();
        }
        if (stashedStarfireDragon != null) {
            total += stashedStarfireDragon.getCreditReward();
        }
        if (eliteBattle) {
            total = (int) Math.round(total * GameBalance.ELITE_GOLD_MULTIPLIER);
        }
        return total;
    }

    public int getBattleCreditReward() {
        return getBattleGoldReward();
    }
}