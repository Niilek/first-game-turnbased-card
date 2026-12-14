package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EncounterLogic {
    private List<Enemy> livingEnemies;
    private int level;

    public EncounterLogic() {
        this.livingEnemies = new ArrayList<>();
        this.level = 1;
    }

    public List<Enemy> prepareNextBattle(Player player) {
        generateEncounter(3 + (level / 3));
        player.getHand().clear();
        player.getDeck().shuffleDeck();
        player.prepareBattleFlags();
        return livingEnemies;
    }

    public void generateEncounter(int maxCp) {
        livingEnemies.clear();
        Random rand = new Random();
        int remainingCp = maxCp;
        EnemyType[] allTypes = EnemyType.values();
        while (remainingCp > maxCp / 5) {
            EnemyType randomType = allTypes[rand.nextInt(allTypes.length)];
            if (randomType.getCp() <= remainingCp) {
                livingEnemies.add(new Enemy(randomType));
                remainingCp -= randomType.getCp();
            }
        }
    }

    public void lvlIncrease() {
        this.level++;
    }

    //All getters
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

    public int getLevel() {
        return level;
    }

    public int getBattleCreditReward() {
        int total = 0;
        for (Enemy enemy : livingEnemies) {
            total += enemy.getCreditReward();
        }
        return total;
    }

}
