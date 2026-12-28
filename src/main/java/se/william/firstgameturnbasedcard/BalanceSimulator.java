package se.william.firstgameturnbasedcard;

import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class BalanceSimulator {

    private static final int SIMULATIONS_PER_CLASS = 300;

    public static void main(String[] args) {
        System.out.println("=== EVOLUTION ASCENDANT: HEADLESS BALANCE SIMULATION ===");
        System.out.println("Simuleringar per klass och preset: " + SIMULATIONS_PER_CLASS + "\n");

        // 1. FRESH SAVE (0 Meta)
        runSuite("FRESH SAVE (0 Meta) — SAFE PATH (Skip Elites)", 0, 0, 0, 0, 0, false, false);
        runSuite("FRESH SAVE (0 Meta) — GREEDY PATH (All Elites)", 0, 0, 0, 0, 0, true, false);

        // 2. MID META (+10 HP, +3 Blk, +1 Pen)
        runSuite("MID META — SAFE PATH (Skip Elites)", 2, 1, 1, 1, 1, false, true);
        runSuite("MID META — GREEDY PATH (All Elites)", 2, 1, 1, 1, 1, true, true);

        // 3. MAXED META — Jämförelse UTAN vs MED Dodge Cash-In
        runSuite("MAXED META — GREEDY (UTAN Dodge Cash-In)", 4, 4, 2, 2, 2, true, false);
        runSuite("MAXED META — GREEDY (MED Dodge Cash-In + 5th Energy)", 4, 4, 2, 2, 2, true, true);
        runSuite("MAXED META — SAFE (MED Dodge Cash-In + 5th Energy)", 4, 4, 2, 2, 2, false, true);
    }

    private static void runSuite(String label, int goldRank, int hpRank, int blockRank, int armorRank, int penRank,
                                 boolean takeElites, boolean useDodgeCashIn) {
        System.out.println("--- " + label + " ---");
        System.out.printf("%-16s | %-10s | %-10s | %-10s | %-10s | %-12s%n",
                "Klass", "Snitt Lvl", "Akt 1 Boss", "Akt 2 Boss", "Akt 3 Boss", "Akt 4 Clear");
        System.out.println("---------------------------------------------------------------------------------");

        for (PlayerClass pClass : List.of(PlayerClass.IRON_VANGUARD, PlayerClass.PHANTOM_DANCER, PlayerClass.VENOMANCER)) {
            int totalLevel = 0;
            int act1Wins = 0;
            int act2Wins = 0;
            int act3Wins = 0;
            int act4Wins = 0;

            for (int sim = 0; sim < SIMULATIONS_PER_CLASS; sim++) {
                int reached = simulateSingleRun(pClass, goldRank, hpRank, blockRank, armorRank, penRank, takeElites, useDodgeCashIn);
                totalLevel += reached;
                if (reached >= 5) act1Wins++;
                if (reached >= 9) act2Wins++;
                if (reached >= 13) act3Wins++;
                if (reached >= 17) act4Wins++;
            }

            System.out.printf("%-16s | %-10.1f | %-9.0f%% | %-9.0f%% | %-9.0f%% | %-11.0f%%%n",
                    pClass.getClassName(),
                    totalLevel / (double) SIMULATIONS_PER_CLASS,
                    (act1Wins * 100.0) / SIMULATIONS_PER_CLASS,
                    (act2Wins * 100.0) / SIMULATIONS_PER_CLASS,
                    (act3Wins * 100.0) / SIMULATIONS_PER_CLASS,
                    (act4Wins * 100.0) / SIMULATIONS_PER_CLASS
            );
        }
        System.out.println();
    }

    private static int simulateSingleRun(PlayerClass pClass, int goldRank, int hpRank, int blockRank, int armorRank, int penRank,
                                         boolean takeElites, boolean useDodgeCashIn) {
        Player player = new Player("SimHero");
        player.setPlayerClass(pClass);

        // Applicera Meta-bonusar
        player.gainGold(goldRank * 15);
        player.increaseMaxHealth(hpRank * 5);
        player.increaseTurnStartBlock(blockRank * 3);
        player.increaseBaseArmor(armorRank);
        player.increaseArmorPenetration(penRank);

        // Startdraft (1 kort)
        List<CardType> startDraft = player.getDeck().offerStartingDraft(3, pClass);
        if (!startDraft.isEmpty()) {
            player.getDeck().addCard(startDraft.get(0));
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
                if (player.getHp() < player.getMaxHealth() * 0.50) {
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
                List<CardType> eliteCards = encounter.getActEliteCards();
                if (!eliteCards.isEmpty()) {
                    player.getDeck().addCard(eliteCards.get(0));
                }
            } else if (isBoss) {
                player.increaseMaxHealth(GameBalance.BOSS_EVO_HP_BONUS);
                if (act == 1 && player.getBaseEnergy() < player.getMaxEnergy()) {
                    player.increaseBaseEnergy(1);
                }
                if (player.getClaimedBossRelicCount("ARMOR") < 2) {
                    player.claimBossRelic("ARMOR");
                    player.increaseBaseArmor(1);
                } else if (player.getClaimedBossRelicCount("ARMOR_PEN") < 2) {
                    player.claimBossRelic("ARMOR_PEN");
                    player.increaseArmorPenetration(1);
                }
                List<CardType> bossCards = player.getDeck().offerWeightedCardReward(3, act, true, pClass);
                if (!bossCards.isEmpty()) {
                    player.getDeck().addCard(bossCards.get(0));
                }
            }
            else {
                List<CardType> reward = player.getDeck().offerWeightedCardReward(3, act, false, pClass);
                if (!reward.isEmpty() && player.getDeck().size() < 22) {
                    player.getDeck().addCard(reward.get(0));
                }
            }

            encounter.lvlIncrease();
        }
        return 17;
    }

    private static void visitShop(Player player, int act) {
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

        boolean usedBattleAbility = false;

        while (player.isAlive() && encounter.hasAliveEnemies() && turnGuard < 40) {
            turnGuard++;
            player.startNewTurn();

            if (player.getHp() < player.getMaxHealth() * 0.45 && player.hasItems() && !player.hasUsedItemThisBattle()) {
                ItemType potion = player.getInventory().get(0);
                player.useItem(potion);
            }

            Enemy primary = pickBestTarget(enemies);
            if (!usedBattleAbility) {
                if (player.getPlayerClass() == PlayerClass.VENOMANCER && enemies.stream().filter(Enemy::isAlive).count() >= 2) {
                    if (ClassAbilityResolver.useVenomancerAbility(player, primary, enemies)) {
                        usedBattleAbility = true;
                    }
                } else if (player.getPlayerClass() == PlayerClass.PHANTOM_DANCER && primary != null && primary.getIntentValue() >= 10) {
                    if (ClassAbilityResolver.usePhantomDancerAbility(player, primary)) {
                        usedBattleAbility = true;
                    }
                }
            }


            boolean playedSomething = true;
            while (playedSomething && player.isAlive() && encounter.hasAliveEnemies()) {
                playedSomething = false;
                int incomingDmg = estimateIncomingDamage(enemies, player);
                int bestIndex = pickBestCardIndex(player, enemies, incomingDmg);

                if (bestIndex != -1) {
                    CardType card = player.getHand().get(bestIndex);
                    Enemy target = card.requiresTarget() ? pickBestTarget(enemies) : null;
                    if (player.playCard(bestIndex, target, enemies)) {
                        playedSomething = true;
                        if (target != null && target.getType() == EnemyType.FORGE_COLOSSUS
                                && target.consumeSteamVentPendingFlag()) {
                            encounter.spawnForgeColossusVentAdd();
                        }
                        encounter.checkAndReturnStarfireDragon();
                    }
                }
            }
            if (player.getPlayerClass() == PlayerClass.IRON_VANGUARD && player.getBlock() >= 10) {
                ClassAbilityResolver.useIronVanguardAbility(player);
            }
            if (!encounter.hasAliveEnemies()) return true;
            player.endTurn();
            if (player.getPlayerClass() == PlayerClass.VENOMANCER) {
                int totalBoardPoison = enemies.stream()
                        .filter(Enemy::isAlive)
                        .mapToInt(Enemy::getPoison)
                        .sum();
                int siphonBlock = Math.min(10, totalBoardPoison / 2);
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
                                .forEach(a -> a.addPermanentDamageBonus(1));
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
                if (enemy.getType() == EnemyType.FORGE_COLOSSUS && enemy.consumeSteamVentPendingFlag()) {
                    encounter.spawnForgeColossusVentAdd();
                }
                if (enemy.getType() == EnemyType.ARCH_MECHANIC && enemy.consumeOverclockAllyFlag()) {
                    for (Enemy ally : enemies) {
                        if (ally != enemy && ally.isAlive() && ally.getType() != EnemyType.ASTRAL_PORTAL) {
                            ally.gainBlock(5);
                            ally.addPermanentDamageBonus(1);
                            break;
                        }
                    }
                }
                if (enemy.getType() == EnemyType.THORNBACK_BEETLE) {
                    for (Enemy ally : enemies) {
                        if (ally.isAlive() && (ally.getType() == EnemyType.ANKYLOSAURUS || ally.getType() == EnemyType.SABRE_TOOTH)) {
                            ally.addPermanentDamageBonus(1);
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
                if (encounter.getAstralRiftTurns() % 3 == 0) {
                    player.applyArmorShred(1, 2);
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
        }
        return !encounter.hasAliveEnemies() && player.isAlive();
    }
    private static int pickBestCardIndex(Player player, List<Enemy> enemies, int incomingDmg) {
        List<CardType> hand = player.getHand();
        int bestIdx = -1;
        int bestScore = -1;
        boolean needDefense = player.getBlock() < incomingDmg;
        for (int i = 0; i < hand.size(); i++) {
            CardType c = hand.get(i);
            if (!player.canAfford(c)) continue;
            int score = 10;
            if (c.getEnergyCost() == 0 || c.isEnergyChainCard()) score += 90;
            if (c == CardType.ARMOR_1 || c == CardType.ARMOR_2 || c == CardType.ARMOR_3
                    || c == CardType.UTILITY_FORTIFY_1 || c == CardType.UTILITY_FORTIFY_2
                    || c == CardType.UTILITY_UPWIND_1 || c == CardType.UTILITY_UPWIND_2
                    || c == CardType.UTILITY_VENOMVEINS_1 || c == CardType.UTILITY_VENOMVEINS_2) {
                score += 75;
            }
            if (needDefense && (c.getMaxBlock() > 0 || c == CardType.DODGE_STEP_1 || c == CardType.DODGE_STEP_2)) {
                score += 65;
            }
            if (c.isWindStrikeChainCard()) {
                score += (player.getWindCharges() >= 3) ? 80 : 15;
            } else if (c.isShieldBashChainCard()) {
                score += (player.getBlock() >= 8) ? 75 : 20;
            } else if (c == CardType.POISON_CATALYST) {
                Enemy t = pickBestTarget(enemies);
                score += (t != null && t.getPoison() >= 6) ? 85 : 10;
            } else if (c.getCategory() == CardType.CardCategory.ATTACK
                    || c.getCategory() == CardType.CardCategory.COMBO
                    || c.getCategory() == CardType.CardCategory.POISON) {
                score += 45 + (c.getEnergyCost() * 10);
            }
            if (score > bestScore) {
                bestScore = score;
                bestIdx = i;
            }
        }
        return bestIdx;
    }
    private static Enemy pickBestTarget(List<Enemy> enemies) {
        for (Enemy e : enemies) {
            if (e != null && e.isAlive() && e.hasActiveTaunt()) {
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
        for (int i = 0; i < list.size(); i++) {
            CardType upgraded = list.get(i).getUpgradedCard();
            if (upgraded != null && upgraded != list.get(i)) {
                list.set(i, upgraded);
                return;
            }
        }
    }
}