package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EncounterLogic {
    public static final int MAX_ACTS = 4; // Ändra bara här om du lägger till Akt 5 framöver

    private List<Enemy> livingEnemies;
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
        int currentAct = getCurrentAct();

        if (level % 4 == 0) {
            for (EnemyType type : EnemyType.values()) {
                if (type.getAct() == currentAct && type.isBoss()) {
                    livingEnemies.add(new Enemy(type));
                    return;
                }
            }
        }

        List<EnemyType> actPool = new ArrayList<>();
        for (EnemyType type : EnemyType.values()) {
            if (type.getAct() == currentAct && !type.isBoss()) {
                actPool.add(type);
            }
        }

        Random rand = new Random();
        int remainingCp = maxCp;
        while (remainingCp > maxCp / 5 && !actPool.isEmpty()) {
            EnemyType randomType = actPool.get(rand.nextInt(actPool.size()));
            if (randomType.getCp() <= remainingCp) {
                livingEnemies.add(new Enemy(randomType));
                remainingCp -= randomType.getCp();
            } else {
                actPool.remove(randomType); // Ta bort för dyra fiender så loopen aldrig fastnar
            }
        }
    }

    public int getCurrentAct() {
        return Math.min(MAX_ACTS, ((level - 1) / 4) + 1);
    }

    public boolean isGameCompleted() {
        return level > MAX_ACTS * 4;
    }

    public boolean isEliteChoiceAvailable() {
        return level % 4 == 2; // Andra fighten i varje akt (level 2, 6, 10, 14)
    }

    public CardType getActEliteCard() {
        return switch (getCurrentAct()) {
            case 1 -> CardType.ELITE_LIONFISH;
            case 2 -> CardType.ELITE_SABRE_TOOTH;
            case 3 -> CardType.ELITE_OGRE_CHIEF;
            default -> CardType.ELITE_NEBULA_MANTIS;
        };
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

    // All getters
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

    public int getBattleCreditReward() {
        int total = 0;
        for (Enemy enemy : livingEnemies) {
            total += enemy.getCreditReward();
        }
        if (eliteBattle) {
            total = (int) Math.round(total * 1.6);
        }
        return total;
    }
}
