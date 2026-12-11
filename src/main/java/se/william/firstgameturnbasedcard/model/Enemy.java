package se.william.firstgameturnbasedcard.model;

import java.util.List;

public class Enemy {
    private final String enemyName;
    private final int attackDamage;
    private int hp;
    private final int cp;

    public Enemy(EnemyType type) {
        this.enemyName = type.getName();
        this.attackDamage = type.getDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
    }
    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    public boolean isAlive () {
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
}
