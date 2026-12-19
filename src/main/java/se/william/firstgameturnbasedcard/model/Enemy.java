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

        rollNextIntent();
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
                        intentValue = Math.max(2, minDamage / 2);
                        intentSecondary = 3; // 3 Poison oblockat (1 om helt blockat) -> 6 total skada över tid!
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
                        intentValue = maxDamage;
                        intentSecondary = 0;
                    }
                }
                case FORGE_COLOSSUS -> {
                    if (phase == 0 && armor < 6) {
                        nextIntent = IntentType.BUFF_ARMOR;
                        intentValue = 1;
                        intentSecondary = 0;
                    } else if (phase == 1) {
                        nextIntent = IntentType.DEFEND;
                        intentValue = 7;
                        intentSecondary = 0;
                    } else {
                        nextIntent = IntentType.ATTACK;
                        intentValue = maxDamage + 2; // Överhettat hammarslag!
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
                        intentValue = maxDamage + 2;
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
                        intentValue = maxDamage + 3;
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

        if (canPoison && roll < 34) {
            nextIntent = IntentType.POISON_ATTACK;
            intentValue = Math.max(1, minDamage / 2);
            intentSecondary = switch (type.getAct()) {
                case 1 -> 3; // 3 Poison (6 total dmg) -> 1 Poison om helt blockat
                case 2 -> 4; // 4 Poison (10 total dmg) -> 2 Poison om helt blockat
                default -> 5; // Act 3-4: 5 Poison (15 total dmg) -> 2 Poison om helt blockat
            };
        }

    }

    public void performTurn(Player player) {
        if (!isAlive()) return;

        switch (nextIntent) {
            case ATTACK -> player.takeDamage(intentValue);
            case POISON_ATTACK -> {
                int dmgTaken = player.takeDamage(intentValue);
                if (dmgTaken > 0) {
                    // Oblockad träff: full mängd gift appliceras (prövas mot spelarens Armor Poison Resistance)
                    player.addPoison(intentSecondary);
                } else if (dmgTaken == 0) {
                    // Helt blockad attack: halverar mängden gift som tränger igenom skölden
                    int reducedPoison = intentSecondary / 2;
                    if (reducedPoison > 0) {
                        player.addPoison(reducedPoison);
                    }
                }
                // Om dmgTaken == -1 (Dodged): 0 gift appliceras
            }
            case DEFEND -> this.block = Math.max(this.block, intentValue);
            case BUFF_ARMOR -> this.armor += intentValue;
        }

        rollNextIntent();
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
    public EnemyType getType() { return type; }
    public String getEnemyName() { return enemyName; }
    public int getAttackDamage() { return intentValue; }
    public IntentType getNextIntent() { return nextIntent; }
    public int getIntentValue() { return intentValue; }
    public int getIntentSecondary() { return intentSecondary; }
    public int getHp() { return hp; }
    public int getBlock() { return block; }
    public int getArmor() { return armor; }
    public int getPoison() { return poison; }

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

    public double getPoisonResistance() { return poisonResistance; }
    public boolean isBoss() { return isBoss; }
}
