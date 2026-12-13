package se.william.firstgameturnbasedcard.model;

import java.util.List;

public class Enemy {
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
        this.block = block;
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    public boolean isAlive() {
        return hp > 0;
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
