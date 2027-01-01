package se.william.firstgameturnbasedcard.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import se.william.firstgameturnbasedcard.SoundManager;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;

public class CardDraftScreen extends VBox {

    private static final String FONT_STACK = "'Segoe UI', 'Inter', 'Helvetica Neue', Arial, sans-serif";
    private PlayerClass selectedClass = null;
    private VBox selectedClassBox = null;

    private static final java.util.Random RAND = new java.util.Random();

    public CardDraftScreen(Player player, EncounterLogic encounter, int currentAct, int currentLevel,
                           boolean isStartingDraft, int draftPicksLeft, Runnable onComplete) {
        super(0);
        setAlignment(Pos.CENTER);
        setPadding(new Insets(26));

        Biome biome = (encounter != null)
                ? encounter.getCurrentBiome()
                : Biome.getStandardBiomeForAct(currentAct);
        ActTheme theme = ActTheme.forBiome(biome);

        String bgFile = isStartingDraft ? "bg_title.png" : theme.getBgFileName();
        setStyle(UIUtils.getBackgroundImageStyle("/images/backgrounds/" + bgFile, currentAct)
                + " -fx-font-family: " + FONT_STACK + ";");

        boolean isClassSelectionStep = isStartingDraft && player.getDeck().size() <= 12;

        VBox draftPanel = new VBox(18);
        draftPanel.setAlignment(Pos.CENTER);
        draftPanel.setPadding(new Insets(22, 34, 24, 34));
        draftPanel.setMaxWidth(isClassSelectionStep ? 1160 : 940);
        draftPanel.setStyle(UIUtils.getTranslucentPanelCss("rgba(125, 207, 255, 0.55)", 1.5, 18));
        draftPanel.setEffect(new DropShadow(22, Color.color(0, 0, 0, 0.85)));

        boolean isBoss = (!isStartingDraft && currentLevel % 4 == 0);
        boolean isElite = (!isStartingDraft && encounter != null && encounter.isEliteBattle());

        String headerText = isClassSelectionStep
                ? "Choose Your Starting Archetype (2 Signature Cards)"
                : (isStartingDraft
                ? "Bonus Draft: Choose 1 Starting Card to complete your deck"
                : (isBoss ? "Boss Defeated! Choose a High-Tier Evolution Card:"
                : (isElite ? "Elite Spoils! Claim 1 Elite Card, 1 High-Tier Card, or a Potion:"
                : "Battle Spoils: Choose 1 Card to add to your deck:")));

        Label header = new Label(headerText);
        header.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");
        header.setEffect(new DropShadow(10, Color.BLACK));

        Label subHint = new Label("Click an archetype to select  •  Hover or right-click any card for full details");
        subHint.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #cbd5e1;");
        subHint.setVisible(isClassSelectionStep);
        subHint.setManaged(isClassSelectionStep);

        VBox headerGroup = new VBox(4, header, subHint);
        headerGroup.setAlignment(Pos.CENTER);

        HBox cardsBox = new HBox(isClassSelectionStep ? 20 : 26);
        cardsBox.setAlignment(Pos.CENTER);

        if (isClassSelectionStep) {
            Button startRunBtn = UIUtils.createCosmicButton(
                    "Select an Archetype to Start ➔",
                    "/images/icons/icon_energy.png",
                    "#1e3a8a", "#172554", "#e0af68"
            );
            startRunBtn.setPrefWidth(340);
            startRunBtn.setDisable(true);
            startRunBtn.setOpacity(0.55);

            for (PlayerClass pClass : PlayerClass.offerRandomClasses(3)) {
                VBox classCard = createClassChoiceCard(pClass, box -> {
                    if (selectedClassBox != null && selectedClassBox != box) {
                        resetClassCardStyle(selectedClassBox, selectedClass);
                    }
                    selectedClass = pClass;
                    selectedClassBox = box;
                    applySelectedClassCardStyle(box, pClass);

                    startRunBtn.setText("Start Run as " + pClass.getClassName() + " ➔");
                    startRunBtn.setDisable(false);
                    startRunBtn.setOpacity(1.0);
                });
                cardsBox.getChildren().add(classCard);
            }

            startRunBtn.setOnAction(_ -> {
                if (selectedClass == null) return;
                SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                player.setPlayerClass(selectedClass);
                player.getDeck().applyPlayerClass(selectedClass);
                onComplete.run();
            });

            draftPanel.getChildren().addAll(headerGroup, cardsBox, startRunBtn);
        } else {
            List<CardType> options = new ArrayList<>();
            PlayerClass pClass = player.getPlayerClass();

            if (isStartingDraft) {
                options.addAll(player.getDeck().offerStartingDraft(3, pClass));
            } else if (isElite) {
                // 1. Slumpa 1 av aktens 3 Elite-kort
                List<CardType> elitePool = new ArrayList<>(encounter.getActEliteCards());
                if (!elitePool.isEmpty()) {
                    options.add(elitePool.get(RAND.nextInt(elitePool.size())));
                }
                // 2. Lägg till 1 högtier-kort (samma viktning som efter en Boss)
                List<CardType> highTierPool = player.getDeck().offerWeightedCardReward(3, currentAct, true, pClass);
                for (CardType candidate : highTierPool) {
                    if (!options.contains(candidate)) {
                        options.add(candidate);
                        break;
                    }
                }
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
                cardVisual.setOnMouseClicked(e -> {
                    if (e.getButton() == MouseButton.PRIMARY) {
                        SoundManager.play(SoundManager.SoundEffect.CARD_PICK);
                        player.getDeck().addCard(card);
                        onComplete.run();
                    }
                });
                cardsBox.getChildren().add(cardVisual);
            }

            // 3. För Elite-strider: lägg till 1 slumpmässig förbruknings-potion som tredje alternativ
            if (isElite) {
                ItemType randomPotion = rollRandomConsumablePotion(currentAct);
                cardsBox.getChildren().add(createPotionRewardCard(randomPotion, player, onComplete));
            }

            int skipGold = isElite ? GameBalance.ELITE_DRAFT_SKIP_GOLD : GameBalance.CARD_DRAFT_SKIP_GOLD;
            String skipText = isStartingDraft ? "Skip Bonus Card" : "Skip Card (+" + skipGold + " Gold)";
            Button skipBtn = UIUtils.createStyledButton(skipText, "#565f89");
            skipBtn.setOnAction(_ -> {
                if (!isStartingDraft) {
                    SoundManager.play(SoundManager.SoundEffect.COIN);
                    player.gainCredits(skipGold);
                }
                onComplete.run();
            });

            draftPanel.getChildren().addAll(headerGroup, cardsBox, skipBtn);
        }

        getChildren().add(draftPanel);
    }

    private ItemType rollRandomConsumablePotion(int currentAct) {
        List<ItemType> pool = new ArrayList<>();
        pool.add(currentAct >= 3 ? ItemType.LARGE_HEALINGPOTION : ItemType.MEDIUM_HEALINGPOTION);
        pool.add(currentAct >= 2 ? ItemType.ADRENALINE_VIAL : ItemType.ENERGY_STIM);
        pool.add(ItemType.SMOKE_BOMB);
        pool.add(ItemType.AEGIS_FLASK);
        pool.add(ItemType.IRON_JUICE);
        return pool.get(RAND.nextInt(pool.size()));
    }

    private VBox createPotionRewardCard(ItemType potion, Player player, Runnable onComplete) {
        String accentHex = switch (potion.getCategory()) {
            case POTION -> "#9ece6a";
            case ENERGY -> "#e0af68";
            case DODGE -> "#bb9af7";
            case BLOCK -> "#7aa2f7";
            default -> "#7dcfff";
        };
        String iconPath = switch (potion.getCategory()) {
            case POTION -> "/images/icons/icon_heart.png";
            case ENERGY -> "/images/icons/icon_energy.png";
            case DODGE -> "/images/icons/icon_dodge.png";
            case BLOCK -> "/images/icons/icon_block.png";
            default -> "/images/icons/icon_armor.png";
        };

        VBox card = new VBox(12);
        card.setAlignment(Pos.TOP_CENTER);
        card.setPadding(new Insets(18, 16, 18, 16));
        card.setPrefSize(210, 290);
        card.setMinSize(210, 290);
        card.setMaxSize(210, 290);

        String baseStyle = "-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 36, 0.78), rgba(11, 13, 22, 0.92)); "
                + "-fx-border-color: " + accentHex + "88; -fx-border-width: 1.8; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";
        String hoverStyle = "-fx-background-color: linear-gradient(to bottom, rgba(36, 44, 72, 0.96), rgba(18, 22, 38, 0.99)); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.4; -fx-border-radius: 14; -fx-background-radius: 14; -fx-cursor: hand;";

        card.setStyle(baseStyle);
        card.setEffect(new DropShadow(14, Color.color(0, 0, 0, 0.75)));

        Label tagLbl = new Label("ELITE POTION SUPPLY");
        tagLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: bold; -fx-text-fill: " + accentHex + "; "
                + "-fx-background-color: rgba(13, 15, 24, 0.9); -fx-padding: 3 10; "
                + "-fx-background-radius: 8; -fx-border-color: " + accentHex + "55; -fx-border-radius: 8;");

        StackPane iconCircle = new StackPane();
        iconCircle.setPrefSize(68, 68);
        iconCircle.setMinSize(68, 68);
        iconCircle.setMaxSize(68, 68);
        iconCircle.setStyle("-fx-background-color: #131624; -fx-border-color: " + accentHex + "; "
                + "-fx-border-width: 2.0; -fx-border-radius: 34; -fx-background-radius: 34;");
        javafx.scene.image.ImageView iv = UIUtils.loadImageView(iconPath, 38, 38);
        if (iv != null) {
            iconCircle.getChildren().add(iv);
        }
        Label nameLbl = new Label(potion.getItemName());
        nameLbl.setWrapText(true);
        nameLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        nameLbl.setStyle("-fx-font-size: 15.5px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        Label descLbl = new Label(potion.getDescription());
        descLbl.setWrapText(true);
        descLbl.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        descLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");
        Label hintLbl = new Label("1 use per battle • Added to bag");
        hintLbl.setStyle("-fx-font-size: 10.5px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
        card.getChildren().addAll(tagLbl, iconCircle, nameLbl, descLbl, hintLbl);
        card.setOnMouseEntered(_ -> {
            SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
            card.setStyle(hoverStyle);
            card.setScaleX(1.06);
            card.setScaleY(1.06);
        });
        card.setOnMouseExited(_ -> {
            card.setStyle(baseStyle);
            card.setScaleX(1.0);
            card.setScaleY(1.0);
        });
        card.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                SoundManager.play(SoundManager.SoundEffect.HEAL);
                player.addItem(potion);
                onComplete.run();
            }
        });
        return card;
    }
        private void resetClassCardStyle(VBox box, PlayerClass pClass) {
        String accent = pClass.getAccentColor();
        box.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(18, 22, 36, 0.82), rgba(11, 13, 22, 0.94)); "
                + "-fx-border-color: " + accent + "77; -fx-border-width: 1.8; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;");
        box.setEffect(new DropShadow(14, Color.color(0, 0, 0, 0.75)));
        box.setScaleX(1.0);
        box.setScaleY(1.0);
        box.setTranslateY(0);
    }

    private void applySelectedClassCardStyle(VBox box, PlayerClass pClass) {
        String accent = pClass.getAccentColor();
        box.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(36, 44, 72, 0.96), rgba(18, 22, 38, 0.99)); "
                + "-fx-border-color: #fde047; -fx-border-width: 2.8; "
                + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;");
        DropShadow selectedGlow = new DropShadow(24, Color.web(accent, 0.75));
        selectedGlow.setSpread(0.22);
        box.setEffect(selectedGlow);
        box.setScaleX(1.03);
        box.setScaleY(1.03);
        box.setTranslateY(-4);
    }

    private VBox createClassChoiceCard(PlayerClass pClass, java.util.function.Consumer<VBox> onSelectCard) {
        String accent = pClass.getAccentColor();

        VBox box = new VBox(8);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(14, 14, 14, 14));
        box.setPrefWidth(365);
        box.setMaxWidth(365);
        resetClassCardStyle(box, pClass);

        Label subtitleLbl = new Label(pClass.getSubtitle().toUpperCase());
        subtitleLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 10.5px; -fx-font-weight: bold; "
                + "-fx-text-fill: " + accent + "; -fx-background-color: rgba(13, 15, 24, 0.9); "
                + "-fx-padding: 3 10; -fx-background-radius: 8; -fx-border-color: " + accent + "55; -fx-border-radius: 8;");

        Label nameLbl = new Label(pClass.getClassName());
        nameLbl.setStyle("-fx-font-family: " + FONT_STACK + "; -fx-font-size: 19px; -fx-font-weight: bold; -fx-text-fill: #f8fafc;");
        nameLbl.setEffect(new DropShadow(6, Color.BLACK));

        VBox perksBox = buildClassPerksBox(pClass, accent);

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
        javafx.scene.image.Image hoverImg = (impactImg != null && impactImg != idleImg) ? impactImg : attackImg;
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
// Interaktiva startkort: hover förstorar + högerklick öppnar CardDetailPopup
        HBox miniCardsRow = new HBox(12);
        miniCardsRow.setAlignment(Pos.CENTER);
        for (CardType card : pClass.getStartingClassCards()) {
            CardView cv = new CardView(card, true);
            double baseScale = 0.82;
            cv.setScaleX(baseScale);
            cv.setScaleY(baseScale);

            StackPane slot = new StackPane(cv);
            slot.setPrefSize(114, 154);
            slot.setMinSize(114, 154);
            slot.setMaxSize(114, 154);

            slot.setOnMouseEntered(_ -> {
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                slot.setViewOrder(-10);
                cv.setScaleX(1.06);
                cv.setScaleY(1.06);
            });
            slot.setOnMouseExited(_ -> {
                slot.setViewOrder(0);
                cv.setScaleX(baseScale);
                cv.setScaleY(baseScale);
            });

            miniCardsRow.getChildren().add(slot);
        }
        box.getChildren().addAll(subtitleLbl, nameLbl, perksBox, creatureShowcase, miniCardsRow);
        box.setOnMouseEntered(_ -> {
            if (selectedClass != pClass) {
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                box.setStyle("-fx-background-color: linear-gradient(to bottom, rgba(30, 36, 60, 0.92), rgba(16, 19, 32, 0.97)); "
                        + "-fx-border-color: " + accent + "; -fx-border-width: 2.2; "
                        + "-fx-border-radius: 16; -fx-background-radius: 16; -fx-cursor: hand;");
                box.setScaleX(1.02);
                box.setScaleY(1.02);
                box.setTranslateY(-2);
            }
            creatureShowcase.setStyle(showcaseHover);
            if (hoverImg != null) {
                creatureView.setImage(hoverImg);
                creatureView.setScaleX(1.06);
                creatureView.setScaleY(1.06);
                creatureView.setTranslateX(4);
            }
        });
        box.setOnMouseExited(_ -> {
            if (selectedClass != pClass) {
                resetClassCardStyle(box, pClass);
            }
            creatureShowcase.setStyle(showcaseBase);
            if (idleImg != null) {
                creatureView.setImage(idleImg);
                creatureView.setScaleX(1.0);
                creatureView.setScaleY(1.0);
                creatureView.setTranslateX(0);
            }
        });
        box.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                SoundManager.play(SoundManager.SoundEffect.CARD_HOVER);
                onSelectCard.accept(box);
            }
        });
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
                    {"Shield Charge:", "Convert Block into massive Crit chance.", "#ff9e64"},
                    {"Shifting Armor:", "Gain permanent Armor first, then scaling Crit.", "#7dcfff"},
                    {"Shield Bash:", "Sacrifice half your Block to crush enemy Armor.", "#c084fc"}
            };
            case PHANTOM_DANCER -> new String[][]{
                    {"Preparation:", "Moderate damage with heavy Weaken once per fight.", "#e09f5a"},
                    {"Wind Charges:", "Attacks build Wind charges to empower Wind Strike.", "#38bdf8"},
                    {"Agile Crit:", "Dodge cards grant bonus Crit; stack Dodge to scale Weaken.", "#fde047"}
            };
            case VENOMANCER -> new String[][]{
                    {"Toxic Splash:", "Spread Poison to all enemies on attack once per fight.", "#9ece6a"},
                    {"Toxic Siphon:", "Convert active enemy Poison into Block at turn end.", "#7aa2f7"},
                    {"Venom Charges:", "Boosts Crit & adds 1 Poison on hit (2 on Crit).", "#bef264"}
            };
        };
        for (String[] item : lines) {
            Text prefix = new Text("• " + item[0] + " ");
            prefix.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-fill: " + item[2] + ";");
            Text desc = new Text(item[1]);
            desc.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-fill: #f8fafc;");
            TextFlow flow = new TextFlow(prefix, desc);
            flow.setLineSpacing(2.0);
            perksBox.getChildren().add(flow);
        }
        return perksBox;
    }
}