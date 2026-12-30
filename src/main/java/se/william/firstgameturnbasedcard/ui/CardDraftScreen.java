package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.TextAlignment;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.CardType;
import se.william.firstgameturnbasedcard.model.EncounterLogic;
import se.william.firstgameturnbasedcard.model.GameBalance;
import se.william.firstgameturnbasedcard.model.Player;
import se.william.firstgameturnbasedcard.model.PlayerClass;

import java.util.ArrayList;
import java.util.List;

public class CardDraftScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";

    public CardDraftScreen(Player player, EncounterLogic encounter, int currentAct, int currentLevel,
                           boolean isStartingDraft, int draftPicksLeft, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(30));

        Biome biome = (encounter != null)
                ? encounter.getCurrentBiome()
                : Biome.getStandardBiomeForAct(currentAct);
        ActTheme theme = ActTheme.forBiome(biome);

        String bgFile = isStartingDraft ? "bg_title.png" : theme.getBgFileName();
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/" + bgFile, currentAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        // Om vi är i startdraften och spelaren ännu inte valt sin klass (basleken har <= 12 kort)
        boolean isClassSelectionStep = isStartingDraft
                && player.getDeck().size() <= 12;

        VBox draftPanel = new VBox(22);
        draftPanel.setAlignment(Pos.CENTER);
        draftPanel.setPadding(new Insets(26, 36, 30, 36));
        draftPanel.setMaxWidth(isClassSelectionStep ? 1160 : 880);
        draftPanel.setStyle(UIUtils.getTranslucentPanelCss("rgba(125, 207, 255, 0.55)", 1.5, 18));
        draftPanel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.85)));

        boolean isBoss = (!isStartingDraft && currentLevel % 4 == 0);
        boolean isElite = (!isStartingDraft && encounter != null && encounter.isEliteBattle());

        String headerText = isClassSelectionStep
                ? "Choose Your Starting Archetype (2 Signature Cards)"
                : (isStartingDraft
                ? "Bonus Draft: Choose 1 Starting Card to complete your deck"
                : (isBoss ? "Boss Defeated! Choose a High-Tier Evolution Card:"
                : (isElite ? "Elite Spoils! Claim the Elite Card or evolve your deck:"
                : "Battle Spoils: Choose 1 Card to add to your deck:")));

        Label header = new Label(headerText);
        header.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        HBox cardsBox = new HBox(isClassSelectionStep ? 20 : 26);
        cardsBox.setAlignment(Pos.CENTER);

        if (isClassSelectionStep) {
            for (PlayerClass pClass : PlayerClass.offerRandomClasses(3)) {
                VBox classCard = createClassChoiceCard(pClass, () -> {
                    SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                    player.setPlayerClass(pClass);
                    player.getDeck().applyPlayerClass(pClass);
                    onComplete.run();
                });
                cardsBox.getChildren().add(classCard);
            }
        } else {
            List<CardType> options = new ArrayList<>();
            PlayerClass pClass = player.getPlayerClass();
            if (isStartingDraft) {
                options.addAll(player.getDeck().offerStartingDraft(3, pClass));
            } else if (isElite) {
                options.addAll(encounter.getActEliteCards());
            } else {
                options.addAll(player.getDeck().offerWeightedCardReward(3, currentAct, isBoss, pClass));
            }

            if (options.isEmpty()) {
                options.addAll(player.getDeck().offerStartingDraft(3, pClass));
            }

            for (CardType card : options) {
                CardView cardVisual = new CardView(card, true);
                cardVisual.setOnMouseEntered(_ -> {
                    SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                    cardVisual.setScaleX(1.06);
                    cardVisual.setScaleY(1.06);
                });
                cardVisual.setOnMouseExited(_ -> {
                    cardVisual.setScaleX(1.0);
                    cardVisual.setScaleY(1.0);
                });
                cardVisual.setOnMouseClicked(_ -> {
                    SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                    player.getDeck().addCard(card);
                    onComplete.run();
                });
                cardsBox.getChildren().add(cardVisual);
            }
        }

        int skipGold = GameBalance.CARD_DRAFT_SKIP_GOLD;
        String skipText = isClassSelectionStep
                ? "Skip Archetype (Random Basic Start)"
                : (isStartingDraft ? "Skip Bonus Card" : "Skip Card (+" + skipGold + " Gold)");

        Button skipBtn = UIUtils.createStyledButton(skipText, "#565f89");
        skipBtn.setOnAction(_ -> {
            if (!isStartingDraft) {
                SoundManager.play(SoundManager.SoundEffect.COIN);
                player.gainCredits(skipGold);
            }
            onComplete.run();
        });

        draftPanel.getChildren().addAll(header, cardsBox, skipBtn);
        getChildren().add(draftPanel);
    }

    private VBox createClassChoiceCard(PlayerClass pClass, Runnable onSelect) {
        String accent = pClass.getAccentColor();

        VBox box = new VBox(8);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(14, 14, 14, 14));
        box.setPrefWidth(365);
        box.setMaxWidth(365);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 36, 0.82), rgba(11, 13, 22, 0.94)); "
                + "-fx-border-color: " + accent + "77; -fx-border-width: 1.8; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;";

        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(36, 42, 68, 0.96), rgba(18, 21, 36, 0.99)); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.4; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;";

        DropShadow baseShadow = new DropShadow(14, Color.color(0, 0, 0, 0.75));
        DropShadow hoverShadow = new DropShadow(22, Color.web(accent, 0.65));
        hoverShadow.setSpread(0.18);

        box.setStyle(baseStyle);
        box.setEffect(baseShadow);

        Label subtitleLbl = new Label(pClass.getSubtitle().toUpperCase());
        subtitleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + accent + "; -fx-background-color: rgba(13, 15, 24, 0.9); "
                + "-fx-padding: 3 10; -fx-background-radius: 8; -fx-border-color: " + accent + "55; -fx-border-radius: 8;");

        Label nameLbl = new Label(pClass.getClassName());
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        nameLbl.setEffect(new DropShadow(6, Color.BLACK));

        // Tydlig punktlista för klassens aktiva ability & passiva bonusar
        VBox perksBox = buildClassPerksBox(pClass, accent);

        // Visningsruta för klassens evolutionsform (IDLE -> IMPACT/ATTACK vid hover)
        StackPane creatureShowcase = new StackPane();
        creatureShowcase.setPrefSize(325, 114);
        creatureShowcase.setMaxSize(325, 114);
        creatureShowcase.setMouseTransparent(true);

        String showcaseBase = "-fx-background-color: radial-gradient(center 50% 60%, radius 75%, " + accent + "28, rgba(10, 13, 22, 0.88)); "
                + "-fx-border-color: " + accent + "55; -fx-border-width: 1.4; "
                + "-fx-border-radius: 12; -fx-background-radius: 12;";
        String showcaseHover = "-fx-background-color: radial-gradient(center 50% 60%, radius 85%, " + accent + "55, rgba(16, 20, 34, 0.95)); "
                + "-fx-border-color: #fde047aa; -fx-border-width: 1.6; "
                + "-fx-border-radius: 12; -fx-background-radius: 12;";
        creatureShowcase.setStyle(showcaseBase);

        javafx.scene.image.Image idleImg = SpriteLoader.loadHeroPoseImage(pClass, 1, SpriteLoader.HeroPose.IDLE);
        javafx.scene.image.Image impactImg = SpriteLoader.loadHeroPoseImage(pClass, 1, SpriteLoader.HeroPose.IMPACT);
        javafx.scene.image.Image attackImg = SpriteLoader.loadHeroPoseImage(pClass, 1, SpriteLoader.HeroPose.ATTACK);

        javafx.scene.image.Image hoverImg = (impactImg != null && impactImg != idleImg)
                ? impactImg
                : attackImg;

        javafx.scene.image.ImageView creatureView = new javafx.scene.image.ImageView();
        if (idleImg != null) {
            creatureView.setImage(idleImg);
            creatureView.setPreserveRatio(true);
            creatureView.setFitHeight(102);
            creatureView.setFitWidth(295);
            creatureView.setSmooth(true);
            creatureView.setEffect(new DropShadow(12, Color.color(0, 0, 0, 0.85)));
            creatureShowcase.getChildren().add(creatureView);
        }

        // Förhandsvisning av de 2 startkorten sida vid sida direkt under bilden
        HBox miniCardsRow = new HBox(10);
        miniCardsRow.setAlignment(Pos.CENTER);
        miniCardsRow.setMouseTransparent(true);

        for (CardType card : pClass.getStartingClassCards()) {
            CardView cv = new CardView(card, true);
            double scale = 0.64;
            cv.setScaleX(scale);
            cv.setScaleY(scale);

            StackPane slot = new StackPane(cv);
            slot.setPrefSize(134, 186);
            slot.setMinSize(134, 186);
            slot.setMaxSize(134, 186);
            miniCardsRow.getChildren().add(slot);
        }

        box.getChildren().addAll(subtitleLbl, nameLbl, perksBox, creatureShowcase, miniCardsRow);

        box.setOnMouseEntered(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            box.setStyle(hoverStyle);
            box.setEffect(hoverShadow);
            box.setScaleX(1.03);
            box.setScaleY(1.03);
            box.setTranslateY(-3);

            creatureShowcase.setStyle(showcaseHover);
            if (hoverImg != null) {
                creatureView.setImage(hoverImg);
                creatureView.setScaleX(1.06);
                creatureView.setScaleY(1.06);
                creatureView.setTranslateX(4);
            }
        });
        box.setOnMouseExited(_ -> {
            box.setStyle(baseStyle);
            box.setEffect(baseShadow);
            box.setScaleX(1.0);
            box.setScaleY(1.0);
            box.setTranslateY(0);

            creatureShowcase.setStyle(showcaseBase);
            if (idleImg != null) {
                creatureView.setImage(idleImg);
                creatureView.setScaleX(1.0);
                creatureView.setScaleY(1.0);
                creatureView.setTranslateX(0);
            }
        });
        box.setOnMouseClicked(_ -> onSelect.run());

        return box;
    }

    private VBox buildClassPerksBox(PlayerClass pClass, String accent) {
        VBox perksBox = new VBox(5);
        perksBox.setAlignment(Pos.CENTER_LEFT);
        perksBox.setPadding(new Insets(8, 10, 8, 10));
        perksBox.setMinHeight(94);
        perksBox.setStyle("-fx-background-color: rgba(12, 15, 25, 0.78); "
                + "-fx-border-color: " + accent + "44; -fx-border-width: 1.1; "
                + "-fx-border-radius: 10; -fx-background-radius: 10;");

        String[][] lines = switch (pClass) {
            case IRON_VANGUARD -> new String[][]{
                    {"Shield Charge (1x/t):", "Spend 3–5 Block (8/12/16 Blk) for +20% to +40% Crit."},
                    {"Shifting Armor (⇄):", "+1/+2 battle Armor once, then Block + battle Crit."},
                    {"Shield Bash:", "Spends 50% Block for heavy dmg & Armor Shred."}
            };
            case PHANTOM_DANCER -> new String[][]{
                    {"Preparation (1x/fight):", "Deal " + GameBalance.WIND_STRIKE_T1_BASE_DMG + " dmg & max Weaken without spending Dodge."},
                    {"Wind Cushion:", "+2 Start Block while Dodge < 25% (+1 under 33%)."},
                    {"Wind Charges (max 6):", "Attacks build charges (+1 Blk/3) for Wind Strike."}
            };
            case VENOMANCER -> new String[][]{
                    {"Toxic Splash (1x/fight):", "Attacks spread Energy + Venom Charges as Poison to all foes."},
                    {"Toxic Siphon:", "Gain up to +" + GameBalance.VENOMANCER_TOXIC_SIPHON_MAX_BLOCK + " Block at turn end from board Poison."},
                    {"Venom Charges:", "+1 Poison & +1% Crit/charge (2x Poison on Crit!)."}
            };
        };

        for (String[] pair : lines) {
            javafx.scene.text.Text dot = new javafx.scene.text.Text("• ");
            dot.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-fill: " + accent + ";");

            javafx.scene.text.Text boldLead = new javafx.scene.text.Text(pair[0] + " ");
            boldLead.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-fill: #ffffff;");

            javafx.scene.text.Text rest = new javafx.scene.text.Text(pair[1]);
            rest.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 12px; -fx-fill: #cbd5e1;");

            javafx.scene.text.TextFlow flow = new javafx.scene.text.TextFlow(dot, boldLead, rest);
            flow.setLineSpacing(1.5);
            perksBox.getChildren().add(flow);
        }
        return perksBox;
    }

}
