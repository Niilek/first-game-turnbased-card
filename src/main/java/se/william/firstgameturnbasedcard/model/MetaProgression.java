package se.william.firstgameturnbasedcard.model;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class MetaProgression {

    public enum Upgrade {
        GOLD("Merchant's Favor", "+15 Starting Gold per rank", 4, 8, 10),           // 8 -> 18 -> 28 -> 38 (Totalt: 92)
        MAX_HP("Vitality Core", "+5 Max & Starting HP per rank", 4, 10, 12),        // 10 -> 22 -> 34 -> 46 (Totalt: 112)
        START_BLOCK("Vanguard Bulwark", "+3 Starting Block each turn per rank", 2, 12, 18), // 12 -> 30 (Totalt: 42)
        ARMOR("Reinforced Plating", "+1 Starting Armor per rank", 2, 30, 50),       // 30 -> 80 (Totalt: 110)
        ARMOR_PEN("Shatter Edge", "+1 Armor Penetration per rank", 2, 25, 45);      // 25 -> 70 (Totalt: 95)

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
        public int getCostForRank(int currentRank) { return baseCost + (currentRank * costStep); }
    }

    private static final MetaProgression INSTANCE = new MetaProgression();
    private final Path savePath;
    private int startBlockRank = 0;
    private int astralShards = 0;
    private int goldRank = 0;
    private int maxHpRank = 0;
    private int armorRank = 0;
    private int armorPenRank = 0;

    private MetaProgression() {
        this.savePath = Paths.get(System.getProperty("user.home"), ".firstgameturnbasedcard", "meta.properties");
        load();
    }

    public static MetaProgression getInstance() {
        return INSTANCE;
    }

    // ==========================================
    // APPLICERA BONUSAR PÅ EN NY RUN
    // ==========================================
    public void applyToNewRun(Player player) {
        if (player == null) return;
        if (startBlockRank > 0) player.increaseTurnStartBlock(startBlockRank * 3);
        if (goldRank > 0) {
            player.gainGold(goldRank * 15);
        }
        if (maxHpRank > 0) {
            player.increaseMaxHealth(maxHpRank * 5);
        }
        if (armorRank > 0) {
            player.increaseBaseArmor(armorRank);
        }
        if (armorPenRank > 0) {
            player.increaseArmorPenetration(armorPenRank);
        }
    }

    public void applyDevOverride(int gold, int maxHp, int startBlock, int armor, int armorPen) {
        this.goldRank = Math.max(0, Math.min(Upgrade.GOLD.getMaxRank(), gold));
        this.maxHpRank = Math.max(0, Math.min(Upgrade.MAX_HP.getMaxRank(), maxHp));
        this.startBlockRank = Math.max(0, Math.min(Upgrade.START_BLOCK.getMaxRank(), startBlock));
        this.armorRank = Math.max(0, Math.min(Upgrade.ARMOR.getMaxRank(), armor));
        this.armorPenRank = Math.max(0, Math.min(Upgrade.ARMOR_PEN.getMaxRank(), armorPen));
    }

    // ==========================================
    // AKT-SKALAD BELÖNING (Litet i Akt 1-2, Stort i Akt 3-4)
    // ==========================================
    public int awardRunShards(int levelReached, int bossesDefeated, boolean victory) {
        return awardRunShards(levelReached, 0, bossesDefeated, victory);
    }

    public int awardRunShards(int levelReached, int elitesDefeated, int bossesDefeated, boolean victory) {
        int earned = 0;

        // Poäng per klarad/nådd level beroende på Akt
        for (int lvl = 1; lvl <= levelReached; lvl++) {
            int act = ((lvl - 1) / 4) + 1;
            earned += switch (act) {
                case 1 -> 2;  // Akt 1: små belöningar
                case 2 -> 3;  // Akt 2: måttliga belöningar
                case 3 -> 6;  // Akt 3 ("väggen"): dubbelt så mycket
                default -> 9; // Akt 4: hög utdelning
            };
        }

        // Bonus för besegrade Elites
        earned += Math.max(0, elitesDefeated) * 5;

        // Eskalerande boss-bonus (Akt 1 = +6, Akt 2 = +12, Akt 3 = +22, Akt 4 = +32)
        for (int b = 1; b <= bossesDefeated; b++) {
            earned += switch (b) {
                case 1 -> 6;
                case 2 -> 12;
                case 3 -> 22;
                default -> 32;
            };
        }

        if (victory) {
            earned += 25;
        }

        if (earned > 0) {
            astralShards += earned;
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
            case MAX_HP -> maxHpRank;
            case START_BLOCK -> startBlockRank;
            case ARMOR -> armorRank;
            case ARMOR_PEN -> armorPenRank;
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
        maxHpRank = 0;
        armorRank = 0;
        armorPenRank = 0;
        save();
    }

    public boolean canPurchase(Upgrade upgrade) {
        int rank = getRank(upgrade);
        return rank < upgrade.getMaxRank() && astralShards >= upgrade.getCostForRank(rank);
    }

    public boolean purchase(Upgrade upgrade) {
        if (!canPurchase(upgrade)) return false;
        int rank = getRank(upgrade);
        astralShards -= upgrade.getCostForRank(rank);

        switch (upgrade) {
            case GOLD -> goldRank++;
            case MAX_HP -> maxHpRank++;
            case START_BLOCK -> startBlockRank++;
            case ARMOR -> armorRank++;
            case ARMOR_PEN -> armorPenRank++;
        }
        save();
        return true;
    }

    public int getAstralShards() {
        return astralShards;
    }

    // ==========================================
    // SPARA & LADDA TILL FIL
    // ==========================================
    public void save() {
        try {
            Files.createDirectories(savePath.getParent());
            Properties props = new Properties();
            props.setProperty("astralShards", String.valueOf(astralShards));
            props.setProperty("goldRank", String.valueOf(goldRank));
            props.setProperty("maxHpRank", String.valueOf(maxHpRank));
            props.setProperty("armorRank", String.valueOf(armorRank));
            props.setProperty("armorPenRank", String.valueOf(armorPenRank));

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
            goldRank = parseClamped(props.getProperty("goldRank"), 0, Upgrade.GOLD.getMaxRank());
            maxHpRank = parseClamped(props.getProperty("maxHpRank"), 0, Upgrade.MAX_HP.getMaxRank());
            armorRank = parseClamped(props.getProperty("armorRank"), 0, Upgrade.ARMOR.getMaxRank());
            armorPenRank = parseClamped(props.getProperty("armorPenRank"), 0, Upgrade.ARMOR_PEN.getMaxRank());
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
