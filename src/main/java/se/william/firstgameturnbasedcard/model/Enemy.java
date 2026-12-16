package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public class Enemy {
    private final Random rand = new Random();
    private final String enemyName;
    private final int attackDamage;
    private final int cp;
    private int hp;
    private int block;
    private int poison;
    private final boolean isBoss;

    public Enemy(EnemyType type) {
        this.enemyName = type.getName();
        this.attackDamage = type.getDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
        this.block = 0;
        this.poison = 0;
        this.isBoss = type.isBoss();
    }

    public void takeDamage(int damage) {
        hp = Math.max(0, hp - damage);
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public int getCreditReward() {
        int base = (cp * 2) + rand.nextInt(cp + 1);
        return isBoss ? base + 5 : base;
    }

    public void addPoison(int amount) {
        this.poison += amount;
    }

    public int triggerPoison() {
        if (poison <= 0) {
            return 0;
        }
        int dmg = poison;
        takeDamage(dmg);
        poison--;
        return dmg;
    }

    //Alla getters
    public String getEnemyName() {return enemyName;}

    public int getAttackDamage() {return attackDamage;}

    public int getHp() {return hp;}

    public int getBlock() {return block;}

    public int getPoison() {return poison;}

    public void setPoison(int newPoison) {this.poison = newPoison;}

    public boolean isBoss() {return isBoss;}

}
