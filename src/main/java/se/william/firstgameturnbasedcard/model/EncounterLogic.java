package se.william.firstgameturnbasedcard.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class EncounterLogic {
    public static final int MAX_ACTS = 4;
    public static final int MAX_ENEMIES_IN_COMBAT = 4;
    public static final int MAX_SAME_ENEMY_TYPE = 2;

    private final List<Enemy> livingEnemies;
    private int level;
    private boolean eliteBattle = false;

    // Starfire Dragon Fas 2 — Astral Rift
    private Enemy stashedStarfireDragon = null;
    private int astralRiftTurns = 0;

    public EncounterLogic() {
        this.livingEnemies = new ArrayList<>();
        this.level = 1;
    }

    public List<Enemy> prepareNextBattle(Player player) {
        boolean isBossNext = (level % 4 == 0);
        if (!isEliteChoiceAvailable() || isBossNext) {
            this.eliteBattle = false;
        }

        int cpBudget = 3 + (level / 2);
        generateEncounter(cpBudget);
        player.getHand().clear();
        player.getDeck().shuffleDeck();
        player.prepareBattleFlags();
        return livingEnemies;
    }

    public void generateEncounter(int maxCp) {
        livingEnemies.clear();
        this.stashedStarfireDragon = null;
        this.astralRiftTurns = 0;

        Random rand = new Random();
        Biome currentBiome = getCurrentBiome();

        // 1. BOSSFIGHT (Level 4, 8, 12, 16)
        if (level % 4 == 0) {
            List<EnemyType> biomeNonBosses = new ArrayList<>();
            Enemy bossInstance = null;
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome) {
                    if (type.isBoss()) {
                        bossInstance = new Enemy(type);
                        livingEnemies.add(bossInstance);
                    } else if (!type.isElite() && !type.isSpawnOnly()) {
                        biomeNonBosses.add(type);
                    }
                }
            }

            // Bossar med dedikerad Fas 2 startar solo så att plats finns för deras adds / portaler
            if (bossInstance != null && (bossInstance.getType() == EnemyType.ANGLERFISH
                    || bossInstance.getType() == EnemyType.STARFIRE_DRAGON)) {
                return;
            }
            if (bossInstance != null && bossInstance.getType() == EnemyType.ANKYLOSAURUS) {
                livingEnemies.add(0, new Enemy(EnemyType.VELOCIRAPTOR));
                return;
            }

            biomeNonBosses.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
            List<EnemyType> minionPool = biomeNonBosses.subList(0, Math.min(2, biomeNonBosses.size()));

            if (!minionPool.isEmpty()) {
                EnemyType chosenMinion = minionPool.get(rand.nextInt(minionPool.size()));
                livingEnemies.add(new Enemy(chosenMinion));
            }
            return;
        }

        // Pool med enbart vanliga fiender (Elites, Bossar och spawnOnly exkluderas)
        List<EnemyType> regularPool = new ArrayList<>();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite() && !type.isSpawnOnly()) {
                regularPool.add(type);
            }
        }

        // 2. ELITE-STRIDER (Level 2, 6, 10, 14 — Unik Elite + 1 följeslagare)
        if (eliteBattle) {
            EnemyType eliteType = getActEliteEnemy();
            livingEnemies.add(new Enemy(eliteType));

            if (eliteType == EnemyType.LIONFISH) {
                livingEnemies.add(new Enemy(EnemyType.ABYSSAL_JELLY));
            } else if (eliteType == EnemyType.SABRE_TOOTH) {
                livingEnemies.add(new Enemy(EnemyType.THORNBACK_BEETLE));
            } else if (!regularPool.isEmpty()) {

                regularPool.sort((a, b) -> Integer.compare(a.getCp(), b.getCp()));
                List<EnemyType> companionPool = regularPool.subList(0, Math.min(2, regularPool.size()));
                EnemyType companion = companionPool.get(rand.nextInt(companionPool.size()));
                livingEnemies.add(new Enemy(companion));
            }

            Collections.shuffle(livingEnemies);
            return;
        }


        // 3. VANLIGA STRIDER (Standard Trio 65%, Swarm 20%, Heavy Duo 15%)
        int stepInAct = ((level - 1) % 4) + 1;
        int act = getCurrentAct();

        int rollArchetype = rand.nextInt(100);
        int targetEnemyCount;
        boolean heavyDuoMode = false;

        if (act == 1 && stepInAct == 1) {
            targetEnemyCount = 2;
        } else if (rollArchetype < 65) {
            targetEnemyCount = 3; // Standard Trio: 1 Tank + 1 Bruiser + 1 Specialist
        } else if (rollArchetype < 85 && act >= 2) {
            targetEnemyCount = 4; // Swarm: 4 fiender (testar AoE & Thorns)
        } else {
            targetEnemyCount = 2; // Heavy Duo: 2 tunga fiender (Tank/Bruiser)
            heavyDuoMode = true;
        }

        Map<EnemyType, Integer> typeCounts = new HashMap<>();
        java.util.Set<EnemyType.EnemyRole> usedRoles = new java.util.HashSet<>();

        // I Heavy Duo prioriterar vi enbart tunga Tanks & Bruisers
        List<EnemyType> activePool = new ArrayList<>(regularPool);
        if (heavyDuoMode) {
            List<EnemyType> heavyOnly = activePool.stream()
                    .filter(t -> t.getRole() == EnemyType.EnemyRole.TANK || t.getRole() == EnemyType.EnemyRole.BRUISER)
                    .toList();
            if (heavyOnly.size() >= 2) {
                activePool = new ArrayList<>(heavyOnly);
            }
        }
        if (targetEnemyCount == 4) {
            activePool.removeIf(t -> t.getRole() == EnemyType.EnemyRole.TANK);
        }

        while (!activePool.isEmpty() && livingEnemies.size() < targetEnemyCount) {
            List<EnemyType> available = activePool.stream()
                    .filter(t -> typeCounts.getOrDefault(t, 0) < MAX_SAME_ENEMY_TYPE)
                    .toList();

            if (available.isEmpty()) {
                break;
            }

            List<EnemyType> distinctRoleCandidates = available.stream()
                    .filter(t -> !usedRoles.contains(t.getRole()))
                    .toList();

            List<EnemyType> pickFrom = !distinctRoleCandidates.isEmpty() ? distinctRoleCandidates : available;

            // I Swarm (4 fiender): max 1 tung 2-3 CP Bruiser, resten lätta 1-CP Specialister
            if (targetEnemyCount == 4) {
                long bruiserCount = livingEnemies.stream()
                        .filter(e -> e.getType().getRole() == EnemyType.EnemyRole.BRUISER || e.getType().getCp() >= 2)
                        .count();
                if (bruiserCount >= 1) {
                    List<EnemyType> lightOnly = pickFrom.stream().filter(t -> t.getCp() == 1).toList();
                    if (!lightOnly.isEmpty()) {
                        pickFrom = lightOnly;
                    }
                }
            }


            EnemyType chosen = pickFrom.get(rand.nextInt(pickFrom.size()));
            livingEnemies.add(new Enemy(chosen));
            usedRoles.add(chosen.getRole());

            int newCount = typeCounts.getOrDefault(chosen, 0) + 1;
            typeCounts.put(chosen, newCount);
            if (newCount >= MAX_SAME_ENEMY_TYPE) {
                activePool.remove(chosen);
            }
        }

        if (livingEnemies.isEmpty()) {
            for (EnemyType type : EnemyType.values()) {
                if (type.getBiome() == currentBiome && !type.isBoss() && !type.isElite() && !type.isSpawnOnly()) {
                    livingEnemies.add(new Enemy(type));
                    break;
                }
            }
        }
        // Placera fiender taktiskt (vänster = frontlinje, höger = backline):
        // Tanks & Bruisers står längst fram (slumpvis ordning sinsemellan), Specialister står alltid bakom!
        final boolean tankFirst = rand.nextBoolean();
        livingEnemies.sort((a, b) -> {
            int rankA = switch (a.getType().getRole()) {
                case TANK -> tankFirst ? 0 : 1;
                case BRUISER -> tankFirst ? 1 : 0;
                case SPECIALIST -> 2;
            };
            int rankB = switch (b.getType().getRole()) {
                case TANK -> tankFirst ? 0 : 1;
                case BRUISER -> tankFirst ? 1 : 0;
                case SPECIALIST -> 2;
            };
            return Integer.compare(rankA, rankB);
        });
    }

    // ==========================================
    // BOSS FAS 2 — STARFIRE DRAGON (ASTRAL RIFT)
    // ==========================================
    public void enterAstralRift(Enemy dragon) {
        if (dragon == null || dragon.getType() != EnemyType.STARFIRE_DRAGON) return;
        this.stashedStarfireDragon = dragon;
        this.astralRiftTurns = 0;
        livingEnemies.remove(dragon);

        // Spawna 3 Astral Portals i bakgrundslagret
        for (int i = 0; i < 3; i++) {
            livingEnemies.add(new Enemy(EnemyType.ASTRAL_PORTAL));
        }
    }

    public boolean isInAstralRift() {
        return stashedStarfireDragon != null;
    }

    public int getAstralRiftTurns() {
        return astralRiftTurns;
    }

    public void incrementAstralRiftTurn() {
        if (stashedStarfireDragon != null) {
            this.astralRiftTurns++;
        }
    }

    public boolean checkAndReturnStarfireDragon() {
        if (stashedStarfireDragon == null) return false;

        boolean portalsAlive = false;
        for (Enemy e : livingEnemies) {
            if (e.isAlive() && e.getType() == EnemyType.ASTRAL_PORTAL) {
                portalsAlive = true;
                break;
            }
        }

        if (!portalsAlive) {
            int chargeBonus = Math.min(3, astralRiftTurns / 2);
            if (chargeBonus > 0) {
                stashedStarfireDragon.addPermanentDamageBonus(chargeBonus);
            }
            livingEnemies.add(stashedStarfireDragon);
            this.stashedStarfireDragon = null;
            this.astralRiftTurns = 0;
            return true;
        }
        return false;
    }

    public List<Enemy> spawnBossPhase2Adds(Enemy boss) {
        if (boss == null) return Collections.emptyList();
        return switch (boss.getType()) {
            case ANGLERFISH -> spawnAddTypes(EnemyType.ABYSSAL_JELLY, EnemyType.LUMINOUS_MINNOW);
            case ANKYLOSAURUS -> spawnAddTypes(EnemyType.THORNBACK_BEETLE, EnemyType.VELOCIRAPTOR);
            default -> Collections.emptyList();
        };
    }

    // Behålls för bakåtkompatibilitet med nuvarande CombatController-anrop
    public List<Enemy> spawnAnglerfishLureAdds() {
        return spawnAddTypes(EnemyType.ABYSSAL_JELLY, EnemyType.LUMINOUS_MINNOW);
    }

    private List<Enemy> spawnAddTypes(EnemyType... addTypes) {
        List<Enemy> spawned = new ArrayList<>();
        for (EnemyType addType : addTypes) {
            long aliveCount = livingEnemies.stream()
                    .filter(e -> e.isAlive() && e.getType() != EnemyType.ASTRAL_PORTAL)
                    .count();
            if (aliveCount >= MAX_ENEMIES_IN_COMBAT) break;
            Enemy add = new Enemy(addType);
            livingEnemies.add(add);
            spawned.add(add);
        }
        return spawned;
    }

    public int getAllyDamageAuraBonus(Enemy actingEnemy) {
        int bonus = 0;
        for (Enemy other : livingEnemies) {
            if (other != actingEnemy && other.isAlive()) {
                bonus += other.getDamageAuraBonus();
            }
        }
        return bonus;
    }

    public int getAllyPoisonAuraBonus(Enemy actingEnemy) {
        int bonus = 0;
        for (Enemy other : livingEnemies) {
            if (other != actingEnemy && other.isAlive()) {
                bonus += other.getPoisonAuraBonus();
            }
        }
        return bonus;
    }

    public List<Enemy> applyAllyBuff(Enemy source, int blockAmount, int armorAmount, boolean includeSelf) {
        List<Enemy> buffed = new ArrayList<>();
        if (source == null || !source.isAlive()) {
            return buffed;
        }
        for (Enemy ally : livingEnemies) {
            if (!ally.isAlive() || ally.getType() == EnemyType.ASTRAL_PORTAL) {
                continue;
            }
            if (!includeSelf && ally == source) {
                continue;
            }
            boolean changed = false;
            if (blockAmount > 0) {
                ally.gainBlock(blockAmount);
                changed = true;
            }
            if (armorAmount > 0) {
                int cap = switch (ally.getType().getAct()) {
                    case 1 -> 2;
                    case 2 -> 3;
                    case 3 -> 4;
                    default -> 5;
                };
                if (ally.getArmor() < cap) {
                    ally.gainArmor(armorAmount);
                    changed = true;
                }
            }
            if (changed) {
                buffed.add(ally);
            }
        }
        return buffed;
    }

    public int getCurrentAct() {
        return Math.min(MAX_ACTS, ((level - 1) / 4) + 1);
    }

    public Biome getCurrentBiome() {
        return Biome.getStandardBiomeForAct(getCurrentAct());
    }

    public boolean isGameCompleted() {
        return level > MAX_ACTS * 4;
    }

    public boolean isEliteChoiceAvailable() {
        return level % 4 == 2;
    }

    public EnemyType getActEliteEnemy() {
        Biome currentBiome = getCurrentBiome();
        for (EnemyType type : EnemyType.values()) {
            if (type.getBiome() == currentBiome && type.isElite()) {
                return type;
            }
        }
        return EnemyType.LIONFISH;
    }

    public List<CardType> getActEliteCards() {
        EnemyType eliteEnemy = getActEliteEnemy();
        List<CardType> eliteCards = new ArrayList<>();
        for (CardType card : CardType.values()) {
            if (card.getTier() == CardType.CardTier.ELITE && card.getSourceEnemy() == eliteEnemy) {
                eliteCards.add(card);
            }
        }
        if (eliteCards.isEmpty()) {
            eliteCards.add(CardType.ELITE_LIONFISH);
        }
        return eliteCards;
    }


    public void lvlIncrease() {
        this.level++;
    }

    public void setEliteBattle(boolean eliteBattle) {
        this.eliteBattle = eliteBattle;
    }

    public void resetEncounterFlags() {
        this.eliteBattle = false;
    }

    public List<Enemy> getLivingEnemies() {
        return livingEnemies;
    }

    public boolean hasAliveEnemies() {
        if (stashedStarfireDragon != null && stashedStarfireDragon.isAlive()) {
            return true;
        }
        for (Enemy enemy : livingEnemies) {
            if (enemy.isAlive()) {
                return true;
            }
        }
        return false;
    }

    public List<Enemy> getEnemies() {
        return livingEnemies;
    }

    public boolean isEliteBattle() {
        return eliteBattle;
    }

    public int getLevel() {
        return level;
    }

    public int getBattleGoldReward() {
        int total = 0;
        for (Enemy enemy : livingEnemies) {
            total += enemy.getCreditReward();
        }
        if (stashedStarfireDragon != null) {
            total += stashedStarfireDragon.getCreditReward();
        }
        if (eliteBattle) {
            total = (int) Math.round(total * GameBalance.ELITE_GOLD_MULTIPLIER);
        }
        return total;
    }

    public int getBattleCreditReward() {
        return getBattleGoldReward();
    }
}