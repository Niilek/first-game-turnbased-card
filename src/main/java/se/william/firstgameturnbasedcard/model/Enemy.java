package se.william.firstgameturnbasedcard.model;

public class Enemy {
    private final String enemyName;
    private final int attackDamage;
    private int hp;

    public Enemy(String enemyName, int attackDamage, int hp) {
        this.enemyName = enemyName;
        this.attackDamage = attackDamage;
        this.hp = hp;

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
