package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Enemy;
import se.william.firstgameturnbasedcard.model.EnemyType;
import se.william.firstgameturnbasedcard.model.Player;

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
            PauseTransition preDelay = new PauseTransition(Duration.millis(420));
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
                                    ally.addPermanentDamageBonus(1);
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

                    // 2. Utför fiendens intent (inkl. aura-bonus från allierade & Lure/Shell-laddning)
                    Enemy.IntentType currentIntent = enemy.getNextIntent();
                    int auraBonus = encounter.getAllyDamageAuraBonus(enemy);
                    int hpBefore = player.getHp();
                    int blockBefore = player.getBlock();
                    int poisonBefore = player.getPoison();
                    int shredBefore = player.getArmorShred();

                    enemy.performTurn(player, auraBonus);

                    // 2b. Forge Colossus: självutlöst Steam Vent efter överhettad tur
                    if (enemy.getType() == EnemyType.FORGE_COLOSSUS && enemy.consumeSteamVentPendingFlag()) {
                        boolean forced = enemy.consumeSteamVentForcedFlag();
                        SoundManager.play(SoundManager.SoundEffect.POISON);
                        if (enemyNode != null && floatingTextLayer != null) {
                            String ventTag = forced
                                    ? "EARLY VENT! -2 ARMOR (2t)"
                                    : "STEAM VENT! -2 ARMOR (2t)";
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, ventTag, "#ff9e64");
                        }
                        if (bannerLabel != null) {
                            bannerLabel.setText(forced
                                    ? "Forge Colossus vents early — its armor is compromised!"
                                    : "Forge Colossus vents scalding steam — its armor is compromised!");
                        }
                    }

                    // 3. Thornback Beetle Enrage: buffar boss/elite med +1 permanent skada varje runda den lever
                    if (enemy.getType() == EnemyType.THORNBACK_BEETLE) {
                        for (Enemy ally : encounter.getEnemies()) {
                            if (ally.isAlive() && (ally.getType() == EnemyType.ANKYLOSAURUS || ally.getType() == EnemyType.SABRE_TOOTH)) {
                                ally.addPermanentDamageBonus(1);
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

                    // 4. Spore Puff Giftmoln: applicerar +2 Poison per runda oavsett Block (endast i bossfight)
                    boolean bossAlive = encounter.getEnemies().stream().anyMatch(e -> e.isAlive() && e.isBoss());
                    if (enemy.getType() == EnemyType.SPORE_PUFF && bossAlive && player.isAlive()) {
                        int beforeCloud = player.getPoison();
                        player.addPoison(2);
                        int cloudAdded = player.getPoison() - beforeCloud;
                        Node heroForCloud = heroNodeSupplier.get();
                        if (cloudAdded > 0 && heroForCloud != null && floatingTextLayer != null) {
                            SoundManager.play(SoundManager.SoundEffect.POISON);
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroForCloud, "+" + cloudAdded + " Spore Cloud", "#9ece6a");
                            if (bannerLabel != null) {
                                bannerLabel.setText("Spore puff releases a toxic cloud (+" + cloudAdded + " Poison)!");
                            }
                        }
                    }

                    Node heroVisualNode = heroNodeSupplier.get();
                    int hpLost = hpBefore - player.getHp();
                    int blockLost = blockBefore - player.getBlock();
                    int poisonGained = player.getPoison() - poisonBefore;
                    int shredGained = player.getArmorShred() - shredBefore;

                    if (currentIntent == Enemy.IntentType.LURE_CHARGE) {
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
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
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (enemyNode != null && floatingTextLayer != null) {
                            String buffMsg = (currentIntent == Enemy.IntentType.BUFF_ARMOR) ? "+Armor" : "+Block";
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, buffMsg, "#7aa2f7");
                        }
                    } else {
                        boolean isAttack = (currentIntent == Enemy.IntentType.ATTACK
                                || currentIntent == Enemy.IntentType.HEAVY_STRIKE
                                || currentIntent == Enemy.IntentType.MULTI_STRIKE
                                || currentIntent == Enemy.IntentType.POISON_ATTACK
                                || currentIntent == Enemy.IntentType.STARFIRE_BLAST
                                || currentIntent == Enemy.IntentType.COMBO_STRIKE);

                        if (isAttack) {
                            boolean wasDodged = (hpLost == 0 && blockLost == 0 && poisonGained == 0 && shredGained == 0);
                            if (!wasDodged && player.getThorns() > 0 && enemy.isAlive()) {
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
                            else {
                                SoundManager.play(SoundManager.SoundEffect.ATTACK);
                                if (heroVisualNode != null && floatingTextLayer != null) {
                                    CombatAnimator.playShakeAnimation(heroVisualNode);
                                    if (hpLost > 0) {
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + hpLost + " HP", "#f7768e");
                                    } else if (blockLost > 0) {
                                        CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + blockLost + " Block", "#7aa2f7");
                                    }
                                }
                            }
                            if (currentIntent == Enemy.IntentType.COMBO_STRIKE && enemy.getIntentSecondary() > 0
                                    && enemyNode != null && floatingTextLayer != null) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+" + enemy.getIntentSecondary() + " Block", "#7aa2f7");
                            }

                            if (!wasDodged && shredGained > 0 && heroVisualNode != null && floatingTextLayer != null) {
                                final String shredMsg = "-" + player.getArmorShred() + " ARMOR (" + player.getArmorShredTurns() + "t)";
                                PauseTransition staggerShred = new PauseTransition(Duration.millis(160));
                                staggerShred.setOnFinished(_ -> CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, shredMsg, "#c084fc"));
                                staggerShred.play();
                            } else if (!wasDodged && currentIntent == Enemy.IntentType.POISON_ATTACK && heroVisualNode != null && floatingTextLayer != null) {
                                final String poisonMsg = (poisonGained > 0)
                                        ? "+" + poisonGained + " Poison"
                                        : "POISON RESISTED!";
                                final String poisonColor = (poisonGained > 0) ? "#9ece6a" : "#7dcfff";
                                PauseTransition staggerPoison = new PauseTransition(Duration.millis(160));
                                staggerPoison.setOnFinished(_ -> CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, poisonMsg, poisonColor));
                                staggerPoison.play();
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });

            PauseTransition postDelay = new PauseTransition(Duration.millis(750));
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
            if (riftTurn > 0 && riftTurn % 3 == 0) {
                PauseTransition riftBlast = new PauseTransition(Duration.millis(450));
                riftBlast.setOnFinished(_ -> {
                    if (!player.isAlive()) return;
                    player.applyArmorShred(1, 2);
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
