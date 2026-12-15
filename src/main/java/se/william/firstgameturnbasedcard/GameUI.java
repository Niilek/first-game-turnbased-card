package se.william.firstgameturnbasedcard;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import se.william.firstgameturnbasedcard.model.*;

import java.util.ArrayList;
import java.util.List;

public class GameUI extends BorderPane {

    private Player player;
    private EncounterLogic encounter;
    private Enemy selectedTarget;
    private TextArea combatLog;
    private int draftPicksLeft = 3;

    public GameUI() {
        setStyle("-fx-background-color: #1a1b26; -fx-font-family: 'Segoe UI', sans-serif;");
        showStartScreen();
    }

    // ==================== 1. STARTSKÄRM ====================
    private void showStartScreen() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40));

        Label title = new Label("TURN-BASED CARD ROGUELIKE");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");

        Label subtitle = new Label("Enter your hero's name to begin:");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        TextField nameField = new TextField("Traveler");
        nameField.setMaxWidth(260);
        nameField.setStyle("-fx-font-size: 16px; -fx-background-color: #24283b; -fx-text-fill: white; -fx-padding: 10;");

        Button startBtn = createStyledButton("Start Adventure", "#9ece6a");
        startBtn.setOnAction(e -> {
            String name = nameField.getText().trim().isEmpty() ? "Traveler" : nameField.getText().trim();
            player = new Player(name);
            encounter = new EncounterLogic();
            draftPicksLeft = 3;
            showCardDraftScreen(true);
        });

        box.getChildren().addAll(title, subtitle, nameField, startBtn);
        setCenter(box);
        setTop(null);
        setBottom(null);
        setRight(null);
    }

    // ==================== 2. KORT-DRAFT / BELÖNING ====================
    private void showCardDraftScreen(boolean isStartingDraft) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(30));

        String headerText = isStartingDraft
                ? "Starting Draft: Choose a card (" + draftPicksLeft + " picks remaining)"
                : "Level " + encounter.getLevel() + " Milestone! Choose a reward card:";

        Label header = new Label(headerText);
        header.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        HBox cardsBox = new HBox(20);
        cardsBox.setAlignment(Pos.CENTER);

        List<CardType> options = player.getDeck().offerCardReward(3, CardType.CardTier.TIER_1);
        for (CardType card : options) {
            VBox cardVisual = createCardNode(card, false);
            cardVisual.setOnMouseClicked(e -> {
                player.getDeck().addCard(card);
                if (isStartingDraft) {
                    draftPicksLeft--;
                    if (draftPicksLeft > 0) {
                        showCardDraftScreen(true);
                    } else {
                        startNextBattle();
                    }
                } else {
                    showPathChoiceScreen();
                }
            });
            cardsBox.getChildren().add(cardVisual);
        }

        Button skipBtn = createStyledButton("Skip Reward", "#565f89");
        skipBtn.setOnAction(e -> {
            if (isStartingDraft) {
                draftPicksLeft--;
                if (draftPicksLeft > 0) {
                    showCardDraftScreen(true);
                } else {
                    startNextBattle();
                }
            } else {
                showPathChoiceScreen();
            }
        });

        layout.getChildren().addAll(header, cardsBox, skipBtn);
        setCenter(layout);
        setTop(createTopStatusBar());
        setBottom(null);
        setRight(null);
    }

    // ==================== 3. STRIDSSKÄRM ====================
    private void startNextBattle() {
        encounter.prepareNextBattle(player);
        player.startNewTurn();
        selectedTarget = getFirstLivingEnemy();

        combatLog = new TextArea();
        combatLog.setEditable(false);
        combatLog.setWrapText(true);
        combatLog.setPrefWidth(280);
        combatLog.setStyle("-fx-control-inner-background: #16161e; -fx-text-fill: #a9b1d6; -fx-font-size: 13px;");
        log("--- Level " + encounter.getLevel() + " Battle Started! ---");

        refreshCombatScreen();
    }

    private void refreshCombatScreen() {
        if (!player.isAlive()) {
            showGameOverScreen();
            return;
        }
        if (!encounter.hasAliveEnemies()) {
            handleBattleVictory();
            return;
        }

        if (selectedTarget == null || !selectedTarget.isAlive()) {
            selectedTarget = getFirstLivingEnemy();
        }

        setTop(createTopStatusBar());
        setRight(combatLog);

        // Mitten: Fiender
        HBox enemyBox = new HBox(25);
        enemyBox.setAlignment(Pos.CENTER);
        enemyBox.setPadding(new Insets(30));

        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive()) {
                enemyBox.getChildren().add(createEnemyNode(enemy));
            }
        }
        setCenter(enemyBox);

        // Botten: Hand + Kontroller
        VBox bottomArea = new VBox(15);
        bottomArea.setAlignment(Pos.CENTER);
        bottomArea.setPadding(new Insets(15));
        bottomArea.setStyle("-fx-background-color: #24283b;");

        HBox handBox = new HBox(12);
        handBox.setAlignment(Pos.CENTER);
        List<CardType> hand = player.getHand();
        for (int i = 0; i < hand.size(); i++) {
            final int index = i;
            CardType card = hand.get(i);
            VBox cardNode = createCardNode(card, true);
            cardNode.setOnMouseClicked(e -> handlePlayCard(index));
            handBox.getChildren().add(cardNode);
        }

        HBox actionButtons = new HBox(15);
        actionButtons.setAlignment(Pos.CENTER);

        Button endTurnBtn = createStyledButton("End Turn", "#f7768e");
        endTurnBtn.setOnAction(e -> handleEndTurn());

        Button inventoryBtn = createStyledButton("Inventory (" + player.getInventory().size() + ")", "#7dcfff");
        inventoryBtn.setOnAction(e -> openInventoryDialog());

        actionButtons.getChildren().addAll(endTurnBtn, inventoryBtn);

        if (player.isHasDodgeBoost() && !player.isUsedDodgeBoost()) {
            Button dodgeBoostBtn = createStyledButton("Activate Dodge Boost!", "#bb9af7");
            dodgeBoostBtn.setOnAction(e -> {
                player.activateDodgeBoost();
                player.dodgeDoubleUsed();
                log("Dodge Boost activated! Effective dodge: " + player.getEffectiveDodge() + "%");
                refreshCombatScreen();
            });
            actionButtons.getChildren().add(dodgeBoostBtn);
        }

        bottomArea.getChildren().addAll(handBox, actionButtons);
        setBottom(bottomArea);
    }

    private void handlePlayCard(int handIndex) {
        CardType card = player.getHand().get(handIndex);
        if (!player.canAfford(card)) {
            log("Not enough energy for " + card.getCardName() + "!");
            return;
        }
        if (card.requiresTarget() && (selectedTarget == null || !selectedTarget.isAlive())) {
            log("Select a living enemy target first!");
            return;
        }

        if (player.playCard(handIndex, selectedTarget)) {
            log("Played " + card.getCardName() + (card.requiresTarget() && selectedTarget != null ? " on " + selectedTarget.getEnemyName() : ""));
            refreshCombatScreen();
        }
    }

    private void handleEndTurn() {
        log("--- Enemies' Turn ---");
        int totalDamage = 0;
        for (Enemy enemy : encounter.getEnemies()) {
            if (enemy.isAlive() && enemy.getPoison() > 0) {
                int poisonDmg = enemy.triggerPoison();
                log(enemy.getEnemyName() + " takes " + poisonDmg + " poison damage!");
            }
            if (enemy.isAlive()) {
                int dmgTaken = player.takeDamage(enemy.getAttackDamage());
                if (dmgTaken == -1) {
                    log("You dodged " + enemy.getEnemyName() + "'s attack!");
                } else {
                    log(enemy.getEnemyName() + " attacks for " + enemy.getAttackDamage() + " (" + dmgTaken + " HP lost)");
                    totalDamage += dmgTaken;
                }
            }
        }
        if (totalDamage > 0) {
            log("Total HP lost this turn: " + totalDamage);
        }

        if (player.isAlive() && encounter.hasAliveEnemies()) {
            player.startNewTurn();
            log("--- Your Turn ---");
        }
        refreshCombatScreen();
    }

    private void handleBattleVictory() {
        int earnedCredits = encounter.getBattleCreditReward();
        int gainedDodge = player.gainDodge(5);
        player.gainCredits(earnedCredits);
        player.prepareBattleFlags();

        if (player.getCurrentDodge() >= 15) {
            showDodgeCashInScreen(earnedCredits, gainedDodge);
        } else if (encounter.getLevel() % 3 == 0) {
            showCardDraftScreen(false);
        } else {
            showPathChoiceScreen();
        }
    }

    // ==================== 4. MELLAN-STRIDER (DODGE, VÄGVAL, BUTIK) ====================
    private void showDodgeCashInScreen(int earnedCredits, int gainedDodge) {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        Label title = new Label("Victory! +" + earnedCredits + " Credits, +" + gainedDodge + "% Dodge");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Label sub = new Label("Your Dodge is at " + player.getCurrentDodge() + "%. Cash in for a permanent upgrade?");
        sub.setStyle("-fx-font-size: 16px; -fx-text-fill: #c0caf5;");

        box.getChildren().addAll(title, sub);

        Runnable nextStep = () -> {
            if (encounter.getLevel() % 3 == 0) {
                showCardDraftScreen(false);
            } else {
                showPathChoiceScreen();
            }
        };

        int dodge = player.getCurrentDodge();
        if (dodge >= 15 && player.getBaseDodge() < 15) {
            Button b1 = createStyledButton("Spend 15% Dodge -> +5% Base Dodge (Current: " + player.getBaseDodge() + "%)", "#7aa2f7");
            b1.setOnAction(e -> { player.cashInDodge(15); player.increaseBaseDodge(5); nextStep.run(); });
            box.getChildren().add(b1);
        }
        if (dodge >= 20) {
            Button b2 = createStyledButton("Spend 20% Dodge -> +5% Max Dodge Cap (Current: " + player.getMaxDodge() + "%)", "#7aa2f7");
            b2.setOnAction(e -> { player.cashInDodge(20); player.increaseMaxDodge(5); nextStep.run(); });
            box.getChildren().add(b2);
        }
        if (dodge >= 25 && !player.isHasDodgeBoost()) {
            Button b3 = createStyledButton("Spend 25% Dodge -> Unlock Dodge Boost Ability", "#bb9af7");
            b3.setOnAction(e -> { player.cashInDodge(25); player.learnDodgeBoost(); nextStep.run(); });
            box.getChildren().add(b3);
        }

        Button keepBtn = createStyledButton("Keep Dodge & Continue", "#565f89");
        keepBtn.setOnAction(e -> nextStep.run());
        box.getChildren().add(keepBtn);

        setTop(createTopStatusBar());
        setCenter(box);
        setBottom(null);
        setRight(null);
    }

    private void showPathChoiceScreen() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        Label title = new Label("Sector Cleared! Choose Your Next Path");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #7aa2f7;");

        Button onwardBtn = createStyledButton("1. Press Onward (Next Battle)", "#f7768e");
        onwardBtn.setOnAction(e -> {
            encounter.lvlIncrease();
            startNextBattle();
        });

        Button restBtn = createStyledButton("2. Rest at Outpost (Heal 10 HP & Optional Card Burn)", "#9ece6a");
        restBtn.setOnAction(e -> {
            player.restoreHealth(10);
            showRestScreen();
        });

        Button shopBtn = createStyledButton("3. Visit the Merchant (Shop)", "#e0af68");
        shopBtn.setOnAction(e -> showShopScreen());

        box.getChildren().addAll(title, onwardBtn, restBtn, shopBtn);
        setTop(createTopStatusBar());
        setCenter(box);
        setBottom(null);
        setRight(null);
    }

    private void showRestScreen() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(30));

        Label title = new Label("You rested and recovered up to 10 HP!");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #9ece6a;");

        Button burnBtn = createStyledButton("Burn a Card from Deck (10 Credits)", "#e0af68");
        burnBtn.setDisable(player.getCredits() < 10);
        burnBtn.setOnAction(e -> openRemoveCardDialog(10, () -> {
            encounter.lvlIncrease();
            startNextBattle();
        }));

        Button continueBtn = createStyledButton("Continue to Next Battle", "#7aa2f7");
        continueBtn.setOnAction(e -> {
            encounter.lvlIncrease();
            startNextBattle();
        });

        box.getChildren().addAll(title, burnBtn, continueBtn);
        setTop(createTopStatusBar());
        setCenter(box);
    }

    private void showShopScreen() {
        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));

        Label title = new Label("Merchant's Shop (Credits: " + player.getCredits() + ")");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        FlowPane itemsPane = new FlowPane(12, 12);
        itemsPane.setAlignment(Pos.CENTER);
        itemsPane.setMaxWidth(750);

        for (ItemType item : ItemType.values()) {
            if (player.hasUniqueItem(item)) continue;
            Button itemBtn = createStyledButton(
                    item.getItemName() + " (" + item.getItemCost() + "c)\n+" + item.getEffectPower() + " " + item.getCategory(),
                    "#24283b"
            );
            itemBtn.setStyle(itemBtn.getStyle() + "-fx-border-color: #e0af68; -fx-text-fill: white;");
            itemBtn.setDisable(player.getCredits() < item.getItemCost());
            itemBtn.setOnAction(e -> {
                if (player.spendCredits(item.getItemCost())) {
                    if (item.isUnique()) {
                        player.addUniqueItem(item);
                    } else {
                        player.addItem(item);
                    }
                    showShopScreen();
                }
            });
            itemsPane.getChildren().add(itemBtn);
        }

        Button burnBtn = createStyledButton("Burn a Card from Deck (15 Credits)", "#f7768e");
        burnBtn.setDisable(player.getCredits() < 15);
        burnBtn.setOnAction(e -> openRemoveCardDialog(15, this::showShopScreen));

        Button leaveBtn = createStyledButton("Leave Shop -> Next Battle", "#9ece6a");
        leaveBtn.setOnAction(e -> {
            encounter.lvlIncrease();
            startNextBattle();
        });

        box.getChildren().addAll(title, itemsPane, burnBtn, leaveBtn);
        setTop(createTopStatusBar());
        setCenter(box);
    }

    private void showGameOverScreen() {
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);

        Label title = new Label("YOU DIED!");
        title.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");

        Label stats = new Label("Hero: " + player.getPlayerName() + " | Level Reached: " + encounter.getLevel());
        stats.setStyle("-fx-font-size: 18px; -fx-text-fill: #c0caf5;");

        Button restartBtn = createStyledButton("Play Again", "#9ece6a");
        restartBtn.setOnAction(e -> showStartScreen());

        box.getChildren().addAll(title, stats, restartBtn);
        setCenter(box);
        setBottom(null);
        setRight(null);
    }

    // ==================== HJÄLPMETODER FÖR VISUELLA ELEMENT ====================
    private HBox createTopStatusBar() {
        HBox bar = new HBox(20);
        bar.setAlignment(Pos.CENTER);
        bar.setPadding(new Insets(12));
        bar.setStyle("-fx-background-color: #16161e; -fx-border-color: #414868; -fx-border-width: 0 0 2 0;");

        bar.getChildren().addAll(
                createStatLabel("Hero: " + player.getPlayerName(), "#c0caf5"),
                createStatLabel("Level: " + encounter.getLevel(), "#bb9af7"),
                createStatLabel("HP: " + player.getHp() + "/" + player.getMaxHealth(), "#f7768e"),
                createStatLabel("Energy: " + player.getEnergy() + "/" + player.getBaseEnergy(), "#e0af68"),
                createStatLabel("Block: " + player.getBlock(), "#7aa2f7"),
                createStatLabel("Armor: " + player.getArmor(), "#7dcfff"),
                createStatLabel("Dodge: " + player.getEffectiveDodge() + "%", "#9ece6a"),
                createStatLabel("Credits: " + player.getCredits(), "#e0af68")
        );
        return bar;
    }

    private VBox createEnemyNode(Enemy enemy) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(15));
        box.setPrefWidth(170);

        boolean isSelected = (enemy == selectedTarget);
        String borderColor = isSelected ? "#f7768e" : "#414868";
        box.setStyle("-fx-background-color: #24283b; -fx-border-color: " + borderColor + "; -fx-border-width: 3; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand;");

        Label name = new Label(enemy.getEnemyName());
        name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label hp = new Label("HP: " + enemy.getHp());
        hp.setStyle("-fx-font-size: 16px; -fx-text-fill: #9ece6a; -fx-font-weight: bold;");

        Label dmg = new Label("Attack: " + enemy.getAttackDamage());
        dmg.setStyle("-fx-font-size: 14px; -fx-text-fill: #f7768e;");

        box.getChildren().addAll(name, hp, dmg);

        if (enemy.getPoison() > 0) {
            Label poison = new Label("Poison: " + enemy.getPoison());
            poison.setStyle("-fx-font-size: 14px; -fx-text-fill: #7dcfff;");
            box.getChildren().add(poison);
        }
        if (isSelected) {
            Label targetTag = new Label("[ TARGET ]");
            targetTag.setStyle("-fx-font-size: 12px; -fx-text-fill: #f7768e; -fx-font-weight: bold;");
            box.getChildren().add(targetTag);
        }

        box.setOnMouseClicked(e -> {
            selectedTarget = enemy;
            refreshCombatScreen();
        });
        return box;
    }

    private VBox createCardNode(CardType card, boolean checkEnergy) {
        VBox box = new VBox(8);
        box.setAlignment(Pos.TOP_CENTER);
        box.setPadding(new Insets(12));
        box.setPrefSize(150, 195);

        String catColor = switch (card.getCategory()) {
            case ATTACK -> "#f7768e";
            case BLOCK -> "#7aa2f7";
            case COMBO -> "#bb9af7";
            case POISON -> "#7dcfff";
            case UTILITY, UTILITY_TARGET -> "#9ece6a";
        };

        boolean affordable = !checkEnergy || player.canAfford(card);
        String opacity = affordable ? "1.0" : "0.45";

        box.setStyle("-fx-background-color: #1f2335; -fx-border-color: " + catColor + "; -fx-border-width: 2; -fx-border-radius: 8; -fx-background-radius: 8; -fx-cursor: hand; -fx-opacity: " + opacity + ";");

        Label cost = new Label("Cost: " + card.getEnergyCost());
        cost.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #e0af68;");

        Label name = new Label(card.getCardName());
        name.setWrapText(true);
        name.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + catColor + ";");

        Label stats = new Label();
        stats.setWrapText(true);
        stats.setStyle("-fx-font-size: 13px; -fx-text-fill: #c0caf5;");

        if (card.getCategory() == CardType.CardCategory.POISON) {
            stats.setText("Poison: " + card.getDamage() + (card.getBlock() > 0 ? "\nBlock: " + card.getBlock() : ""));
        } else if (!card.getDescription().isEmpty()) {
            stats.setText(card.getDescription());
        } else {
            String s = "";
            if (card.getDamage() > 0) s += "Damage: " + card.getDamage() + "\n";
            if (card.getBlock() > 0) s += "Block: " + card.getBlock();
            stats.setText(s.trim());
        }

        box.getChildren().addAll(cost, name, stats);
        return box;
    }

    private void openInventoryDialog() {
        if (player.getInventory().isEmpty()) {
            log("Inventory is empty!");
            return;
        }
        ChoiceDialog<ItemType> dialog = new ChoiceDialog<>(player.getInventory().get(0), player.getInventory());
        dialog.setTitle("Inventory");
        dialog.setHeaderText("Choose an item to use:");
        dialog.showAndWait().ifPresent(item -> {
            player.useItem(item);
            log("Used " + item.getItemName() + "!");
            refreshCombatScreen();
        });
    }

    private void openRemoveCardDialog(int cost, Runnable onComplete) {
        List<CardType> deck = new ArrayList<>(player.getDeck().getPlayerDeck());
        if (deck.isEmpty()) return;

        ChoiceDialog<CardType> dialog = new ChoiceDialog<>(deck.get(0), deck);
        dialog.setTitle("Burn Card");
        dialog.setHeaderText("Select a card to permanently remove (" + cost + " credits):");
        dialog.showAndWait().ifPresent(card -> {
            if (player.spendCredits(cost)) {
                player.getDeck().removeCard(card);
                onComplete.run();
            }
        });
    }

    private Enemy getFirstLivingEnemy() {
        for (Enemy e : encounter.getEnemies()) {
            if (e.isAlive()) return e;
        }
        return null;
    }

    private Label createStatLabel(String text, String colorHex) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + colorHex + ";");
        return l;
    }

    private Button createStyledButton(String text, String bgColor) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: #1a1b26; -fx-font-weight: bold; -fx-font-size: 14px; -fx-padding: 10 18; -fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    private void log(String message) {
        if (combatLog != null) {
            combatLog.appendText(message + "\n");
        }
    }
}
