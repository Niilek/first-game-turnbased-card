package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public class Enemy {
    private final Random rand = new Random();
    private final String enemyName;
    private final int attackDamage;
    private final int cp;
    private int hp;
    private int block;

    public Enemy(EnemyType type) {
        this.enemyName = type.getName();
        this.attackDamage = type.getDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
        this.block = 0;
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int getCreditReward() {
        return (cp * 4) + rand.nextInt(cp * 2 + 1);
    }


    //Alla getters
    public String getEnemyName() {
        return enemyName;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public int getHp() {
        return hp;
    }

    public int getBlock() {
        return block;
    }
}
