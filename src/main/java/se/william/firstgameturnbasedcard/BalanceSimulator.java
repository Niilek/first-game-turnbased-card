package se.william.firstgameturnbasedcard;

import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class BalanceSimulator {
    private static final int SIMULATIONS_PER_CLASS = 500;

    public static void main(String[] args) {
        System.out.println("=== EVOLUTION ASCENDANT: KAMPANJ- & BALANSSIMULATOR (START FRÅN 0 SHARDS) ===\n");
        runCampaignDashboard(true);  // Greedy Path (tar Elites)
        runBossRelicImpactSummary(); // Jämför Boss-reliker på verklig kampanj
    }
    private static void runRealisticCampaignProgression() {
        int playersPerClass = 200;
        int maxRuns = 15;
        System.out.println("=========================================================================================================================");
        System.out.println("=== VERKLIG RUN-BY-RUN PROGRESSION (Faktiska Shards + Auto-Respec per Run, Greedy Path) ===");
        System.out.println("=========================================================================================================================");

        List<PlayerClass> classes = List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER);

        for (PlayerClass pClass : classes) {
            int[] runClearCount = new int[maxRuns + 1];
            int[] cumulativeFirstClear = new int[maxRuns + 1];
            long[] shardSumAtRun = new long[maxRuns + 1];
            List<Integer> runsToFirstClear = new ArrayList<>();

            for (int p = 0; p < playersPerClass; p++) {
                int totalShards = 0;
                boolean act4Cleared = false;
                boolean hasClearedOnce = false;

                for (int run = 1; run <= maxRuns; run++) {
                    shardSumAtRun[run] += totalShards;

                    // Bygg exakt Meta-loadout utifrån faktiska Shards enligt din Respec-prioritet
                    int[] ranks = allocateShardsByPriority(totalShards, act4Cleared);
                    // ranks: [0]=gold, [1]=thorns, [2]=blk, [3]=critC, [4]=critD, [5]=arm, [6]=pen, [7]=dmg
                    int reached = simulateSingleRun(
                            pClass,
                            ranks[0], ranks[1], ranks[2], ranks[3],
                            ranks[4], ranks[5], ranks[6], ranks[7],
                            true, totalShards >= 100
                    );

                    boolean victory = (reached >= 17);
                    int clearedLevels = Math.min(16, reached - 1);
                    int elitesDefeated = (clearedLevels + 2) / 4; // level 2, 6, 10, 14
                    int bossesDefeated = clearedLevels / 4;       // level 4, 8, 12, 16

                    totalShards += calculateExactRunShards(clearedLevels, elitesDefeated, bossesDefeated, victory);

                    if (victory) {
                        act4Cleared = true;
                        runClearCount[run]++;
                        if (!hasClearedOnce) {
                            hasClearedOnce = true;
                            runsToFirstClear.add(run);
                        }
                    }
                    if (hasClearedOnce) {
                        cumulativeFirstClear[run]++;
                    }
                }
            }

            double avgRuns = runsToFirstClear.stream().mapToInt(Integer::intValue).average().orElse(-1);
            int medianRuns = runsToFirstClear.isEmpty() ? -1
                    : runsToFirstClear.stream().sorted().toList().get(runsToFirstClear.size() / 2);

            System.out.printf("KLASS: %-16s | Snitt till 1:a Akt 4 Clear: %s | Median: %s | Klarade inom 15 runs: %.0f%%%n",
                    pClass.getClassName(),
                    avgRuns > 0 ? String.format("%.1f runs", avgRuns) : "Ej klarad",
                    medianRuns > 0 ? (medianRuns + " runs") : "-",
                    (cumulativeFirstClear[maxRuns] * 100.0) / playersPerClass);

            for (int r : new int[]{1, 2, 3, 4, 5, 6, 7, 8, 10, 12, 15}) {
                System.out.printf("   Run %2d (Snitt %3d Shards inför run): Akt 4 Clear denna run: %3.0f%% | Minst 1 clear totalt: %3.0f%%%n",
                        r,
                        shardSumAtRun[r] / playersPerClass,
                        (runClearCount[r] * 100.0) / playersPerClass,
                        (cumulativeFirstClear[r] * 100.0) / playersPerClass);
            }
            System.out.println("-------------------------------------------------------------------------------------------------------------------------");
        }
        System.out.println();
    }

    // Exakt kopia av MetaProgression.awardRunShards
    private static int calculateExactRunShards(int levelReached, int elitesDefeated, int bossesDefeated, boolean victory) {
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
        if (victory) earned += 25;
        return earned;
    }

    // Simulerar smart Respec: Armor -> Start Block -> Damage -> Pen -> Crit -> fyll ut med +5g Starting Gold
    private static int[] allocateShardsByPriority(int shards, boolean act4Cleared) {
        int[] ranks = new int[8]; // [0]=gold, [1]=thorns, [2]=blk, [3]=critC, [4]=critD, [5]=arm, [6]=pen, [7]=dmg
        boolean r2Unlocked = act4Cleared || shards >= MetaProgression.RANK_2_SHARD_THRESHOLD;
        int rem = shards;

        // 1. Armor (R1=50, R2=120 om upplåst)
        if (rem >= 50) { ranks[5]++; rem -= 50; }
        if (r2Unlocked && rem >= 120) { ranks[5]++; rem -= 120; }

        // 2. Start Block (R1=25, R2=65)
        if (rem >= 25) { ranks[2]++; rem -= 25; }
        if (rem >= 65) { ranks[2]++; rem -= 65; }

        // 3. Primal Might (+1 Dmg: R1=65, R2=140)
        if (rem >= 65) { ranks[7]++; rem -= 65; }
        if (r2Unlocked && rem >= 140) { ranks[7]++; rem -= 140; }

        // 4. Armor Pen (R1=45, R2=115) & Crit Chance (R1=30, R2=85) & Crit Dmg (R1=40)
        if (rem >= 45) { ranks[6]++; rem -= 45; }
        if (rem >= 30) { ranks[3]++; rem -= 30; }
        if (rem >= 40) { ranks[4]++; rem -= 40; }
        if (r2Unlocked && rem >= 115) { ranks[6]++; rem -= 115; }
        if (r2Unlocked && rem >= 85) { ranks[3]++; rem -= 85; }

        // 5. Thorns (R1=20)
        if (rem >= 20) { ranks[1]++; rem -= 20; }

        // 6. Lägg alla överblivna Shards i +5g Starting Gold (8, 16, 24, 32, 40, 48)
        for (int r = 0; r < 6; r++) {
            int cost = 8 + (r * 8);
            if (rem >= cost) {
                ranks[0]++;
                rem -= cost;
            } else {
                break;
            }
        }
        return ranks;
    }

    private static void runCampaignDashboard(boolean takeElites) {
        int campaignsPerClass = 250;
        int maxRunsCap = 25;
        List<PlayerClass> classes = List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER);

        System.out.println("==================================================================================================================================");
        System.out.println("=== 1. KLASSBALANS & TID TILL GENOMBROTT (" + campaignsPerClass + " kampanjer/klass från 0 Shards) ===");
        System.out.println("==================================================================================================================================");
        System.out.printf("%-16s | %-15s | %-15s | %-15s | %-16s | %-9s | %-20s%n",
                "Klass", "1:a Akt 1 Clear", "1:a Akt 2 Clear", "1:a Akt 3 Clear", "1:a Akt 4 Clear", "Snitt Lvl", "Tot Clear A1/2/3/4%");
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");

        java.util.Map<PlayerClass, int[]> deathLevelsPerClass = new java.util.EnumMap<>(PlayerClass.class);
        java.util.Map<PlayerClass, Integer> totalRunsPerClass = new java.util.EnumMap<>(PlayerClass.class);
        int[][][] bracketStats = new int[classes.size()][6][5]; // [class][bucket][0=runs, 1=A1, 2=A2, 3=A3, 4=A4]

        for (int cIdx = 0; cIdx < classes.size(); cIdx++) {
            PlayerClass pClass = classes.get(cIdx);
            List<Integer> firstA1 = new ArrayList<>(), firstA2 = new ArrayList<>(),
                    firstA3 = new ArrayList<>(), firstA4 = new ArrayList<>();
            int[] deathsAtLevel = new int[17];
            int totalRunsPlayed = 0;
            long levelSum = 0;
            int totA1 = 0, totA2 = 0, totA3 = 0, totA4 = 0;

            for (int c = 0; c < campaignsPerClass; c++) {
                int shards = 0;
                boolean a1 = false, a2 = false, a3 = false, a4 = false;

                for (int run = 1; run <= maxRunsCap; run++) {
                    totalRunsPlayed++;
                    int[] ranks = allocateShardsByPriority(shards, a4);
                    int reached = simulateSingleRunWithRelicOrder(
                            pClass, ranks[0], ranks[1], ranks[2], ranks[3],
                            ranks[4], ranks[5], ranks[6], ranks[7],
                            takeElites, shards >= 100, RelicOrder.ARMOR_FIRST
                    );

                    int bIdx = (shards == 0) ? 0
                            : (shards < 75) ? 1
                            : (shards < 150) ? 2
                            : (shards < 300) ? 3
                            : (shards < MetaProgression.RANK_2_SHARD_THRESHOLD) ? 4 : 5;
                    bracketStats[cIdx][bIdx][0]++;
                    if (reached >= 5) bracketStats[cIdx][bIdx][1]++;
                    if (reached >= 9) bracketStats[cIdx][bIdx][2]++;
                    if (reached >= 13) bracketStats[cIdx][bIdx][3]++;
                    if (reached >= 17) bracketStats[cIdx][bIdx][4]++;

                    levelSum += Math.min(16, reached);
                    if (reached >= 5) totA1++;
                    if (reached >= 9) totA2++;
                    if (reached >= 13) totA3++;
                    if (reached >= 17) totA4++;

                    if (reached <= 16) {
                        deathsAtLevel[reached]++;
                    }
                    if (reached >= 5 && !a1) { a1 = true; firstA1.add(run); }
                    if (reached >= 9 && !a2) { a2 = true; firstA2.add(run); }
                    if (reached >= 13 && !a3) { a3 = true; firstA3.add(run); }
                    if (reached >= 17 && !a4) {
                        a4 = true;
                        firstA4.add(run);
                        break;
                    }

                    int clearedLevels = Math.min(16, reached - 1);
                    int elites = takeElites ? ((clearedLevels + 2) / 4) : 0;
                    int bosses = clearedLevels / 4;
                    shards += calculateExactRunShards(clearedLevels, elites, bosses, reached >= 17);
                }
            }

            deathLevelsPerClass.put(pClass, deathsAtLevel);
            totalRunsPerClass.put(pClass, totalRunsPlayed);

            double avgLvl = (double) levelSum / Math.max(1, totalRunsPlayed);
            String totPct = String.format("%2.0f/%2.0f/%2.0f/%2.0f%%",
                    (totA1 * 100.0) / totalRunsPlayed,
                    (totA2 * 100.0) / totalRunsPlayed,
                    (totA3 * 100.0) / totalRunsPlayed,
                    (totA4 * 100.0) / totalRunsPlayed);

            System.out.printf("%-16s | %-15s | %-15s | %-15s | %-16s | %9.1f | %-20s%n",
                    pClass.getClassName(),
                    formatRunStat(firstA1),
                    formatRunStat(firstA2),
                    formatRunStat(firstA3),
                    formatRunStat(firstA4),
                    avgLvl,
                    totPct);
        }

        // 2. FLASKHALSAR: Var dör spelarna i procent av alla runs?
        System.out.println("\n==================================================================================================================================");
        System.out.println("=== 2. FLASKHALSAR — VAR FASTNAR BOTEN? (% av alla spelade runs som slutar på respektive nod) ===");
        System.out.println("==================================================================================================================================");
        System.out.printf("%-26s | %-22s | %-22s | %-22s%n",
                "Akt & Nod", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");

        String[] nodeLabels = {
                "",
                "Akt 1 - Lvl 1 (Vanlig)", "Akt 1 - Lvl 2 (ELITE)", "Akt 1 - Lvl 3 (Vanlig)", "Akt 1 - Lvl 4 (BOSS)",
                "Akt 2 - Lvl 5 (Vanlig)", "Akt 2 - Lvl 6 (ELITE)", "Akt 2 - Lvl 7 (Vanlig)", "Akt 2 - Lvl 8 (BOSS)",
                "Akt 3 - Lvl 9 (Vanlig)", "Akt 3 - Lvl 10 (ELITE)", "Akt 3 - Lvl 11 (Vanlig)", "Akt 3 - Lvl 12 (BOSS)",
                "Akt 4 - Lvl 13 (Vanlig)", "Akt 4 - Lvl 14 (ELITE)", "Akt 4 - Lvl 15 (Vanlig)", "Akt 4 - Lvl 16 (BOSS)"
        };

        for (int lvl = 1; lvl <= 16; lvl++) {
            String[] cols = new String[classes.size()];
            for (int i = 0; i < classes.size(); i++) {
                PlayerClass pc = classes.get(i);
                int deaths = deathLevelsPerClass.get(pc)[lvl];
                int total = Math.max(1, totalRunsPerClass.get(pc));
                cols[i] = String.format("%5.1f%% (%d st)", (deaths * 100.0) / total, deaths);
            }
            System.out.printf("%-26s | %-22s | %-22s | %-22s%n", nodeLabels[lvl], cols[0], cols[1], cols[2]);
            if (lvl % 4 == 0 && lvl < 16) {
                System.out.println("----------------------------------------------------------------------------------------------------------------------------------");
            }
        }
        System.out.println();

        // 4. META-PROGRESSION EFFEKT
        System.out.println("==================================================================================================================================");
        System.out.println("=== 4. META-PROGRESSION EFFEKT — VINST % PER AKT VID OLIKA SHARD-NIVÅER (Akt 1 / Akt 2 / Akt 3 / Akt 4 Clear %) ===");
        System.out.println("==================================================================================================================================");
        System.out.printf("%-34s | %-22s | %-22s | %-22s%n",
                "Shard-intervall (Verklig Meta)", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("----------------------------------------------------------------------------------------------------------------------------------");

        String[] bucketLabels = {
                "0 Shards (Fresh Save)",
                "1–74 Shards (Tidig Blk/Gold)",
                "75–149 Shards (+1 Arm +10-15g)",
                "150–299 Shards (+1 Arm +4 Blk)",
                "300–419 Shards (Max R1 Stats)",
                "420+ Shards (Handikapp R2 upplåst)"
        };

        for (int b = 0; b < bucketLabels.length; b++) {
            String[] cols = new String[classes.size()];
            for (int c = 0; c < classes.size(); c++) {
                int runs = bracketStats[c][b][0];
                if (runs == 0) {
                    cols[c] = "       - (0 runs)     ";
                } else {
                    cols[c] = String.format("%3.0f/%3.0f/%3.0f/%3.0f%% (%d)",
                            (bracketStats[c][b][1] * 100.0) / runs,
                            (bracketStats[c][b][2] * 100.0) / runs,
                            (bracketStats[c][b][3] * 100.0) / runs,
                            (bracketStats[c][b][4] * 100.0) / runs,
                            runs);
                }
            }
            System.out.printf("%-34s | %-22s | %-22s | %-22s%n", bucketLabels[b], cols[0], cols[1], cols[2]);
        }
        System.out.println();
    }

    private static void runBossRelicImpactSummary() {
        int campaigns = 200;
        int maxRunsCap = 25;
        List<PlayerClass> classes = List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER);

        System.out.println("==================================================================================================================");
        System.out.println("=== 3. BOSS-RELIK PÅVERKAN — SNITT ANTAL RUNS TILL 1:A AKT 4 CLEAR (Lägre = Starkare relikval) ===");
        System.out.println("==================================================================================================================");
        System.out.printf("%-42s | %-20s | %-20s | %-20s%n",
                "Boss-relik prioritering", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("------------------------------------------------------------------------------------------------------------------");
        for (RelicOrder order : RelicOrder.values()) {
            String label = switch (order) {
                case ARMOR_FIRST -> "1. +1 Base Armor först";
                case PEN_FIRST -> "2. +1 Armor Pen först";
                case ZEPHYR_FIRST -> "3. Zephyr (+6% Dodge / +4% Crit) först";
            };
            String[] cols = new String[classes.size()];
            for (int i = 0; i < classes.size(); i++) {
                PlayerClass pc = classes.get(i);
                List clearRuns = new ArrayList<>();
                for (int c = 0; c < campaigns; c++) {
                    int shards = 0;
                    for (int run = 1; run <= maxRunsCap; run++) {
                        int[] ranks = allocateShardsByPriority(shards, false);
                        int reached = simulateSingleRunWithRelicOrder(
                                pc, ranks[0], ranks[1], ranks[2], ranks[3],
                                ranks[4], ranks[5], ranks[6], ranks[7],
                                true, shards >= 100, order
                        );
                        if (reached >= 17) {
                            clearRuns.add(run);
                            break;
                        }
                        int cleared = Math.min(16, reached - 1);
                        shards += calculateExactRunShards(cleared, (cleared + 2) / 4, cleared / 4, false);
                    }
                }
                cols[i] = formatRunStat(clearRuns);
            }
            System.out.printf("%-42s | %-20s | %-20s | %-20s%n", label, cols[0], cols[1], cols[2]);
        }
        System.out.println();
    }

        private static String formatRunStat(List<Integer> runNumbers) {
        if (runNumbers.isEmpty()) return "Ej klarad";
        double avg = runNumbers.stream().mapToInt(Integer::intValue).average().orElse(0);
        int med = runNumbers.stream().sorted().toList().get(runNumbers.size() / 2);
        return String.format("%.1f r (med %d)", avg, med);
    }

    private static void runProgressionLadderSuite(boolean takeElites) {
        String pathLabel = takeElites ? "GREEDY PATH (All Elites)" : "SAFE PATH (Skip Elites)";
        System.out.println("=========================================================================================================================");
        System.out.println("=== META-STEGEN (" + pathLabel + ") — Akt 1 / Akt 2 / Akt 3 / Akt 4 Clear % ===");
        System.out.println("=========================================================================================================================");
        System.out.printf("%68s | %-22s | %-22s | %-22s%n",
                "Milstolpe (Meta-nivå)", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("-------------------------------------------------------------------------------------------------------------------------");
        record Milestone(String name, int gold, int thorns, int blk, int critC, int critD, int arm, int pen, int dmg,
                         boolean cashIn) {
        }
        List<Milestone> milestones = List.of(
                new Milestone("0. Run 1: Fresh Save (0 Shards)", 0, 0, 0, 0, 0, 0, 0, 0, false),
                new Milestone("1. Run 2 (~35 Shards): +2Blk +5g", 1, 0, 1, 0, 0, 0, 0, 0, false),
                new Milestone("2. Run 3 (~75 Shards): Respec -> +1Arm +10g", 2, 0, 0, 0, 0, 1, 0, 0, false),
                new Milestone("3. Run 4-5 (~125 Shards): +1Arm +2Blk +15g", 3, 0, 1, 0, 0, 1, 0, 0, true),
                new Milestone("4. Run 6-7 (~210 Shards): +1Arm +4Blk +15g +1Thrn", 3, 1, 2, 0, 0, 1, 0, 0, true),
                new Milestone("5. Run 8 (~280 Shards): +1Arm +4Blk +1Dmg +15g", 3, 0, 2, 0, 0, 1, 0, 1, true),
                new Milestone("6. Akt 4-mål (~330 Shards): +1Arm +4Blk +1Dmg/Pen/Crit +15g", 3, 0, 2, 1, 0, 1, 1, 1, true),
                new Milestone("7. Handikapp 420+ (~450 Shards): +2Arm(R2) +4Blk +1Dmg/Pen/Crit +15g", 3, 0, 2, 1, 0, 2, 1, 1, true),
                new Milestone("8. Endgame Akt 5+ (R3 upplåst)", 4, 2, 3, 2, 2, 3, 3, 2, true)
        );

        List<PlayerClass> classes = List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER);

        for (Milestone m : milestones) {
            String[] cells = new String[classes.size()];
            for (int c = 0; c < classes.size(); c++) {
                PlayerClass pClass = classes.get(c);
                int a1 = 0, a2 = 0, a3 = 0, a4 = 0;
                for (int sim = 0; sim < SIMULATIONS_PER_CLASS; sim++) {
                    int reached = simulateSingleRun(pClass, m.gold, m.thorns, m.blk, m.critC, m.critD, m.arm, m.pen, m.dmg, takeElites, m.cashIn);
                    if (reached >= 5) a1++;
                    if (reached >= 9) a2++;
                    if (reached >= 13) a3++;
                    if (reached >= 17) a4++;
                }
                cells[c] = String.format("%3.0f /%3.0f /%3.0f /%3.0f%%",
                        (a1 * 100.0) / SIMULATIONS_PER_CLASS,
                        (a2 * 100.0) / SIMULATIONS_PER_CLASS,
                        (a3 * 100.0) / SIMULATIONS_PER_CLASS,
                        (a4 * 100.0) / SIMULATIONS_PER_CLASS);
            }
            System.out.printf("%68s | %-22s | %-22s | %-22s%n", m.name, cells[0], cells[1], cells[2]);
        }
        System.out.println();
    }

    private static int simulateSingleRun(PlayerClass pClass, int goldRank, int thornsRank, int blockRank,
                                         int critChanceRank, int critDamageRank, int armorRank, int penRank,
                                         int damageRank, boolean takeElites, boolean useDodgeCashIn) {
        return simulateSingleRunWithRelicOrder(pClass, goldRank, thornsRank, blockRank, critChanceRank, critDamageRank,
                armorRank, penRank, damageRank, takeElites, useDodgeCashIn, null);
    }

    private static int simulateSingleRunWithRelicOrder(PlayerClass pClass, int goldRank, int thornsRank, int blockRank,
                                                       int critChanceRank, int critDamageRank, int armorRank, int penRank,
                                                       int damageRank, boolean takeElites, boolean useDodgeCashIn, RelicOrder order) {

        Player player = new Player("SimHero");
        player.setPlayerClass(pClass);

        // Applicera Meta-bonusar (synkad med MetaProgression)
        player.gainGold(goldRank * 5);
        player.increaseBaseThorns(thornsRank);
        player.increaseTurnStartBlock(blockRank * 2);
        player.increasePermanentCritChance(critChanceRank * 3);
        player.increaseCritDamageMultiplier(critDamageRank * GameBalance.META_CRIT_DMG_STEP);
        player.increaseBaseArmor(armorRank);
        player.increaseArmorPenetration(penRank);
        player.increasePermanentDamage(damageRank);

        // Startdraft (1 kort)
        List<CardType> startDraft = player.getDeck().offerStartingDraft(3, pClass);
        if (!startDraft.isEmpty()) {
            player.getDeck().addCard(pickBestDraftCard(startDraft, pClass));
        }

        EncounterLogic encounter = new EncounterLogic();

        for (int level = 1; level <= 16; level++) {
            boolean isEliteNode = (level % 4 == 2);
            boolean isBoss = (level % 4 == 0);
            int act = ((level - 1) / 4) + 1;

            boolean fightEliteNow = isEliteNode && takeElites;
            encounter.setEliteBattle(fightEliteNow);

            // Simulera Pre-Elite Prep (Akt 2-4, level 6, 10, 14) samt Rest/Shop före Boss (level 3, 7, 11, 15)
            if ((level % 4 == 2 && act >= 2) || level % 4 == 3) {
                if (player.getHp() < player.getMaxHealth() * 0.45) {
                    int restHeal = Math.max(1, (int) Math.round(player.getMaxHealth() * GameBalance.REST_HEAL_PERCENT));
                    player.restoreHealth(restHeal);
                    // Gratis Burn av svagaste startkort vid Campfire
                    List<CardType> d = player.getDeck().getPlayerDeck();
                    if (d.size() > 10) {
                        if (!d.remove(CardType.ATTACK_1)) {
                            d.remove(CardType.BLOCK_1);
                        }
                    }
                } else {
                    visitShop(player, act);
                }
            }

            List<Enemy> enemies = encounter.prepareNextBattle(player);
            boolean won = simulateBattle(player, encounter, enemies);

            if (!won || !player.isAlive()) {
                return level;
            }

            // Vinstbelöningar
            int gold = encounter.getBattleGoldReward();
            player.gainGold(gold);
            player.gainDodge(5);

            // Dodge Cash-In: växla in sparad Dodge mot högre Max/Base Dodge eller 5:e Base Energy
            if (useDodgeCashIn) {
                if (player.getCurrentDodge() >= 35 && player.canUpgradeEnergyWithDodge()) {
                    player.sacrificeDodgeForEnergy(35, 10);
                    player.increaseBaseEnergy(1);
                    player.incrementDodgeEnergyUpgrades();
                } else if (player.getCurrentDodge() >= 15 && player.getMaxDodge() < GameBalance.PLAYER_ABSOLUTE_MAX_DODGE) {
                    player.cashInDodge(15);
                    player.increaseBaseDodge(3);
                    player.increaseMaxDodge(4);
                }
            }

            if (fightEliteNow) {
                player.increaseMaxHealth(GameBalance.ELITE_VICTORY_HP_BONUS);
                List<CardType> eliteSpoils = new ArrayList<>();
                List<CardType> actElites = encounter.getActEliteCards();
                if (!actElites.isEmpty()) {
                    eliteSpoils.add(actElites.get((int) (Math.random() * actElites.size())));
                }
                eliteSpoils.addAll(player.getDeck().offerWeightedCardReward(1, act, true, pClass));
                if (!eliteSpoils.isEmpty()) {
                    player.getDeck().addCard(pickBestDraftCard(eliteSpoils, pClass));
                }
            } else if (isBoss) {
                player.increaseMaxHealth(GameBalance.BOSS_EVO_HP_BONUS);
                if (act == 1 && player.getBaseEnergy() < player.getMaxEnergy()) {
                    player.increaseBaseEnergy(1);
                }
                RelicOrder effectiveOrder = (order != null) ? order : RelicOrder.ARMOR_FIRST;
                applyBossRelicByOrder(player, effectiveOrder);

                List<CardType> bossCards = player.getDeck().offerWeightedCardReward(3, act, true, pClass);
                if (!bossCards.isEmpty()) {
                    player.getDeck().addCard(pickBestDraftCard(bossCards, pClass));
                }
            } else if (level > 1) {
                List<CardType> reward = player.getDeck().offerWeightedCardReward(3, act, false, pClass);
                if (!reward.isEmpty() && player.getDeck().size() < 20) {
                    player.getDeck().addCard(pickBestDraftCard(reward, pClass));
                }
            }
            encounter.lvlIncrease();
        }
        return 17;
    }

    private static void visitShop(Player player, int act) {
        if (!player.getDeck().isCappedInDeck(CardType.UTILITY_ENERGY_1) && player.getGold() >= GameBalance.SHOP_ENERGY_CARD_COST) {
            player.spendGold(GameBalance.SHOP_ENERGY_CARD_COST);
            player.getDeck().addCard(CardType.UTILITY_ENERGY_1);
        }
        if (!player.hasUniqueItem(ItemType.CHAINMAIL) && player.getGold() >= ItemType.CHAINMAIL.getItemCost()) {
            player.spendGold(ItemType.CHAINMAIL.getItemCost());
            player.addUniqueItem(ItemType.CHAINMAIL);
        }
        if (!player.hasUniqueItem(ItemType.PIERCING_FANG) && player.getGold() >= ItemType.PIERCING_FANG.getItemCost()) {
            player.spendGold(ItemType.PIERCING_FANG.getItemCost());
            player.addItem(ItemType.PIERCING_FANG);
        }
        if (!player.hasUniqueItem(ItemType.RING_OF_REGEN) && player.getGold() >= ItemType.RING_OF_REGEN.getItemCost()) {
            player.spendGold(ItemType.RING_OF_REGEN.getItemCost());
            player.addItem(ItemType.RING_OF_REGEN);
        }
        int upgradeCost = GameBalance.getShopUpgradeCost(act);
        if (player.getGold() >= upgradeCost) {
            player.spendGold(upgradeCost);
            upgradeBestCardInDeck(player.getDeck());
        }
        if (!player.hasItems() && player.getGold() >= ItemType.SMALL_HEALINGPOTION.getItemCost()) {
            player.spendGold(ItemType.SMALL_HEALINGPOTION.getItemCost());
            player.addItem(ItemType.SMALL_HEALINGPOTION);
        }
    }
    private static boolean simulateBattle(Player player, EncounterLogic encounter, List<Enemy> enemies) {
        int turnGuard = 0;
        while (player.isAlive() && encounter.hasAliveEnemies() && turnGuard < 40) {
            turnGuard++;
            player.startNewTurn();

            if (player.getHp() < player.getMaxHealth() * 0.45 && player.hasItems() && !player.hasUsedItemThisBattle()) {
                ItemType potion = player.getInventory().get(0);
                player.useItem(potion);
            }

            Enemy primary = pickBestTarget(enemies);
            if (player.getPlayerClass() == PlayerClass.VENOMANCER
                    && !player.hasUsedClassAbilityThisBattle()
                    && enemies.stream().filter(Enemy::isAlive).count() >= 2
                    && hasGoodVenomSplashTurn(player)) {
                ClassAbilityResolver.useVenomancerAbility(player, primary, enemies);
            } else if (player.getPlayerClass() == PlayerClass.PHANTOM_DANCER
                    && !player.hasUsedClassAbilityThisBattle()
                    && primary != null && primary.getIntentValue() >= 10) {
                ClassAbilityResolver.usePhantomDancerAbility(player, primary);
            }

            boolean playedSomething = true;
            while (playedSomething && player.isAlive() && encounter.hasAliveEnemies()) {
                playedSomething = false;
                int incomingDmg = estimateIncomingDamage(enemies, player);

                // Iron Vanguard: Aktivera Shield Charge när vi har stark attack redo OCH inte tappar försvar (max 1 skada igenom)
                if (player.getPlayerClass() == PlayerClass.IRON_VANGUARD
                        && !player.hasUsedClassAbilityThisTurn()
                        && canSafelyUseShieldCharge(player, incomingDmg)) {
                    ClassAbilityResolver.useIronVanguardAbility(player);
                }

                int bestIndex = pickBestCardIndex(player, enemies, incomingDmg);
                if (bestIndex != -1) {
                    CardType card = player.getHand().get(bestIndex);
                    Enemy target = card.requiresTarget() ? pickBestTarget(enemies) : null;
                    if (player.playCard(bestIndex, target, enemies)) {
                        playedSomething = true;
                        if (target != null && (target.getType() == EnemyType.FORGE_COLOSSUS || target.getType() == EnemyType.TIDE_COLOSSUS)
                                && target.consumeSteamVentPendingFlag()) {
                            encounter.spawnForgeColossusVentAdd();
                        }
                        encounter.checkAndReturnStarfireDragon();
                    }
                }
            }

            if (!encounter.hasAliveEnemies()) return true;
            player.endTurn();
            if (player.getPlayerClass() == PlayerClass.VENOMANCER) {
                int totalBoardPoison = enemies.stream()
                        .filter(Enemy::isAlive)
                        .mapToInt(Enemy::getPoison)
                        .sum();
                int siphonBlock = Math.min(GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK, totalBoardPoison / 2);
                if (siphonBlock > 0) {
                    player.addBlock(siphonBlock);
                }
            }
            if (!player.isAlive()) return false;
            List<Enemy> snapshot = new ArrayList<>(enemies);
            for (Enemy enemy : snapshot) {
                if (!enemy.isAlive() || !player.isAlive()) continue;
                if (enemy.getType() == EnemyType.ASTRAL_PORTAL) {
                    long aliveAdds = enemies.stream().filter(e -> e.isAlive() && e.getType() != EnemyType.ASTRAL_PORTAL).count();
                    if (aliveAdds < 4) {
                        enemies.add(new Enemy(EnemyType.STAR_WISP));
                    } else {
                        enemies.stream().filter(e -> e.isAlive() && e.getType() != EnemyType.ASTRAL_PORTAL)
                                .forEach(a -> a.addPermanentDamageBonus(GameBalance.ASTRAL_PORTAL_OVERCHARGE_DMG));
                    }
                    continue;
                }
                if (enemy.getPoison() > 0) {
                    boolean wasSubmerged = enemy.isSubmerged();
                    enemy.triggerPoison();
                    if (!enemy.isAlive() || (wasSubmerged && !enemy.isSubmerged())) continue;
                }
                Enemy.IntentType intent = enemy.getNextIntent();
                int aura = encounter.getAllyDamageAuraBonus(enemy);
                int poisonAura = encounter.getAllyPoisonAuraBonus(enemy);
                enemy.performTurn(player, aura, poisonAura);
                if (intent == Enemy.IntentType.BUFF_ALLIES) {
                    encounter.applyAllyBuff(enemy, Math.max(1, enemy.getIntentValue()), 0, false);
                }
                if ((enemy.getType() == EnemyType.FORGE_COLOSSUS || enemy.getType() == EnemyType.TIDE_COLOSSUS)
                        && enemy.consumeSteamVentPendingFlag()) {
                    encounter.spawnForgeColossusVentAdd();
                }
                if ((enemy.getType() == EnemyType.ARCH_MECHANIC || enemy.getType() == EnemyType.SOLAR_ARCHON)
                        && enemy.consumeOverclockAllyFlag()) {
                    for (Enemy ally : enemies) {
                        if (ally != enemy && ally.isAlive() && ally.getType() != EnemyType.ASTRAL_PORTAL) {
                            ally.gainBlock(GameBalance.ARCH_MECHANIC_OVERCLOCK_BLOCK);
                            ally.addPermanentDamageBonus(GameBalance.ARCH_MECHANIC_OVERCLOCK_DMG);
                            break;
                        }
                    }
                }
                if (enemy.getType() == EnemyType.THORNBACK_BEETLE) {
                    for (Enemy ally : enemies) {
                        if (ally.isAlive() && (ally.getType() == EnemyType.ANKYLOSAURUS || ally.getType() == EnemyType.SABRE_TOOTH)) {
                            ally.addPermanentDamageBonus(GameBalance.THORNBACK_ENRAGE_DMG_PER_TURN);
                            break;
                        }
                    }
                }
                if (player.getThorns() > 0 && enemy.isAlive() && isAttackIntent(intent)) {
                    int hits = (intent == Enemy.IntentType.MULTI_STRIKE) ? Math.max(1, enemy.getIntentSecondary()) : 1;
                    enemy.takeDamage(player.getThorns() * hits);
                }
            }
            if (!player.isAlive()) return false;
            if (encounter.isInAstralRift()) {
                encounter.incrementAstralRiftTurn();
                if (encounter.getAstralRiftTurns() % GameBalance.ASTRAL_RIFT_MELT_INTERVAL == 0) {
                    player.applyArmorShred(GameBalance.ASTRAL_RIFT_MELT_SHRED, GameBalance.ASTRAL_RIFT_MELT_TURNS);
                }
            }
            for (Enemy enemy : new ArrayList<>(enemies)) {
                if (enemy.shouldTriggerSubmergePhase()) {
                    enemy.enterSubmergePhase();
                    encounter.spawnBossPhase2Adds(enemy);
                    break;
                }
                if (enemy.getType() == EnemyType.STARFIRE_DRAGON
                        && !encounter.hasTriggeredAstralRift()
                        && !encounter.isInAstralRift()
                        && enemy.isAlive()
                        && enemy.getHp() <= (enemy.getType().getMaxHp() / 2)) {
                    encounter.enterAstralRift(enemy);
                    break;
                }
            }
            encounter.preventSimultaneousGroupBuffs();
        }
        return !encounter.hasAliveEnemies() && player.isAlive();
    }

    private static int pickBestCardIndex(Player player, List<Enemy> enemies, int incomingDmg) {
        List<CardType> hand = player.getHand();
        int bestIdx = -1;
        int bestScore = -1;
        boolean needDefense = player.getBlock() < incomingDmg;
        boolean highCritReady = player.getEffectiveCritChance() >= 30;
        boolean hasAffordableShieldBash = hand.stream().anyMatch(c -> c.isShieldBashChainCard() && player.canAfford(c));

        for (int i = 0; i < hand.size(); i++) {
            CardType c = hand.get(i);
            if (!player.canAfford(c)) continue;
            int score = 10;

            if (c.getEnergyCost() == 0 || c.isEnergyChainCard()) score += 95;

            if (!highCritReady && (c == CardType.DODGE_STEP_1 || c == CardType.DODGE_STEP_2)) {
                score += 85;
            }

            if (c.isArmorChainCard()) {
                score += !player.hasUsedArmorCardThisBattle() ? 92 : 85;
            } else if (c == CardType.UTILITY_FORTIFY_1 || c == CardType.UTILITY_FORTIFY_2 || c == CardType.UTILITY_FORTIFY_3
                    || c == CardType.UTILITY_UPWIND_1 || c == CardType.UTILITY_UPWIND_2
                    || c == CardType.UTILITY_ZEPHYR_DANCE
                    || c == CardType.UTILITY_VENOMVEINS_1 || c == CardType.UTILITY_VENOMVEINS_2 || c == CardType.UTILITY_VENOMVEINS_3) {
                score += 80;
            }

            // Bygg Block först när vi behöver försvar ELLER när vi har Shield Bash redo på hand
            if (c.getMaxBlock() > 0 && (needDefense || hasAffordableShieldBash)) {
                score += needDefense ? 90 : 75;
            } else if (needDefense && (c == CardType.DODGE_STEP_1 || c == CardType.DODGE_STEP_2)) {
                score += 75;
            }

            if (c.isWindStrikeChainCard()) {
                score += (player.getWindCharges() >= 2) ? (highCritReady ? 120 : 88) : 25;
            } else if (c.isShieldBashChainCard()) {
                Enemy t = pickBestTarget(enemies);
                boolean isLethal = t != null && estimateShieldBashDamage(player) >= (t.getHp() + t.getBlock() + Math.max(0, t.getArmor() - 1));
                int blockAfterBash = player.getBlock() - (int) Math.ceil(player.getBlock() * GameBalance.SHIELD_BASH_BLOCK_CONSUME_RATIO);
                boolean safeToBash = isLethal || blockAfterBash >= Math.max(0, incomingDmg - 1) || player.getBlock() >= 10;

                if (isLethal) {
                    score += 130;
                } else if (safeToBash && player.getBlock() >= 6) {
                    score += highCritReady ? 115 : 80;
                } else {
                    score += 15;
                }
            } else if (c == CardType.POISON_CATALYST) {
                Enemy t = pickBestTarget(enemies);
                int burstDmg = (t != null) ? (int) Math.ceil(t.getPoison() * GameBalance.POISON_CATALYST_CONSUME_RATIO) * GameBalance.POISON_CATALYST_DMG_MULT : 0;
                boolean isLethal = t != null && burstDmg >= t.getHp();
                score += (isLethal || (t != null && t.getPoison() >= 10)) ? 105 : 10;
            } else if (c == CardType.POISON_JAB_1 || c == CardType.POISON_JAB_2 || c == CardType.POISON_JAB_3) {
                score += 84;
            } else if (c == CardType.POISON_DARTS_1 || c == CardType.POISON_DARTS_2) {
                score += 78;
            } else if (c.getCategory() == CardType.CardCategory.ATTACK
                    || c.getCategory() == CardType.CardCategory.COMBO
                    || c.getCategory() == CardType.CardCategory.POISON) {
                Enemy t = pickBestTarget(enemies);
                int rawDmg = c.getMaxDamage() + player.getPermanentBonusDamage();
                boolean isLethal = t != null && c.getCategory() != CardType.CardCategory.POISON
                        && rawDmg >= (t.getHp() + t.getBlock() + Math.max(0, t.getArmor() - player.getArmorPenetration()));
                score += 45 + (c.getEnergyCost() * 12) + (highCritReady ? c.getEnergyCost() * 15 : 0) + (isLethal ? 55 : 0);
            }

            if (score > bestScore) {
                bestScore = score;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    private static boolean canSafelyUseShieldCharge(Player player, int incomingDmg) {
        int threshold = player.getBaseEnergy() >= 5 ? GameBalance.IRON_FOCUS_T3_THRESHOLD
                : (player.getBaseEnergy() >= 4 ? GameBalance.IRON_FOCUS_T2_THRESHOLD : GameBalance.IRON_FOCUS_T1_THRESHOLD);
        int blockCost = player.getBaseEnergy() >= 5 ? GameBalance.IRON_FOCUS_T3_BLOCK_COST
                : (player.getBaseEnergy() >= 4 ? GameBalance.IRON_FOCUS_T2_BLOCK_COST : GameBalance.IRON_FOCUS_T1_BLOCK_COST);

        if (player.getBlock() < threshold) return false;
        // Se till att vi inte tappar så mycket Block att vi tar mer än 1 skada
        if ((player.getBlock() - blockCost) < Math.max(0, incomingDmg - 1)) return false;

        for (CardType c : player.getHand()) {
            if (!player.canAfford(c)) continue;
            if (c.isShieldBashChainCard() || (c.getMaxDamage() >= 6 && c.requiresTarget())) {
                return true;
            }
        }
        return false;
    }

    private static int estimateShieldBashDamage(Player player) {
        return (int) Math.round(player.getBlock() * GameBalance.SHIELD_BASH_T1_BLOCK_RATIO)
                + player.getEffectiveArmor()
                + player.getPermanentBonusDamage();
    }

    private static boolean hasGoodVenomSplashTurn(Player player) {
        int attackEnergyOnHand = 0;
        boolean hasTwoCostAttack = false;
        for (CardType c : player.getHand()) {
            boolean isOffensive = c.getCategory() == CardType.CardCategory.ATTACK
                    || c.getCategory() == CardType.CardCategory.COMBO
                    || c.getCategory() == CardType.CardCategory.POISON;
            if (isOffensive) {
                attackEnergyOnHand += c.getEnergyCost();
                if (c.getEnergyCost() >= 2) hasTwoCostAttack = true;
            }
        }
        // Använd Splash när vi har minst 2-3 Energy att lägga på offensiva kort, eller senast runda 3
        return (player.getEnergy() >= 2 && (hasTwoCostAttack || attackEnergyOnHand >= 3))
                || player.getCombatTurnCount() >= 3;
    }

    private static Enemy pickBestTarget(List<Enemy> enemies) {
        for (Enemy e : enemies) {
            if (e != null && e.isAlive() && e.hasActiveTaunt()) {
                return e;
            }
        }
        for (Enemy e : enemies) {
            if (e != null && e.isAlive() && e.getType() == EnemyType.ASTRAL_PORTAL) {
                return e;
            }
        }
        return enemies.stream()
                .filter(e -> e != null && e.isAlive())
                .min(Comparator.comparingInt((Enemy e) ->
                                (e.getType() == EnemyType.LUMINOUS_MINNOW || e.getType() == EnemyType.THORNBACK_BEETLE) ? 0 : 1)
                        .thenComparingInt(Enemy::getHp))
                .orElse(null);
    }

    private static CardType pickBestDraftCard(List<CardType> choices, PlayerClass pClass) {
        return choices.stream()
                .max(Comparator.comparingInt(c -> {
                    int val = c.getTier().ordinal() * 10;
                    if (c.isEnergyChainCard() || c.isWindStrikeChainCard() || c.isShieldBashChainCard() || c == CardType.POISON_CATALYST) {
                        val += 15;
                    }
                    if (pClass == PlayerClass.PHANTOM_DANCER && c.isDodgeStepChainCard()) {
                        val += 12;
                    }
                    if (pClass == PlayerClass.IRON_VANGUARD && (c.isArmorChainCard() || c == CardType.UTILITY_FORTIFY_1 || c == CardType.UTILITY_FORTIFY_2)) {
                        val += 12;
                    }
                    if (pClass == PlayerClass.VENOMANCER && (c.isPoisonJabChainCard() || c == CardType.UTILITY_VENOMVEINS_1 || c == CardType.UTILITY_VENOMVEINS_2)) {
                        val += 12;
                    }
                    return val;
                }))
                .orElse(choices.get(0));
    }

    private static int estimateIncomingDamage(List<Enemy> enemies, Player player) {
        int total = 0;
        for (Enemy e : enemies) {
            if (e != null && e.isAlive() && isAttackIntent(e.getNextIntent())) {
                int hits = (e.getNextIntent() == Enemy.IntentType.MULTI_STRIKE) ? Math.max(1, e.getIntentSecondary()) : 1;
                int raw = Math.max(0, e.getIntentValue() - player.getArmor());
                total += raw * hits;
            }
        }
        return total;
    }

    private static boolean isAttackIntent(Enemy.IntentType intent) {
        return intent == Enemy.IntentType.ATTACK || intent == Enemy.IntentType.HEAVY_STRIKE
                || intent == Enemy.IntentType.MULTI_STRIKE || intent == Enemy.IntentType.POISON_ATTACK
                || intent == Enemy.IntentType.STARFIRE_BLAST || intent == Enemy.IntentType.COMBO_STRIKE;
    }

    private static void upgradeBestCardInDeck(Deck deck) {
        List<CardType> list = deck.getPlayerDeck();
        int bestIdx = -1;
        int bestPriority = -1;

        for (int i = 0; i < list.size(); i++) {
            CardType current = list.get(i);
            CardType upgraded = current.getUpgradedCard();
            if (upgraded != null && upgraded != current) {
                int priority = current.getEnergyCost() * 10 + current.getTier().ordinal() * 5;
                if (current.isShieldBashChainCard() || current.isWindStrikeChainCard()
                        || current == CardType.DODGE_STEP_1 || current == CardType.POISON_CATALYST
                        || current == CardType.POISON_JAB_2 || current.isArmorChainCard()
                        | current == CardType.UTILITY_FORTIFY_2 || current == CardType.UTILITY_UPWIND_2 || current == CardType.UTILITY_VENOMVEINS_2) {
                    priority += 25;
                }
                if (priority > bestPriority) {
                    bestPriority = priority;
                    bestIdx = i;
                }
            }
        }
        if (bestIdx != -1) {
            list.set(bestIdx, list.get(bestIdx).getUpgradedCard());
        }
    }
    private enum RelicOrder { ARMOR_FIRST, PEN_FIRST, ZEPHYR_FIRST }
    private static void runRelicPriorityComparison() {
        System.out.println("=========================================================================================================================");
        System.out.println("=== BOSS-RELIK STRATEGI (Milstolpe 4: Akt 4-mål, Greedy Path) — Akt 3 Boss / Akt 4 Clear % ===");
        System.out.println("=========================================================================================================================");
        System.out.printf("%50s | %-22s | %-22s | %-22s%n",
                "Relik-ordning vid Bossar", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("-------------------------------------------------------------------------------------------------------------------------");
        List <PlayerClass> classes = List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER);
        for (RelicOrder order : RelicOrder.values()) {
            String label = switch (order) {
                case ARMOR_FIRST -> "1. Armor -> Armor Pen -> Zephyr";
                case PEN_FIRST -> "2. Armor Pen -> Armor -> Zephyr";
                case ZEPHYR_FIRST -> "3. Zephyr (+4% Dodge/+3% Crit) -> Armor -> Pen";
            };
            String[] cells = new String[classes.size()];
            for (int c = 0; c < classes.size(); c++) {
                PlayerClass pClass = classes.get(c);
                int a3 = 0, a4 = 0;
                for (int sim = 0; sim < SIMULATIONS_PER_CLASS; sim++) {
                    int reached = simulateSingleRunWithRelicOrder(pClass, 3, 0, 2, 1, 0, 1, 1, 1, true, true, order);
                    if (reached >= 13) a3++;
                    if (reached >= 17) a4++;
                }
                cells[c] = String.format("Akt3:%3.0f%% / Akt4:%3.0f%%",
                        (a3 * 100.0) / SIMULATIONS_PER_CLASS,
                        (a4 * 100.0) / SIMULATIONS_PER_CLASS);
            }
            System.out.printf("%50s | %-22s | %-22s | %-22s%n", label, cells[0], cells[1], cells[2]);
        }
        System.out.println();
    }
    private static void applyBossRelicByOrder(Player player, RelicOrder order) {
        List <String> priority = switch (order) {
            case ARMOR_FIRST -> List.of("ARMOR", "ARMOR_PEN", "DODGE");
            case PEN_FIRST -> List.of("ARMOR_PEN", "ARMOR", "DODGE");
            case ZEPHYR_FIRST -> List.of("DODGE", "ARMOR", "ARMOR_PEN");
        };
        for (String relic : priority) {
            if (player.getClaimedBossRelicCount(relic) < 1) {
                player.claimBossRelic(relic);
                switch (relic) {
                    case "ARMOR" -> player.increaseBaseArmor(1);
                    case "ARMOR_PEN" -> {
                        player.increaseArmorPenetration(1);
                        player.increasePermanentCritChance(GameBalance.BOSS_RELIC_PEN_CRIT_BONUS);
                    }
                    case "DODGE" -> {
                        player.increaseBaseDodge(GameBalance.BOSS_RELIC_DODGE_BONUS);
                        player.increaseMaxDodge(GameBalance.BOSS_RELIC_DODGE_BONUS);
                        player.increasePermanentCritChance(GameBalance.BOSS_RELIC_CRIT_BONUS);
                    }
                }
                return;
            }
        }
    }
}