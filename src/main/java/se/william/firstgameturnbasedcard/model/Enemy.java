package se.william.firstgameturnbasedcard.model;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

public class Enemy {

    public enum IntentType {
        ATTACK,         // Ren attack (rött svärd)
        POISON_ATTACK,  // Svagare attack + lägger Poison (grönt svärd/droppe)
        DEFEND,         // Bygger upp sitt Block (blå sköld)
        BUFF_ARMOR      // Ökar sin Armor (gul/grå sköld med pil upp)
    }

    private final Random rand = new Random();
    private final EnemyType type;
    private final String enemyName;
    private final int minDamage;
    private final int maxDamage;
    private final int cp;
    private final int baseBlock;
    private int hp;
    private int block;
    private int armor;
    private int poison = 0;
    private final boolean isBoss;
    private final double poisonResistance;
    private int turnCount = 0;

    private IntentType nextIntent;
    private int intentValue;      // Skada eller Block som visas ovanför fienden
    private int intentSecondary;  // T.ex. antal Poison eller Armor-ökning

    public Enemy(EnemyType type) {
        this.type = type;
        this.enemyName = type.getName();
        this.minDamage = type.getMinDamage();
        this.maxDamage = type.getMaxDamage();
        this.hp = type.getMaxHp();
        this.cp = type.getCp();
        this.baseBlock = type.getBlock();
        this.block = type.getBlock();
        this.armor = type.getArmor();
        this.isBoss = type.isBoss();
        this.poisonResistance = type.getPoisonResistance();

        rollNextIntent(); // Förbered första rundans drag direkt!
    }

    public void rollNextIntent() {
        turnCount++;
        int roll = ThreadLocalRandom.current().nextInt(100);

        // 1. UNIKA 3-TURSCYKLER FÖR BOSSAR
        if (type.isBoss()) {
            int phase = (turnCount - 1) % 3;
            switch (type) {
                case ANGLERFISH -> {
                    if (phase == 0) {
                        nextIntent = IntentType.POISON_ATTACK;
                        intentValue = Math.max(1, minDamage / 2);
                        intentSecondary = 2;
                    } else if (phase == 1) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 5;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                        intentSecondary = 0;
                    }
                }
                case ANKYLOSAURUS -> {
                    if (phase == 0 && armor < 5) {
                        nextIntent = IntentType.BUFF_ARMOR;
                        intentValue = 1;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 6;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = maxDamage; // Tungt svansslag!
                        intentSecondary = 0;
                    }
                }
                case SOLAR_ARCHON -> {
                    if (phase == 0 && armor < 6) {
                        nextIntent = IntentType.BUFF_ARMOR;
                        intentValue = 1;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.ATTACK;
                        intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = maxDamage + 2; // Överladdad stjärnattack!
                        intentSecondary = 0;
                    }
                }
                default -> { // STARFIRE_DRAGON
                    if (phase == 0) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 8;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.ATTACK;
                        intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = maxDamage + 3; // Supernova!
                        intentSecondary = 0;
                    }
                }
            }
            return;
        }

        // 2. VANLIGA FIENDER & ELITES: Balanserade roller
        boolean canPoison = (type == EnemyType.MORAY || type == EnemyType.LIONFISH
                || type == EnemyType.SABRE_TOOTH || type == EnemyType.TEMPLE_BASILISK
                || type == EnemyType.ASTRAL_OCTOPUS);

        if (canPoison && roll < 32) {
            nextIntent = IntentType.POISON_ATTACK;
            intentValue = Math.max(1, minDamage / 2);
            intentSecondary = (type.getAct() >= 3) ? 3 : 2;
        } else if (type.getArmor() > 0 && armor < type.getArmor() + 3 && roll < 52) {
            nextIntent = IntentType.BUFF_ARMOR;
            intentValue = 1;
            intentSecondary = 0;
        } else if (type.getBlock() > 0 && roll < 72) {
            nextIntent = IntentType.DEFEND;
            intentValue = Math.max(2, type.getBlock() + type.getAct());
            intentSecondary = 0;
        } else {
            nextIntent = IntentType.ATTACK;
            intentValue = ThreadLocalRandom.current().nextInt(minDamage, maxDamage + 1);
            intentSecondary = 0;
        }
    }

    // Kör fiendens tur och rullar fram nästa intent direkt efteråt
    public void performTurn(Player player) {
        if (!isAlive()) return;

        switch (nextIntent) {
            case ATTACK -> player.takeDamage(intentValue);
            case POISON_ATTACK -> {
                int dmgTaken = player.takeDamage(intentValue);
                if (dmgTaken != -1) {
                    player.addPoison(intentSecondary);
                }
            }

            case DEFEND -> this.block = Math.max(this.block, intentValue);
            case BUFF_ARMOR -> this.armor += intentValue;
        }

        rollNextIntent();
    }

    private int rollDamage() {
        if (maxDamage <= minDamage) return minDamage;
        return minDamage + rand.nextInt(maxDamage - minDamage + 1);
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

    // Getters för UI & strid
    public EnemyType getType() {return type;}

    public String getEnemyName() {return enemyName;}

    public int getAttackDamage() {return intentValue;} // Bakåtkompatibel med din gamla UI-kod!

    public IntentType getNextIntent() {return nextIntent;}

    public int getIntentValue() {return intentValue;}

    public int getIntentSecondary() {return intentSecondary;}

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

