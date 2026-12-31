package se.william.firstgameturnbasedcard;

import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BalanceSimulator {
    private static final int SIMULATIONS_PER_CLASS = 500;

    public static void main(String[] args) {
        System.out.println("=== EVOLUTION ASCENDANT: HEADLESS BALANCE SIMULATION ===");
        System.out.println("Simuleringar per klass och milstolpe: " + SIMULATIONS_PER_CLASS + "\n");

        // Kompakt översikt över hela Meta-stegen (Greedy Path vs Safe Path)
        runProgressionLadderSuite(true);
        runProgressionLadderSuite(false);
        runRelicPriorityComparison();
    }

    private static void runProgressionLadderSuite(boolean takeElites) {
        String pathLabel = takeElites ? "GREEDY PATH (All Elites)" : "SAFE PATH (Skip Elites)";
        System.out.println("=========================================================================================================================");
        System.out.println("=== META-STEGEN (" + pathLabel + ") — Akt 1 / Akt 2 / Akt 3 / Akt 4 Clear % ===");
        System.out.println("=========================================================================================================================");
        System.out.printf("%50s | %-22s | %-22s | %-22s%n",
                "Milstolpe (Meta-nivå)", "Iron Vanguard", "Phantom Dancer", "Venomancer");
        System.out.println("-------------------------------------------------------------------------------------------------------------------------");
        record Milestone(String name, int gold, int thorns, int blk, int critC, int critD, int arm, int pen, int dmg,
                         boolean cashIn) {
        }
        List<Milestone> milestones = List.of(
                new Milestone("0. Fresh Save (0 Meta)", 0, 0, 0, 0, 0, 0, 0, 0, false),
                new Milestone("1. Tidig (+15g, +1Thrn, +2Blk)", 1, 1, 1, 0, 0, 0, 0, 0, false),
                new Milestone("2. Tidig+ (+30g,+1Thrn,+2Blk,+3%Crit,+1Arm)", 2, 1, 1, 1, 0, 1, 0, 0, false),
                new Milestone("3. Mid (+30g,+2Thrn,+4Blk,+3%Crit,+1Arm,+1Pen)", 2, 2, 2, 1, 0, 1, 1, 0, true),
                new Milestone("4. Akt 4-mål (Max Akt 1-4 låst: R1 Stats/R2 Thrn)", 3, 2, 2, 1, 1, 1, 1, 1, true),
                new Milestone("5. Handikapp 550+ Shards (R2 upplåst)", 4, 2, 2, 2, 2, 2, 2, 2, true),
                new Milestone("6. Endgame Akt 5+ (R3 upplåst)", 4, 3, 3, 3, 2, 3, 3, 3, true)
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
            System.out.printf("%50s | %-22s | %-22s | %-22s%n", m.name, cells[0], cells[1], cells[2]);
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
        player.gainGold(goldRank * 15);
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

            // Simulera Rest/Shop före Boss (level 3, 7, 11, 15)
            if (level % 4 == 3) {
                if (player.getHp() < player.getMaxHealth() * 0.45) {
                    player.restoreHealth(GameBalance.REST_HEAL_AMOUNT);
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
            } else {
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
                    int reached = simulateSingleRunWithRelicOrder(pClass, 3, 2, 2, 1, 1, 1, 1, 1, true, true, order);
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
                    case "ARMOR_PEN" -> player.increaseArmorPenetration(1);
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