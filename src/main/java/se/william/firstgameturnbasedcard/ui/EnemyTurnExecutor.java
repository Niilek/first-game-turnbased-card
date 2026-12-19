package se.william.firstgameturnbasedcard.ui;

import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.Enemy;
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
            Supplier<Map<Enemy, Node>> enemyVisualMapSupplier,
            Supplier<Node> heroVisualSupplier,
            Supplier<Pane> floatingLayerSupplier,
            Supplier<Label> bannerLabelSupplier,
            Consumer<String> onRefreshScreen,
            Runnable onSequenceFinished
    ) {
        List<Enemy> livingEnemies = new ArrayList<>();
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) livingEnemies.add(e);
        }

        SequentialTransition turnSequence = new SequentialTransition();
        for (Enemy enemy : livingEnemies) {
            PauseTransition preDelay = new PauseTransition(Duration.millis(350));
            preDelay.setOnFinished(e -> {
                if (!player.isAlive() || !enemy.isAlive()) return;

                Node enemyNode = enemyVisualMapSupplier.get().get(enemy);
                Node enemySprite = getSpriteOrNode(enemyNode);
                Node heroVisualNode = heroVisualSupplier.get();
                Node heroSprite = getSpriteOrNode(heroVisualNode);
                Pane floatingTextLayer = floatingLayerSupplier.get();
                Label bannerLabel = bannerLabelSupplier.get();

                if (enemySprite != null) {
                    DropShadow attackGlow = new DropShadow(26, Color.web("#f7768e"));
                    attackGlow.setSpread(0.35);
                    enemySprite.setEffect(attackGlow);
                }

                if (enemy.getPoison() > 0) {
                    int pDmg = enemy.triggerPoison();
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    if (bannerLabel != null) {
                        bannerLabel.setText(enemy.getEnemyName() + " suffers " + pDmg + " poison damage!");
                    }
                    if (enemyNode != null) {
                        CombatAnimator.playShakeAnimation(enemySprite);
                        CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "-" + pDmg + " Poison", "#9ece6a");
                    }
                }

                if (enemy.isAlive()) {
                    Enemy.IntentType currentIntent = enemy.getNextIntent();
                    if (currentIntent == Enemy.IntentType.DEFEND) {
                        enemy.performTurn(player);
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getEnemyName() + " raises its guard (+Block)!");
                        }
                        if (enemyNode != null) {
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+" + enemy.getBlock() + " Block", "#7aa2f7");
                        }
                    } else if (currentIntent == Enemy.IntentType.BUFF_ARMOR) {
                        enemy.performTurn(player);
                        SoundManager.play(SoundManager.SoundEffect.BLOCK);
                        if (bannerLabel != null) {
                            bannerLabel.setText(enemy.getEnemyName() + " hardens its armor (+1 Armor)!");
                        }
                        if (enemyNode != null) {
                            CombatAnimator.spawnFloatingText(floatingTextLayer, enemyNode, "+1 Armor", "#7dcfff");
                        }
                    } else {
                        if (enemyNode != null) {
                            CombatAnimator.playLungeAnimation(enemyNode);
                        }
                        int hpBeforeHit = player.getHp();
                        int blockBeforeHit = player.getBlock();
                        int poisonBeforeHit = player.getPoison();

                        enemy.performTurn(player);

                        int hpLost = hpBeforeHit - player.getHp();
                        int poisonGained = player.getPoison() - poisonBeforeHit;
                        boolean wasDodged = (hpLost == 0 && player.getBlock() == blockBeforeHit && enemy.getIntentValue() > 0);

                        if (wasDodged) {
                            SoundManager.play(SoundManager.SoundEffect.DODGE);
                            if (bannerLabel != null) {
                                bannerLabel.setText(enemy.getEnemyName() + " attacks — YOU DODGED!");
                            }
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "DODGE!", "#9ece6a");
                        } else if (hpLost == 0) {
                            SoundManager.play(SoundManager.SoundEffect.BLOCK);
                            if (bannerLabel != null) {
                                bannerLabel.setText(enemy.getEnemyName() + " attacks — BLOCKED / ARMORED!");
                            }
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "BLOCKED!", "#7aa2f7");
                        } else {
                            SoundManager.play(SoundManager.SoundEffect.HIT_TAKEN);
                            if (bannerLabel != null) {
                                bannerLabel.setText(enemy.getEnemyName() + " hits you for " + hpLost + " HP!");
                            }
                            CombatAnimator.playShakeAnimation(heroSprite);
                            CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "-" + hpLost + " HP", "#f7768e");
                        }

                        if (!wasDodged && currentIntent == Enemy.IntentType.POISON_ATTACK) {
                            if (poisonGained > 0) {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "+" + poisonGained + " Poison", "#9ece6a");
                            } else {
                                CombatAnimator.spawnFloatingText(floatingTextLayer, heroVisualNode, "POISON RESISTED!", "#7dcfff");
                            }
                        }
                    }
                }
            });

            PauseTransition postDelay = new PauseTransition(Duration.millis(450));
            postDelay.setOnFinished(e -> {
                Label banner = bannerLabelSupplier.get();
                onRefreshScreen.accept(banner != null ? banner.getText() : "Enemies' Turn...");
            });
            turnSequence.getChildren().addAll(preDelay, postDelay);
        }

        turnSequence.setOnFinished(e -> {
            onSequenceFinished.run();
            if (player.isAlive() && encounter.hasAliveEnemies()) {
                int poisonDmg = player.getPoison();
                player.startNewTurn();
                onRefreshScreen.accept(poisonDmg > 0
                        ? "Your Turn! (Took " + poisonDmg + " poison damage)"
                        : "Your Turn!");
                Node heroVisualNode = heroVisualSupplier.get();
                if (poisonDmg > 0 && heroVisualNode != null) {
                    SoundManager.play(SoundManager.SoundEffect.POISON);
                    CombatAnimator.spawnFloatingText(floatingLayerSupplier.get(), heroVisualNode, "-" + poisonDmg + " Poison", "#9ece6a");
                }
            } else {
                onRefreshScreen.accept("");
            }
        });

        turnSequence.play();
    }

    private static Node getSpriteOrNode(Node container) {
        if (container != null && container.getUserData() instanceof Node sprite) {
            return sprite;
        }
        return container;
    }
}
