package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.MetaProgression;

public final class MetaUpgradeDialog {

    private MetaUpgradeDialog() {}

    public static void show(Runnable onCloseCallback) {
        MetaProgression meta = MetaProgression.getInstance();

        Stage dialog = new Stage(StageStyle.TRANSPARENT);
        dialog.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(14);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(24, 28, 24, 28));
        root.setPrefWidth(540);
        root.setStyle("-fx-background-color: #11131d; "
                + "-fx-border-color: #e0af68; -fx-border-width: 2; "
                + "-fx-border-radius: 16; -fx-background-radius: 16;");
        root.setEffect(new DropShadow(24, Color.BLACK));

        Label header = new Label("✦ ASTRAL EVOLUTION VAULT ✦");
        header.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #fde047;");

        Label sub = new Label("Experiment freely — respec your Astral Shards anytime at no cost");
        sub.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8;");

        Label shardsLbl = new Label();
        shardsLbl.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #bb9af7; "
                + "-fx-background-color: rgba(187, 154, 247, 0.14); "
                + "-fx-border-color: rgba(187, 154, 247, 0.45); -fx-border-width: 1.2; "
                + "-fx-padding: 6 16; -fx-background-radius: 10; -fx-border-radius: 10;");

        VBox upgradesList = new VBox(10);
        upgradesList.setAlignment(Pos.CENTER);

        Button respecBtn = UIUtils.createStyledButton("↺ Respec Points (Free)", "#e0af68");
        Button closeBtn = UIUtils.createStyledButton("Close", "#7aa2f7");

        Runnable refreshUI = new Runnable() {
            @Override
            public void run() {
                shardsLbl.setText("◈ Available Shards: " + meta.getAstralShards());
                respecBtn.setDisable(!meta.canRespec());
                respecBtn.setOpacity(meta.canRespec() ? 1.0 : 0.45);
                upgradesList.getChildren().clear();

                for (MetaProgression.Upgrade upg : MetaProgression.Upgrade.values()) {
                    upgradesList.getChildren().add(createUpgradeRow(meta, upg, this));
                }
            }
        };
        refreshUI.run();

        respecBtn.setOnAction(_ -> {
            if (meta.canRespec()) {
                meta.respecAll();
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                refreshUI.run();
            }
        });

        closeBtn.setOnAction(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
            dialog.close();
            if (onCloseCallback != null) {
                onCloseCallback.run();
            }
        });

        HBox bottomButtons = new HBox(14, respecBtn, closeBtn);
        bottomButtons.setAlignment(Pos.CENTER);

        root.getChildren().addAll(header, sub, shardsLbl, upgradesList, bottomButtons);

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);
        dialog.setScene(scene);
        dialog.showAndWait();
    }

    private static HBox createUpgradeRow(MetaProgression meta, MetaProgression.Upgrade upg, Runnable onRefresh) {
        int rank = meta.getRank(upg);
        int maxRank = upg.getMaxRank();
        int unlockedMax = meta.getUnlockedMaxRank(upg);
        boolean isMaxed = (rank >= maxRank);
        boolean isLockedTier = (!isMaxed && rank >= unlockedMax);
        boolean canBuy = meta.canPurchase(upg);

        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(9, 14, 9, 14));
        row.setStyle("-fx-background-color: rgba(22, 27, 44, 0.85); "
                + "-fx-border-color: " + (isMaxed ? "#9ece6a66" : (isLockedTier ? "rgba(224, 175, 104, 0.35)" : "rgba(122, 162, 247, 0.35)")) + "; "
                + "-fx-border-width: 1.2; -fx-border-radius: 10; -fx-background-radius: 10;");

        VBox infoBox = new VBox(2);
        Label titleLbl = new Label(upg.getDisplayName() + "  [" + rank + " / " + maxRank + "]");
        titleLbl.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: " + (isMaxed ? "#9ece6a" : "#f8fafc") + ";");

        Label descLbl = new Label(upg.getDescription());
        descLbl.setStyle("-fx-font-size: 11.5px; -fx-text-fill: #94a3b8;");
        infoBox.getChildren().addAll(titleLbl, descLbl);

        String lockHint = meta.getLockHint(upg);
        if (lockHint != null && isLockedTier) {
            Label lockLbl = new Label("🔒 " + lockHint);
            lockLbl.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
            infoBox.getChildren().add(lockLbl);
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        String btnText = isMaxed ? "MAXED" : (isLockedTier ? "LOCKED" : ("◈ " + upg.getCostForRank(rank)));
        Button buyBtn = new Button(btnText);
        buyBtn.setDisable(!canBuy);
        buyBtn.setMinWidth(96);
        buyBtn.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-padding: 7 14; "
                + "-fx-background-radius: 8; -fx-border-radius: 8; "
                + "-fx-cursor: " + (canBuy ? "hand" : "default") + "; "
                + "-fx-background-color: " + (isMaxed ? "rgba(158, 206, 106, 0.2)" : (canBuy ? "#7c3aed" : "rgba(30, 41, 59, 0.7)")) + "; "
                + "-fx-text-fill: " + (isMaxed ? "#9ece6a" : (canBuy ? "#ffffff" : (isLockedTier ? "#e0af68" : "#64748b"))) + "; "
                + "-fx-border-color: " + (isMaxed ? "#9ece6a" : (canBuy ? "#c084fc" : "#334155")) + "; -fx-border-width: 1.2;");

        if (canBuy) {
            buyBtn.setOnAction(_ -> {
                if (meta.purchase(upg)) {
                    SoundManager.play(SoundManager.SoundEffect.VICTORY);
                    onRefresh.run();
                }
            });
        }

        row.getChildren().addAll(infoBox, spacer, buyBtn);
        return row;
    }
}
