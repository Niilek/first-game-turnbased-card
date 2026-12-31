package se.william.firstgameturnbasedcard.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class MetaProgression {

    public static final int RANK_2_SHARD_THRESHOLD = 500; // ~12 runs handikapp-upplåsning

    public enum Upgrade {
        GOLD("Merchant's Favor", "+10 Starting Gold per rank", 4, 12, 18),
        THORNS("Barbed Carapace", "+1 Thorns per rank", 3, 20, 45),
        START_BLOCK("Vanguard Bulwark", "+2 Starting Block each turn per rank", 3, 25, 40),
        CRIT_CHANCE("Keen Instincts", "+3% Base Crit Chance per rank", 3, 30, 55),
        CRIT_DAMAGE("Lethal Precision", "+15% Crit Damage Multiplier per rank", 2, 40, 75),
        ARMOR_PEN("Shatter Edge", "+1 Armor Penetration per rank", 3, 45, 70),
        ARMOR("Reinforced Plating", "+1 Starting Armor per rank", 3, 50, 70),
        BONUS_DAMAGE("Primal Might", "+1 Attack Damage per rank", 3, 55, 75);

        private final String displayName;
        private final String description;
        private final int maxRank;
        private final int baseCost;
        private final int costStep;

        Upgrade(String displayName, String description, int maxRank, int baseCost, int costStep) {
            this.displayName = displayName;
            this.description = description;
            this.maxRank = maxRank;
            this.baseCost = baseCost;
            this.costStep = costStep;
        }

        public String getDisplayName() { return displayName; }
        public String getDescription() { return description; }
        public int getMaxRank() { return maxRank; }
        public int getCostForRank(int currentRank) {
            if (this == THORNS && currentRank == 2) return 150;
            if (this == START_BLOCK && currentRank == 2) return 125;
            if (this == CRIT_CHANCE && currentRank == 2) return 155;
            if (this == ARMOR_PEN && currentRank == 2) return 200;
            if (this == ARMOR && currentRank == 2) return 210;
            if (this == BONUS_DAMAGE && currentRank == 2) return 225;
            return baseCost + (currentRank * costStep);
        }
    }

    private static final MetaProgression INSTANCE = new MetaProgression();
    private final Path savePath;
    private int astralShards = 0;
    private int totalShardsEarned = 0;
    private boolean act4Cleared = false;

    private int goldRank = 0;
    private int thornsRank = 0;
    private int startBlockRank = 0;
    private int critChanceRank = 0;
    private int critDamageRank = 0;
    private int armorRank = 0;
    private int armorPenRank = 0;
    private int damageRank = 0;

    private MetaProgression() {
        this.savePath = Paths.get(System.getProperty("user.home"), ".firstgameturnbasedcard", "meta.properties");
        load();
    }

    public static MetaProgression getInstance() {
        return INSTANCE;
    }

    // ==========================================
    // DYNAMISK UPPLÅSNING (Akt 1-4 vs Handikapp vs Akt 5+)
    // ==========================================
    public int getUnlockedMaxRank(Upgrade upgrade) {
        boolean midProgressionUnlocked = act4Cleared || totalShardsEarned >= RANK_2_SHARD_THRESHOLD;
        return switch (upgrade) {
            case GOLD -> upgrade.getMaxRank();
            case START_BLOCK, THORNS -> act4Cleared ? 3 : 2;
            case CRIT_DAMAGE -> midProgressionUnlocked ? 2 : 1;
            case CRIT_CHANCE, ARMOR, ARMOR_PEN, BONUS_DAMAGE -> {
                if (act4Cleared) yield 3;
                if (midProgressionUnlocked) yield 2;
                yield 1;
            }
        };
    }

    public String getLockHint(Upgrade upgrade) {
        int unlocked = getUnlockedMaxRank(upgrade);
        if (unlocked >= upgrade.getMaxRank()) return null;
        if (unlocked == 0) {
            int remaining = Math.max(0, RANK_2_SHARD_THRESHOLD - totalShardsEarned);
            return "Unlocks after Act IV (or " + remaining + " more Shards earned)";
        }
        if (unlocked == 1) {
            int remaining = Math.max(0, RANK_2_SHARD_THRESHOLD - totalShardsEarned);
            return "Rank 2 unlocks after Act IV (or " + remaining + " more Shards earned)";
        }
        return "Rank 3 unlocks after clearing Act IV";
    }


    public void markAct4Cleared() {
        if (!this.act4Cleared) {
            this.act4Cleared = true;
            save();
        }
    }

    public boolean isAct4Cleared() { return act4Cleared; }
    public int getTotalShardsEarned() { return totalShardsEarned; }

    // ==========================================
    // APPLICERA BONUSAR PÅ EN NY RUN
    // ==========================================
    public void applyToNewRun(Player player) {
        if (player == null) return;
        if (startBlockRank > 0) player.increaseTurnStartBlock(startBlockRank * 2);
        if (goldRank > 0) player.gainGold(goldRank * 10);
        if (thornsRank > 0) player.increaseBaseThorns(thornsRank);
        if (critChanceRank > 0) player.increasePermanentCritChance(critChanceRank * 3);
        if (critDamageRank > 0) player.increaseCritDamageMultiplier(critDamageRank * GameBalance.META_CRIT_DMG_STEP);
        if (armorRank > 0) player.increaseBaseArmor(armorRank);
        if (armorPenRank > 0) player.increaseArmorPenetration(armorPenRank);
        if (damageRank > 0) player.increasePermanentDamage(damageRank);
    }

    public void applyDevOverride(int gold, int thorns, int startBlock, int armor, int armorPen) {
        this.goldRank = Math.max(0, Math.min(Upgrade.GOLD.getMaxRank(), gold));
        this.thornsRank = Math.max(0, Math.min(Upgrade.THORNS.getMaxRank(), thorns));
        this.startBlockRank = Math.max(0, Math.min(Upgrade.START_BLOCK.getMaxRank(), startBlock));
        this.armorRank = Math.max(0, Math.min(Upgrade.ARMOR.getMaxRank(), armor));
        this.armorPenRank = Math.max(0, Math.min(Upgrade.ARMOR_PEN.getMaxRank(), armorPen));
    }

    // ==========================================
    // AKT-SKALAD BELÖNING
    // ==========================================
    public int awardRunShards(int levelReached, int bossesDefeated, boolean victory) {
        return awardRunShards(levelReached, 0, bossesDefeated, victory);
    }

    public int awardRunShards(int levelReached, int elitesDefeated, int bossesDefeated, boolean victory) {
        int earned = 0;
        for (int lvl = 1; lvl <= levelReached; lvl++) {
            int act = ((lvl - 1) / 4) + 1;
            earned += switch (act) {
                case 1 -> 2;
                case 2 -> 3;
                case 3 -> 6;
                case 4 -> 9;
                default -> 12;
            };
        }
        earned += Math.max(0, elitesDefeated) * 5;

        for (int b = 1; b <= bossesDefeated; b++) {
            earned += switch (b) {
                case 1 -> 6;
                case 2 -> 12;
                case 3 -> 22;
                case 4 -> 32;
                default -> 45;
            };
        }

        if (victory) {
            earned += 25;
            act4Cleared = true;
        }

        if (earned > 0) {
            astralShards += earned;
            totalShardsEarned += earned;
            save();
        }
        return earned;
    }

    // ==========================================
    // KÖP & GRATIS RESPEC
    // ==========================================
    public int getRank(Upgrade upgrade) {
        return switch (upgrade) {
            case GOLD -> goldRank;
            case THORNS -> thornsRank;
            case START_BLOCK -> startBlockRank;
            case CRIT_CHANCE -> critChanceRank;
            case CRIT_DAMAGE -> critDamageRank;
            case ARMOR -> armorRank;
            case ARMOR_PEN -> armorPenRank;
            case BONUS_DAMAGE -> damageRank;
        };
    }

    public int getTotalSpentShards() {
        int spent = 0;
        for (Upgrade upg : Upgrade.values()) {
            int currentRank = getRank(upg);
            for (int r = 0; r < currentRank; r++) {
                spent += upg.getCostForRank(r);
            }
        }
        return spent;
    }

    public boolean canRespec() {
        return getTotalSpentShards() > 0;
    }

    public void respecAll() {
        int refund = getTotalSpentShards();
        if (refund <= 0) return;

        astralShards += refund;
        goldRank = 0;
        thornsRank = 0;
        startBlockRank = 0;
        critChanceRank = 0;
        critDamageRank = 0;
        armorRank = 0;
        armorPenRank = 0;
        damageRank = 0;
        save();
    }

    public boolean canPurchase(Upgrade upgrade) {
        int rank = getRank(upgrade);
        return rank < getUnlockedMaxRank(upgrade) && astralShards >= upgrade.getCostForRank(rank);
    }

    public boolean purchase(Upgrade upgrade) {
        if (!canPurchase(upgrade)) return false;
        int rank = getRank(upgrade);
        astralShards -= upgrade.getCostForRank(rank);

        switch (upgrade) {
            case GOLD -> goldRank++;
            case THORNS -> thornsRank++;
            case START_BLOCK -> startBlockRank++;
            case CRIT_CHANCE -> critChanceRank++;
            case CRIT_DAMAGE -> critDamageRank++;
            case ARMOR -> armorRank++;
            case ARMOR_PEN -> armorPenRank++;
            case BONUS_DAMAGE -> damageRank++;
        }
        save();
        return true;
    }

    public int getAstralShards() { return astralShards; }

    // ==========================================
    // SPARA & LADDA TILL FIL
    // ==========================================
    public void save() {
        try {
            Files.createDirectories(savePath.getParent());
            Properties props = new Properties();
            props.setProperty("astralShards", String.valueOf(astralShards));
            props.setProperty("totalShardsEarned", String.valueOf(totalShardsEarned));
            props.setProperty("act4Cleared", String.valueOf(act4Cleared));
            props.setProperty("goldRank", String.valueOf(goldRank));
            props.setProperty("thornsRank", String.valueOf(thornsRank));
            props.setProperty("startBlockRank", String.valueOf(startBlockRank));
            props.setProperty("critChanceRank", String.valueOf(critChanceRank));
            props.setProperty("critDamageRank", String.valueOf(critDamageRank));
            props.setProperty("armorRank", String.valueOf(armorRank));
            props.setProperty("armorPenRank", String.valueOf(armorPenRank));
            props.setProperty("damageRank", String.valueOf(damageRank));
            try (OutputStream out = Files.newOutputStream(savePath)) {
                props.store(out, "FirstGameTurnBasedCard Meta-Progression");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void load() {
        if (!Files.exists(savePath)) return;
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(savePath)) {
            props.load(in);
            astralShards = parseClamped(props.getProperty("astralShards"), 0, 999_999);
            totalShardsEarned = parseClamped(props.getProperty("totalShardsEarned"), astralShards, 9_999_999);
            act4Cleared = Boolean.parseBoolean(props.getProperty("act4Cleared", "false"));
            goldRank = parseClamped(props.getProperty("goldRank"), 0, Upgrade.GOLD.getMaxRank());
            thornsRank = parseClamped(props.getProperty("thornsRank"), 0, Upgrade.THORNS.getMaxRank());
            startBlockRank = parseClamped(props.getProperty("startBlockRank"), 0, Upgrade.START_BLOCK.getMaxRank());
            critChanceRank = parseClamped(props.getProperty("critChanceRank"), 0, Upgrade.CRIT_CHANCE.getMaxRank());
            critDamageRank = parseClamped(props.getProperty("critDamageRank"), 0, Upgrade.CRIT_DAMAGE.getMaxRank());
            armorRank = parseClamped(props.getProperty("armorRank"), 0, Upgrade.ARMOR.getMaxRank());
            armorPenRank = parseClamped(props.getProperty("armorPenRank"), 0, Upgrade.ARMOR_PEN.getMaxRank());
            damageRank = parseClamped(props.getProperty("damageRank"), 0, Upgrade.BONUS_DAMAGE.getMaxRank());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private int parseClamped(String raw, int min, int max) {
        if (raw == null) return min;
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(raw.trim())));
        } catch (NumberFormatException e) {
            return min;
        }
    }
}
