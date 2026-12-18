package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class CombatArenaComponents {

    public static VBox createEnergyOrbNode(Player player) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);

        RadialGradient grad = new RadialGradient(0, 0, 0.35, 0.35, 0.65, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#fff3b0")), new Stop(0.6, Color.web("#e0af68")), new Stop(1.0, Color.web("#9a6b26")));
        Circle core = new Circle(34, grad);
        core.setStroke(Color.web("#fff3b0"));
        core.setStrokeWidth(2);
        core.setEffect(new DropShadow(16, Color.web("#e0af68", 0.85)));

        Circle ring = new Circle(41, Color.TRANSPARENT);
        ring.setStroke(Color.web("#e0af68", 0.45));
        ring.setStrokeWidth(1.5);

        Label val = new Label(player.getEnergy() + "/" + player.getBaseEnergy());
        val.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #16161e;");

        StackPane orb = new StackPane(ring, core, val);
        Label cap = new Label("ENERGY");
        cap.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68; -fx-letter-spacing: 1px;");
        box.getChildren().addAll(orb, cap);
        return box;
    }

    public static VBox createHeroArenaNode(Player player, int currentAct) {
        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane portraitCard = new StackPane();
        portraitCard.setEffect(new DropShadow(14, Color.BLACK));

        Node sprite = SpriteLoader.roundCorners(SpriteLoader.loadHeroSprite(currentAct), 195);

        Label nameLbl = new Label(player.getPlayerName());
        nameLbl.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        nameLbl.setEffect(new DropShadow(6, Color.BLACK));

        portraitCard.getChildren().addAll(sprite);

        StackPane hpBar = UIUtils.createHpBar(player.getHp(), player.getMaxHealth(), "#9ece6a", 195);

        HBox defenseRow = new HBox(6);
        defenseRow.setAlignment(Pos.CENTER);
        defenseRow.getChildren().addAll(
                UIUtils.createIconBadge("/images/icons/icon_dodge.png", "»", player.getEffectiveDodge() + "%", "#9ece6a"),
                UIUtils.createIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(player.getArmor()), "#7dcfff"),
                UIUtils.createIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(player.getBlock()), "#7aa2f7")
        );

        wrapper.getChildren().addAll(nameLbl, portraitCard, hpBar, defenseRow);

        List<ActiveBuff> buffs = player.getActiveBuffs();
        if (!buffs.isEmpty() || !player.getUniqueItems().isEmpty()) {
            VBox buffList = new VBox(4);
            buffList.setAlignment(Pos.CENTER);
            buffList.setPadding(new Insets(4, 0, 0, 0));

            for (ItemType unique : player.getUniqueItems()) {
                Label uLbl = new Label("* " + unique.getItemName() + " (+" + unique.getEffectPower() + " " + unique.getCategory() + ")");
                uLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #e0af68; -fx-font-weight: bold;");
                buffList.getChildren().add(uLbl);
            }
            for (ActiveBuff buff : buffs) {
                Label bLbl = new Label("Buff: +" + buff.getPower() + " " + buff.getType() + " (" + buff.getTurnsRemaining() + " turns)");
                bLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #7dcfff;");
                buffList.getChildren().add(bLbl);
            }
            wrapper.getChildren().add(buffList);
        }

        return wrapper;
    }

    public static VBox createEnemyArenaNode(Enemy enemy, boolean isBoss, Enemy selectedTarget,
                                            Map<Enemy, Integer> enemyMaxHpMap, boolean isEnemyTurnRunning,
                                            Consumer<Enemy> onSelectTarget) {
        double imgSize = isBoss ? 185 : 138;
        VBox wrapper = new VBox(6);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Region.USE_PREF_SIZE);

        StackPane portraitCard = new StackPane();
        boolean isSelected = (enemy == selectedTarget);
        String rimHex = isSelected ? "#f7768e" : (isBoss ? "#e0af68" : "transparent");
        portraitCard.setStyle("-fx-border-color: " + rimHex + "; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
        portraitCard.setEffect(new DropShadow(isSelected ? 18 : 12, isSelected ? Color.web("#f7768e", 0.85) : Color.BLACK));

        Node art = SpriteLoader.roundCorners(SpriteLoader.loadEnemySprite(enemy.getEnemyName(), imgSize), imgSize);
        Label title = new Label(enemy.getEnemyName());
        title.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        title.setEffect(new DropShadow(6, Color.BLACK));
        portraitCard.getChildren().addAll(art);

        int maxHp = enemyMaxHpMap.getOrDefault(enemy, Math.max(1, enemy.getHp()));
        StackPane hpBar = UIUtils.createHpBar(enemy.getHp(), maxHp, "#f7768e", imgSize);

        HBox statsRow = new HBox(6);
        statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().add(
                UIUtils.createIconBadge("/images/icons/icon_attack.png", "⚔", String.valueOf(enemy.getAttackDamage()), "#f7768e")
        );
        if (enemy.getArmor() > 0) {
            statsRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_armor.png", "⛨", String.valueOf(enemy.getArmor()), "#7dcfff")
            );
        }
        if (enemy.getBlock() > 0) {
            statsRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_block.png", "◈", String.valueOf(enemy.getBlock()), "#7aa2f7")
            );
        }
        if (enemy.getPoison() > 0) {
            statsRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_poison.png", "☠", String.valueOf(enemy.getPoison()), "#9ece6a")
            );
        }
        if (enemy.getPoisonResistance() > 0) {
            int resPct = (int) Math.round(enemy.getPoisonResistance() * 100);
            statsRow.getChildren().add(
                    UIUtils.createIconBadge("/images/icons/icon_poison_res.png", "🛡☠", resPct + "%", "#bb9af7")
            );
        }

        wrapper.getChildren().addAll(title, portraitCard, hpBar, statsRow);
        wrapper.setOnMouseEntered(e -> {
            if (!isEnemyTurnRunning && !isSelected) {
                portraitCard.setStyle("-fx-border-color: #e0af68; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
                portraitCard.setScaleX(1.04);
                portraitCard.setScaleY(1.04);
            }
        });
        wrapper.setOnMouseExited(e -> {
            if (!isSelected) {
                portraitCard.setStyle("-fx-border-color: " + rimHex + "; -fx-border-width: 3; -fx-border-radius: 16; -fx-cursor: hand;");
                portraitCard.setScaleX(1.0);
                portraitCard.setScaleY(1.0);
            }
        });

        wrapper.setOnMouseClicked(e -> {
            if (!isEnemyTurnRunning) {
                onSelectTarget.accept(enemy);
            }
        });

        return wrapper;
    }

    public static Pane createFanHandNode(Player player, boolean isEnemyTurnRunning, IntConsumer onPlayCard) {
        Pane handPane = new Pane();
        handPane.setPrefHeight(165);
        handPane.setPickOnBounds(false); // Gör så kort som sticker upp inte blockerar klick i arenan

        List<CardType> hand = player.getHand();
        int count = hand.size();
        if (count == 0) return handPane;

        double cardWidth = 128;
        double maxSpan = 720.0;
        double spacing = count == 1 ? 0 : Math.min(132.0, (maxSpan - cardWidth) / (count - 1));
        double totalWidth = (count - 1) * spacing + cardWidth;
        double mid = (count - 1) / 2.0;

        handPane.setPrefWidth(totalWidth);
        handPane.setMinWidth(totalWidth);
        handPane.setMaxWidth(totalWidth);

        List<CardView> cardNodes = new ArrayList<>();
        double[] baseAngles = new double[count];
        double[] baseYs = new double[count];

        for (int i = 0; i < count; i++) {
            CardType card = hand.get(i);
            CardView cardNode = new CardView(card, player.canAfford(card));

            double offsetFromCenter = i - mid;
            double angle = offsetFromCenter * Math.min(4.0, 22.0 / Math.max(1, count));
            // Lyft upp korten rejält (börjar på -18 istället för +18) så hela effektboxen syns
            double arcY = -22 + Math.abs(offsetFromCenter) * Math.min(3.5, 16.0 / Math.max(1, count));


            baseAngles[i] = angle;
            baseYs[i] = arcY;

            cardNode.setLayoutX(i * spacing);
            cardNode.setLayoutY(arcY);
            cardNode.setRotate(angle);
            cardNodes.add(cardNode);
        }

        handPane.getChildren().addAll(cardNodes);

        for (int i = 0; i < count; i++) {
            final int index = i;
            final CardView cardNode = cardNodes.get(i);

            cardNode.setOnMouseEntered(e -> {
                if (!isEnemyTurnRunning) {
                    SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                    cardNode.toFront();
                    cardNode.setRotate(0);
                    cardNode.setLayoutY(-42);
                    cardNode.setScaleX(1.14);
                    cardNode.setScaleY(1.14);
                }
            });
            cardNode.setOnMouseExited(e -> {
                handPane.getChildren().setAll(cardNodes);
                cardNode.setRotate(baseAngles[index]);
                cardNode.setLayoutY(baseYs[index]);
                cardNode.setScaleX(1.0);
                cardNode.setScaleY(1.0);
            });
            cardNode.setOnMouseClicked(e -> {
                if (!isEnemyTurnRunning) {
                    onPlayCard.accept(index);
                }
            });
        }
        return handPane;
    }


    public static VBox createDrawPileNode(Player player, Runnable onShowDeckViewer) {
        StackPane back = new StackPane();
        back.setPrefSize(86, 120);
        back.setStyle("-fx-background-color: radial-gradient(center 50% 50%, radius 75%, #283048, #141722); -fx-border-color: #e0af68; -fx-border-width: 2; -fx-border-radius: 10; -fx-background-radius: 10; -fx-cursor: hand;");
        back.setEffect(new DropShadow(10, Color.BLACK));
        Region innerFrame = new Region();
        innerFrame.setStyle("-fx-border-color: rgba(122, 162, 247, 0.45); -fx-border-width: 1.5; -fx-border-radius: 6;");
        StackPane.setMargin(innerFrame, new Insets(5));
        Label bgGlyph = new Label("❖\n❖ ❖\n❖");
        bgGlyph.setStyle("-fx-font-size: 16px; -fx-text-fill: rgba(122, 162, 247, 0.14); -fx-text-alignment: center;");
        Label l1 = new Label("DECK");
        l1.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");
        Label l2 = new Label("" + player.getDeck().getCombatDeck().size());
        l2.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        Label l3 = new Label("/ " + player.getDeck().getPlayerDeck().size());
        l3.setStyle("-fx-font-size: 10px; -fx-text-fill: #a9b1d6;");
        VBox info = new VBox(1, l1, l2, l3);
        info.setAlignment(Pos.CENTER);
        back.getChildren().addAll(innerFrame, bgGlyph, info);
        back.setOnMouseClicked(e -> onShowDeckViewer.run());
        VBox wrap = new VBox(back);
        wrap.setAlignment(Pos.CENTER);
        return wrap;
    }
}