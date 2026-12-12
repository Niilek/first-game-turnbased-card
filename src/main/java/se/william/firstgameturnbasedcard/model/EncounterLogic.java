package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class EncounterLogic {
    private List<Enemy> livingEnemies;

    public EncounterLogic() {
        this.livingEnemies = new ArrayList<>();
    }

    public void generateEncounter(int maxCp) {
        livingEnemies.clear();
        Random rand = new Random();
        int remainingCp = maxCp;
        EnemyType[] allTypes = EnemyType.values();
        while (remainingCp > 0) {
            EnemyType randomType = allTypes[rand.nextInt(allTypes.length)];
            if (randomType.getCp() <= remainingCp) {
                livingEnemies.add(new Enemy(randomType));
                remainingCp -= randomType.getCp();
            }
        }
    }

    //All getters
    public List<Enemy> getLivingEnemies() {
        return livingEnemies;
    }
    public boolean hasAliveEnemies(){
        for (Enemy enemy : livingEnemies) {
            if (enemy.isAlive()){
                return true;
            }
        }
        return false;
    }
}
