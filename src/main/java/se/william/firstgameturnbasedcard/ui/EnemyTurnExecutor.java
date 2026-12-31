package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class EnemyTurnExecutor {

    public static void executeEnemyTurn(
            Player player,
            EncounterLogic encounter,
            Supplier<Node> heroNodeSupplier,
            Supplier<Pane> floatingLayerSupplier,
            Supplier<Map<Enemy, Node>> enemyMapSupplier,
            Supplier<Label> bannerLabelSupplier,
            Consumer<String> onRefreshScreen,
            Runnable onEnemyTurnComplete
    ) {
        List<Enemy> livingEnemies = new ArrayList<>();
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) {
                livingEnemies.add(e);
            }
        }

        SequentialTransition turnSequence = new SequentialTransition();


        for (Enemy enemy : livingEnemies) {
            // Lugn takt så du hinner se varje fiendes tur en i taget
            PauseTransition preDelay = new PauseTransition(Duration.millis(480));
            preDelay.setOnFinished(_ -> {
                try {
                    if (!enemy.isAlive() || !player.isAlive()) return;

                    Pane floatingTextLayer = floatingLayerSupplier.get();
                    Map<Enemy, Node> enemyMap = enemyMapSupplier.get();
                    Node enemyNode = enemyMap != null ? enemyMap.get(enemy) : null;
                    Label bannerLabel = bannerLabelSupplier.get();

                    // 0. Astral Portal (Starfire Dragon Fas 2)

                    if (enemy.getType() == EnemyType.ASTRAL_PORTAL) {
                        long aliveAdds = encounter.getEnemies().stream()
                                .filter(e -> e.isAlive() && e.getType() != EnemyType.ASTRAL_PORTAL)
                                .count();

                        if (aliveAdds < 4) {
                            Enemy wisp = new Enemy(EnemyType.STAR_WISP);
                            encounter.getEnemies().add(wisp);
                            SoundManager.play(SoundManager.SoundEffect.POISON);
                            if (enemyNode != null && floatingTextLayer != null) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "SPAWN: Star wisp!", "#bb9af7");
                            }
                            if (bannerLabel != null) {
                                bannerLabel.setText("An Astral Portal summons a Star wisp!");
                            }
                        } else {
                            // Brädet är fullt (4 fiender) -> OVERCHARGE (+1 permanent dmg till alla)
                            for (Enemy ally : encounter.getEnemies()) {
                                if (ally.isAlive() && ally.getType() != EnemyType.ASTRAL_PORTAL) {
                                    ally.addPermanentDamageBonus(GameBalance.ASTRAL_PORTAL_OVERCHARGE_DMG);
                                    Node allyNode = enemyMap != null ? enemyMap.get(ally) : null;
                                    if (allyNode != null && floatingTextLayer != null) {
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, allyNode, "+1 DMG!", "#ff9e64");
                                    }
                                }
                            }
                            if (bannerLabel != null) {
                                bannerLabel.setText("Astral Overcharge! All enemies gain +1 permanent damage!");
                            }
                        }
                        return; // Portaler gör ingen egen attack
                    }

                    // 1. Gift-tick i början av fiendens tur
                    boolean surfacedFromPoison = false;
                    if (enemy.getPoison() > 0) {
                        boolean wasSubmerged = enemy.isSubmerged();
                        int pDmg = enemy.triggerPoison();
                        SoundManager.play(SoundManager.SoundEffect.POISON);

                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getDisplayName() + " suffers " + pDmg + " poison damage!");
                        }
                        if (enemyNode != null && floatingTextLayer != null && pDmg > 0) {
                            CombatAnimator.playShakeAnimation(enemyNode);
                            String pTag;
                            if (wasSubmerged) {
                                pTag = (enemy.getType() == EnemyType.ANKYLOSAURUS)
                                        ? "-" + pDmg + " Shell Poison"
                                        : "-" + pDmg + " Lure Poison";
                            } else {
                                pTag = "-" + pDmg + " Poison";
                            }
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, pTag, "#9ece6a");
                        }
                        if (wasSubmerged && !enemy.isSubmerged()) {
                            surfacedFromPoison = true;
                            if (enemyNode != null && floatingTextLayer != null) {
                                String breakTag = (enemy.getType() == EnemyType.ANKYLOSAURUS)
                                        ? "SHELL BROKEN! ENRAGE READY!"
                                        : "LURE BROKEN! SURFACING!";
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, breakTag, "#fde047");
                            }
                        }
                    }

                    if (!enemy.isAlive() || !player.isAlive()) return;

                    // Om bossen precis bröt ytan av gift: den har nu laddat upp sin stora attack,
                    // men väntar till nästa runda så spelaren hinner se intentet!
                    if (surfacedFromPoison) {
                        return;
                    }

                    if (!enemy.isAlive() || !player.isAlive()) return;
                    // Om bossen precis bröt ytan av gift: den har nu laddat upp sin stora attack,
                    // men väntar till nästa runda så spelaren hinner se intentet!
                    if (surfacedFromPoison) {
                        return;
                    }

                    if (!enemy.isAlive() || !player.isAlive()) return;

                    // Nebula Mantis: Apex Predator (+2 permanent DMG för varje död allierad)
                    if (enemy.getType() == EnemyType.NEBULA_MANTIS) {
                        long deadAllies = encounter.getEnemies().stream()
                                .filter(e -> e != enemy && !e.isAlive())
                                .count();
                        int expectedBonus = (int) deadAllies * GameBalance.NEBULA_MANTIS_APEX_DMG_PER_DEAD_ALLY;
                        if (enemy.getPermanentDamageBonus() < expectedBonus) {
                            int gain = expectedBonus - enemy.getPermanentDamageBonus();
                            enemy.addPermanentDamageBonus(gain);
                            if (enemyNode != null && floatingTextLayer != null) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "APEX: +" + gain + " DMG!", "#f7768e");
                            }
                            if (bannerLabel != null) {
                                bannerLabel.setText("Nebula Mantis feeds on the fallen (+" + gain + " permanent damage)!");
                            }
                        }
                    }

                    // 2. Utför fiendens intent (inkl. aura-bonus från allierade & Lure/Shell-laddning)
                    Enemy.IntentType currentIntent = enemy.getNextIntent();
                    int auraBonus = encounter.getAllyDamageAuraBonus(enemy);
                    int poisonAura = encounter.getAllyPoisonAuraBonus(enemy);
                    int hpBefore = player.getHp();
                    int blockBefore = player.getBlock();
                    int poisonBefore = player.getPoison();
                    int shredBefore = player.getArmorShred();

                    enemy.performTurn(player, auraBonus, poisonAura);
                    if (currentIntent == Enemy.IntentType.BUFF_ALLIES) {
                        int allyBlock = Math.max(1, enemy.getIntentValue());
                        List<Enemy> buffedAllies = encounter.applyAllyBuff(enemy, allyBlock, 0, false);
                        SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                        if (enemy.getIntentSecondary() > 0 && !buffedAllies.isEmpty()) {
                            Enemy empowered = buffedAllies.get(0);
                            empowered.addPermanentDamageBonus(enemy.getIntentSecondary());
                            if (floatingTextLayer != null && enemyMap != null && enemyMap.get(empowered) != null) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyMap.get(empowered), "+" + enemy.getIntentSecondary() + " DMG!", "#ff9e64");
                            }
                        }
                        if (floatingTextLayer != null && enemyMap != null) {
                            for (Enemy ally : buffedAllies) {
                                Node allyNode = enemyMap.get(ally);
                                if (allyNode != null) {
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, allyNode, "+" + allyBlock + " Block", "#7aa2f7");
                                }
                            }
                        }
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getDisplayName() + " channels the tide (+" + allyBlock + " Block & +1 DMG)!");
                        }
                    }
                    // 2b. Forge Colossus / Tide Colossus: självutlöst vent + spawna add
                    if ((enemy.getType() == EnemyType.FORGE_COLOSSUS || enemy.getType() == EnemyType.TIDE_COLOSSUS)
                            && enemy.consumeSteamVentPendingFlag()) {
                        boolean forced = enemy.consumeSteamVentForcedFlag();
                        List<Enemy> spawned = encounter.spawnForgeColossusVentAdd();
                        SoundManager.play(SoundManager.SoundEffect.POISON);

                        boolean isTide = (enemy.getType() == EnemyType.TIDE_COLOSSUS);

                        if (enemyNode != null && floatingTextLayer != null) {
                            String ventTag;
                            if (isTide) {
                                ventTag = forced
                                        ? "EARLY SURGE! -2 ARMOR • +1 PERM DMG"
                                        : "TIDAL SURGE! -2 ARMOR • +1 PERM DMG";
                            } else {
                                ventTag = forced
                                        ? "EARLY VENT! -2 ARMOR • +1 PERM DMG"
                                        : "STEAM VENT! -2 ARMOR • +1 PERM DMG";
                            }
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, ventTag, "#ff9e64");
                        }

                        if (bannerLabel != null) {
                            String spawnNote = "";
                            if (!spawned.isEmpty()) {
                                spawnNote = isTide
                                        ? " A Crested gryphon swoops down from the spires!"
                                        : " A Steam hound emerges from the vents!";
                            }
                            String mainMsg = isTide
                                    ? (forced
                                    ? "Tide Colossus surges early — its marble armor cracks!"
                                    : "Tide Colossus unleashes a tidal surge — its armor cracks!")
                                    : (forced
                                    ? "Forge Colossus vents early — its armor is compromised!"
                                    : "Forge Colossus vents scalding steam — its armor is compromised!");
                            bannerLabel.setText(mainMsg + spawnNote);
                        }
                    }


                    // 2c. Arch Mechanic / Solar Archon: Overclock Ally (ger +5 Block & +1 permanent DMG till allierad)
                    if ((enemy.getType() == EnemyType.ARCH_MECHANIC || enemy.getType() == EnemyType.SOLAR_ARCHON)
                            && enemy.consumeOverclockAllyFlag()) {
                        for (Enemy ally : encounter.getEnemies()) {
                            if (ally != enemy && ally.isAlive() && ally.getType() != EnemyType.ASTRAL_PORTAL) {
                                ally.gainBlock(GameBalance.ARCH_MECHANIC_OVERCLOCK_BLOCK);
                                ally.addPermanentDamageBonus(GameBalance.ARCH_MECHANIC_OVERCLOCK_DMG);
                                Node allyNode = enemyMap != null ? enemyMap.get(ally) : null;
                                if (allyNode != null && floatingTextLayer != null) {
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, allyNode, "OVERCLOCK: +5 Blk / +1 Dmg!", "#ff9e64");
                                }
                                if (bannerLabel != null) {
                                    bannerLabel.setText(enemy.getDisplayName() + " empowers " + ally.getDisplayName() + " (+5 Block & +1 damage)!");
                                }
                                break;
                            }
                        }
                    }

                    // 3. Thornback Beetle Enrage: buffar boss/elite med +1 permanent skada varje runda den lever
                    if (enemy.getType() == EnemyType.THORNBACK_BEETLE) {
                        for (Enemy ally : encounter.getEnemies()) {
                            if (ally.isAlive() && (ally.getType() == EnemyType.ANKYLOSAURUS || ally.getType() == EnemyType.SABRE_TOOTH)) {
                                ally.addPermanentDamageBonus(GameBalance.THORNBACK_ENRAGE_DMG_PER_TURN);
                                Node targetAllyNode = enemyMap != null ? enemyMap.get(ally) : null;
                                if (targetAllyNode != null && floatingTextLayer != null) {
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, targetAllyNode, "+1 Enrage Dmg!", "#ff9e64");
                                }
                                if (bannerLabel != null) {
                                    bannerLabel.setText("Thornback beetle empowers " + ally.getDisplayName() + " (+1 permanent damage)!");
                                }
                                break;
                            }
                        }
                    }

                    Node heroVisualNode = heroNodeSupplier.get();
                    int hpLost = hpBefore - player.getHp();
                    int blockLost = blockBefore - player.getBlock();
                    int poisonGained = player.getPoison() - poisonBefore;
                    int shredGained = player.getArmorShred() - shredBefore;

                    if (currentIntent == Enemy.IntentType.LURE_CHARGE) {
                        SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                        if (enemyNode != null && floatingTextLayer != null) {
                            if (enemy.isSubmerged()) {
                                String chargeTag = (enemy.getType() == EnemyType.ANKYLOSAURUS)
                                        ? "+4 Shell Charge!"
                                        : "+3 Eruption Charge!";
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, chargeTag, "#38bdf8");
                            } else {
                                String surfaceTag = (enemy.getType() == EnemyType.ANKYLOSAURUS)
                                        ? "SHELL OPEN! MULTI-STRIKE!"
                                        : "SURFACING! ERUPTION READY!";
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, surfaceTag, "#fde047");
                            }
                        }
                    } else if (currentIntent == Enemy.IntentType.DEFEND || currentIntent == Enemy.IntentType.BUFF_ARMOR) {
                        SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                        if (enemyNode != null && floatingTextLayer != null) {
                            String buffMsg = (currentIntent == Enemy.IntentType.BUFF_ARMOR) ? "+Armor" : "+Block";
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, buffMsg, "#7aa2f7");
                        }
                    } else if (currentIntent == Enemy.IntentType.BUFF_DAMAGE) {
                        SoundManager.play(SoundManager.SoundEffect.SHIELD_BUFF);
                        if (enemyNode != null && floatingTextLayer != null) {
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+DMG & Block!", "#ff9e64");
                        }
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getDisplayName() + " powers up its attacks!");
                        }
                    } else {
                        boolean isAttack = (currentIntent == Enemy.IntentType.ATTACK
                                || currentIntent == Enemy.IntentType.HEAVY_STRIKE
                                || currentIntent == Enemy.IntentType.MULTI_STRIKE
                                || currentIntent == Enemy.IntentType.POISON_ATTACK
                                || currentIntent == Enemy.IntentType.STARFIRE_BLAST
                                || currentIntent == Enemy.IntentType.COMBO_STRIKE);

                        if (isAttack) {
                            // 1. Fienden gör sitt utfall mot hjälten (balkong-slam för Tide Colossus)
                            if (enemyNode != null) {
                                if (enemy.getType() == EnemyType.TIDE_COLOSSUS) {
                                    CombatAnimator.playColossusBalconySlamAnimation(floatingTextLayer, enemyNode);
                                } else {
                                    CombatAnimator.playLungeAnimation(enemyNode);
                                    if (floatingTextLayer != null) {
                                        CombatAnimator.spawnGroundDustPuff(floatingTextLayer, enemyNode, false);
                                    }
                                }
                            }

                            boolean wasDodged = (hpLost == 0 && blockLost == 0 && poisonGained == 0 && shredGained == 0);

                            if (wasDodged) {
                                // DODGE: Hjälten kastar sig bakåt med rörelseoskärpa & grön chockvåg
                                SoundManager.play(SoundManager.SoundEffect.DODGE);
                                if (bannerLabel != null) {
                                    bannerLabel.setText("You DODGED " + enemy.getDisplayName() + "'s attack!");
                                }
                                if (heroVisualNode != null && floatingTextLayer != null) {
                                    CombatAnimator.playHeroDodgeAnimation(floatingTextLayer, heroVisualNode);
                                    CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "DODGED!", "#9ece6a");
                                }
                            } else {
                                // Träff eller Block: visa tydlig reaktion på hjälten
                                if (hpLost == 0 && blockLost > 0) {
                                    // HELBLOCKERAD: Blå energisköld flammar upp framför hjälten
                                    SoundManager.play(SoundManager.SoundEffect.BLOCK);
                                    if (bannerLabel != null) {
                                        bannerLabel.setText("You BLOCKED " + enemy.getDisplayName() + "'s attack (-" + blockLost + " Block)!");
                                    }
                                    if (heroVisualNode != null && floatingTextLayer != null) {
                                        CombatAnimator.playHeroBlockAnimation(floatingTextLayer, heroVisualNode);
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "BLOCKED (-" + blockLost + ")", "#7aa2f7");
                                    }
                                } else {
                                    // HP-SKADA (ev. delvis reducerad av Block): Röd träffskakning

                                    SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
                                    if (bannerLabel != null) {
                                        String blockNote = (blockLost > 0) ? " (" + blockLost + " blocked)" : "";
                                        bannerLabel.setText(enemy.getDisplayName() + " hits you for " + hpLost + " damage" + blockNote + "!");
                                    }
                                    if (heroVisualNode != null && floatingTextLayer != null) {
                                        CombatAnimator.playShakeAnimation(heroVisualNode);
                                        var hb = floatingTextLayer.sceneToLocal(heroVisualNode.localToScene(heroVisualNode.getBoundsInLocal()));
                                        CombatVfxEngine.playShockwaveRing(floatingTextLayer, hb.getCenterX(), hb.getCenterY(), "#f7768e", 2.6, 3.8);
                                        CombatVfxEngine.spawnParticleBurst(floatingTextLayer, hb.getCenterX(), hb.getCenterY(), "#f7768e", 10);

                                        if (hpLost > 0) {
                                            CombatAnimator.spawnHeroShieldZoneText(floatingTextLayer, heroVisualNode, "-" + hpLost + " HP", "#f7768e");
                                        }
                                        if (blockLost > 0) {
                                            PauseTransition staggerBlk = new PauseTransition(Duration.millis(140));
                                            staggerBlk.setOnFinished(_ -> CombatAnimator.spawnHeroShieldZoneText(floatingTextLayer, heroVisualNode, "-" + blockLost + " Block", "#7aa2f7"));
                                            staggerBlk.play();
                                        }
                                    }
                                }

                                // Thorns-motattack (körs oberoende av om block/hp tog emot slaget)
                                if (player.getThorns() > 0 && enemy.isAlive()) {
                                    int hits = (currentIntent == Enemy.IntentType.MULTI_STRIKE)
                                            ? Math.max(1, enemy.getIntentSecondary())
                                            : 1;
                                    int thornsDmg = player.getThorns() * hits;
                                    enemy.takeDamage(thornsDmg);
                                    if (enemyNode != null && floatingTextLayer != null) {
                                        CombatAnimator.playShakeAnimation(enemyNode);
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "-" + thornsDmg + " Thorns", "#ff9e64");
                                    }
                                }
                            }

                            if (currentIntent == Enemy.IntentType.COMBO_STRIKE && enemy.getIntentSecondary() > 0
                                    && enemyNode != null && floatingTextLayer != null) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+" + enemy.getIntentSecondary() + " Block", "#7aa2f7");
                            }

                            if (!wasDodged && shredGained > 0 && heroVisualNode != null && floatingTextLayer != null) {
                                final String shredMsg = "-" + player.getArmorShred() + " ARMOR (" + player.getArmorShredTurns() + "t)";
                                PauseTransition staggerShred = new PauseTransition(Duration.millis(180));
                                staggerShred.setOnFinished(_ -> CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, shredMsg, "#c084fc"));
                                staggerShred.play();
                            } else if (!wasDodged && currentIntent == Enemy.IntentType.POISON_ATTACK && heroVisualNode != null && floatingTextLayer != null) {
                                final String poisonMsg = (poisonGained > 0)
                                        ? "+" + poisonGained + " Poison"
                                        : "POISON RESISTED!";
                                final String poisonColor = (poisonGained > 0) ? "#9ece6a" : "#7dcfff";
                                PauseTransition staggerPoison = new PauseTransition(Duration.millis(180));
                                staggerPoison.setOnFinished(_ -> CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, poisonMsg, poisonColor));
                                staggerPoison.play();
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            PauseTransition postDelay = new PauseTransition(Duration.millis(980));

            postDelay.setOnFinished(_ -> {
                try {
                    if (!player.isAlive() || !encounter.hasAliveEnemies()) return;
                    Label banner = bannerLabelSupplier.get();
                    onRefreshScreen.accept(banner != null ? banner.getText() : "Enemies' Turn...");
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
            turnSequence.getChildren().addAll(preDelay, postDelay);
        }
        if (encounter.isInAstralRift() && player.isAlive()) {
        int riftTurn = encounter.getAstralRiftTurns();
        if (riftTurn > 0 && riftTurn % GameBalance.ASTRAL_RIFT_MELT_INTERVAL == 0) {
            PauseTransition riftBlast = new PauseTransition(Duration.millis(450));
            riftBlast.setOnFinished(_ -> {
                if (!player.isAlive()) return;
                player.applyArmorShred(GameBalance.ASTRAL_RIFT_MELT_SHRED, GameBalance.ASTRAL_RIFT_MELT_TURNS);

                SoundManager.play(SoundManager.SoundEffect.POISON);

                    Node heroVisualNode = heroNodeSupplier.get();
                    Pane floatingTextLayer = floatingLayerSupplier.get();
                    Label bannerLabel = bannerLabelSupplier.get();

                    if (heroVisualNode != null && floatingTextLayer != null) {
                        CombatAnimator.playShakeAnimation(heroVisualNode);
                        CombatAnimator.spawnFloatingText(
                                floatingTextLayer, heroVisualNode,
                                "RIFT MELT: -1 ARMOR (2t)", "#c084fc"
                        );
                    }
                    if (bannerLabel != null) {
                        bannerLabel.setText("Starfire Dragon strikes from the Astral Rift — your armor melts (-1 Armor, 2t)!");
                    }
                });
                turnSequence.getChildren().add(riftBlast);
            }
        }
        turnSequence.setOnFinished(_ -> onEnemyTurnComplete.run());
        turnSequence.play();
    }
}
