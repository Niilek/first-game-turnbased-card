package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class EncounterLogic {
    public static final int MAX_ACTS = 4;
    public static final int MAX_ENEMIES_IN_COMBAT = 4;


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

        int cpBudget = 3 + (level / 2) + (eliteBattle ? 2 : 0);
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

        // 2. VANLIGA STRIDER & ELITE-STRIDER
        int remainingCp = maxCp;
        int maxEnemies = MAX_ENEMIES_IN_COMBAT;


        List<EnemyType> biomePool = new ArrayList<>();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && !type.isBoss()) {
                biomePool.add(type);
            }
        }

        // I Elite Battles: lägg alltid till biotopens riktiga Elite-fiende först och prioritera starkare minions
        if (eliteBattle) {
            EnemyType eliteType = getActEliteEnemy();
            livingEnemies.add(new Enemy(eliteType));
            remainingCp = Math.max(0, remainingCp - eliteType.getCp());

            List<EnemyType> strongPool = new ArrayList<>();
            for (EnemyType type : biomePool) {
                if (type.getCp() >= 2) {
                    strongPool.add(type);
                }
            }
            if (!strongPool.isEmpty()) {
                biomePool = strongPool;
            }
        }

        while (remainingCp > maxCp / 5 && !biomePool.isEmpty() && livingEnemies.size() < maxEnemies) {
            EnemyType randomType = biomePool.get(rand.nextInt(biomePool.size()));
            if (randomType.getCp() <= remainingCp) {
                livingEnemies.add(new Enemy(randomType));
                remainingCp -= randomType.getCp();
            } else {
                biomePool.remove(randomType);
            }
        }

        // Blanda ordningen så att Elite-fienden inte alltid står längst fram!
        Collections.shuffle(livingEnemies);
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
            total = (int) Math.round(total * 1.6);
        }
        return total;
    }

    public int getBattleCreditReward() {
        return getBattleGoldReward();
    }

}
