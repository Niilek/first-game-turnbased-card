package se.william.firstgameturnbasedcard.model;

import java.util.Random;

public class Enemy {
    private final Random rand = new Random();
    private final String enemyName;
    private final int attackDamage;
    private final int cp;
    private final int baseBlock;
    private int hp;
    private int block;
    private int armor;
    private int poison = 0;
    private final boolean isBoss;
    private final double poisonResistance;

    public Enemy(EnemyType type) {
        this.enemyName = type.getName();
        this.attackDamage = type.getDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
        this.baseBlock = type.getBlock();
        this.block = type.getBlock();
        this.armor = type.getArmor();
        this.isBoss = type.isBoss();
        this.poisonResistance = type.getPoisonResistance();
    }

    public void takeDamage(int damage) {
        int damageAfterArmor = Math.max(0, damage - armor);
        int remainingDamage = Math.max(0, damageAfterArmor - block);
        if (block >= damageAfterArmor) {
            block -= damageAfterArmor;
        } else {
            block = 0;
            hp = Math.max(0, hp - remainingDamage);
        }
    }

    public boolean tryRestoreBlock() {
        if (baseBlock > 0 && block < baseBlock && rand.nextInt(100) < 30) {
            this.block = baseBlock;
            return true;
        }
        return false;
    }


    public boolean isAlive() {
        return hp > 0;
    }

    public int getCreditReward() {
        int base = (cp * 2) + rand.nextInt(cp + 1);
        return isBoss ? base + 5 : base;
    }

    public int triggerPoison() {
        if (poison <= 0) {
            return 0;
        }
        int dmg = poison;
        hp = Math.max(0, hp - dmg);
        poison--;
        return dmg;
    }

    // All getters & setters
    public String getEnemyName() {return enemyName;}

    public int getAttackDamage() {return attackDamage;}

    public int getHp() {return hp;}

    public int getBlock() {return block;}

    public int getArmor() {return armor;}

    public int getPoison() {return poison;}

    public void setPoison(int newPoison) {
        if (newPoison > this.poison) {
            int added = newPoison - this.poison;
            int effectiveAdded = 0;
            for (int i = 0; i < added; i++) {
                if (rand.nextDouble() >= poisonResistance) {
                    effectiveAdded++;
                }
            }
            this.poison += effectiveAdded;
        } else {
            this.poison = newPoison;
        }
    }

    public double getPoisonResistance() {return poisonResistance;}

    public boolean isBoss() {return isBoss;}
}
