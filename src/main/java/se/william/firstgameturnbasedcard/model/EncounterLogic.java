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

    public EncounterLogic() {
        this.livingEnemies = new ArrayList<>();
        this.level = 1;
    }

    public List<Enemy> prepareNextBattle(Player player) {
        boolean isBossNext = (level % 4 == 0);
        // Säkerställer att eliteBattle bara är aktivt på level 2, 6, 10, 14 och aldrig på en boss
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
        Random rand = new Random();
        Biome currentBiome = getCurrentBiome();

        // 1. BOSSFIGHT (Level 4, 8, 12, 16)
        if (level % 4 == 0) {
            List<EnemyType> biomeNonBosses = new ArrayList<>();
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome) {
                    if (type.isBoss()) {
                        livingEnemies.add(new Enemy(type));
                    } else if (!type.isElite()) {
                        biomeNonBosses.add(type);
                    }
                }
            }

            biomeNonBosses.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
            List<EnemyType> minionPool = biomeNonBosses.subList(0, Math.min(2, biomeNonBosses.size()));

            if (!minionPool.isEmpty()) {
                EnemyType chosenMinion = minionPool.get(rand.nextInt(minionPool.size()));
                livingEnemies.add(new Enemy(chosenMinion));
            }
            return;
        }

        // Pool med enbart vanliga fiender (Elites och Bossar exkluderas helt här)
        List<EnemyType> regularPool = new ArrayList<>();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite()) {
                regularPool.add(type);
            }
        }

        // 2. ELITE-STRIDER (Level 2, 6, 10, 14 — Unik Elite + 1 följeslagare)
        if (eliteBattle) {
            EnemyType eliteType = getActEliteEnemy();
            livingEnemies.add(new Enemy(eliteType));

            if (!regularPool.isEmpty()) {
                regularPool.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
                List<EnemyType> companionPool = regularPool.subList(0, Math.min(2, regularPool.size()));
                EnemyType companion = companionPool.get(rand.nextInt(companionPool.size()));
                livingEnemies.add(new Enemy(companion));
            }

            Collections.shuffle(livingEnemies);
            return;
        }

        // 3. VANLIGA STRIDER (Max 2 av samma fiendetyp per strid)
        int remainingCp = maxCp;
        int maxEnemies = MAX_ENEMIES_IN_COMBAT;
        Map<EnemyType, Integer> typeCounts = new HashMap<>();

        while (remainingCp > maxCp / 5 && !regularPool.isEmpty() && livingEnemies.size() < maxEnemies) {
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

        // Säkerhetsnät om CP-budgeten var för låg för kvarvarande pool
        if (livingEnemies.isEmpty()) {
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite()) {
                    livingEnemies.add(new Enemy(type));
                    break;
                }
            }
        }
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
        return level % 4 == 2; // Andra fighten i varje akt (level 2, 6, 10, 14)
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

    public CardType getActEliteCard() {
        EnemyType eliteEnemy = getActEliteEnemy();
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.ELITE && card.getSourceEnemy() == eliteEnemy) {
                return card;
            }
        }
        return CardType.ELITE_LIONFISH;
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
        if (eliteBattle) {
            total = (int) Math.round(total * GameBalance.ELITE_GOLD_MULTIPLIER);
        }
        return total;
    }

    public int getBattleCreditReward() {
        return getBattleGoldReward();
    }
}
