package se.william.firstgameturnbasedcard.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;

public class SpriteLoader {

    public static ImageView loadActBackgroundImage(int act) {
        return loadActBackgroundImage(act, false);
    }

    public static ImageView loadActBackgroundImage(int act, boolean isBoss) {
        return loadBiomeBackgroundImage(Biome.getStandardBiomeForAct(act), isBoss);
    }

    public static ImageView loadBiomeBackgroundImage(Biome biome, boolean isBoss) {
        ActTheme theme = ActTheme.forBiome(biome);
        String file = isBoss ? theme.getBossBgFileName() : theme.getBgFileName();
        return UIUtils.loadImageView("/images/backgrounds/" + file, 0, 0);
    }
    public static ImageView loadTransitionBackground(int completedAct) {
        String path = switch (completedAct) {
            case 1 -> "/images/backgrounds/transition_ocean_to_forest.png";
            case 2 -> "/images/backgrounds/transition_forest_to_forge.png";
            case 3 -> "/images/backgrounds/transition_forge_to_space.png";
            default -> "/images/backgrounds/bg_victory.png";
        };
        return UIUtils.loadImageView(path, 0, 0);
    }

    public static Node roundCorners(Node node, double size) {
        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        node.setClip(clip);
        return node;
    }

    public static Node loadHeroSprite(int act) {
        return loadHeroSprite(act, 235);
    }

    public static Node loadHeroSprite(int act, double targetHeight) {
        String path = switch (act) {
            case 1 -> "/images/hero/hero_act1.png";
            case 2 -> "/images/hero/hero_act2.png";
            case 3 -> "/images/hero/hero_act3.png";
            default -> "/images/hero/hero_act4.png";
        };

        ImageView iv = UIUtils.loadImageView(path, 0, targetHeight);
        if (iv != null) {
            iv.setPreserveRatio(true);
            iv.setFitHeight(targetHeight);
            iv.setSmooth(true);
            return iv;
        }

        StackPane fallback = new StackPane();
        fallback.setPrefSize(160, targetHeight);
        fallback.setStyle("-fx-background-color: #24283b; -fx-border-color: #7aa2f7; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        Label placeholder = new Label("HJÄLTE");
        placeholder.setStyle("-fx-text-fill: #a9b1d6; -fx-font-weight: bold;");
        fallback.getChildren().add(placeholder);
        return fallback;
    }

    public static Node loadHeroPortrait(int act, double width, double height) {
        String path = switch (act) {
            case 1 -> "/images/portraits/hero_act1.png";
            case 2 -> "/images/portraits/hero_act2.png";
            case 3 -> "/images/portraits/hero_act3.png";
            default -> "/images/portraits/hero_act4.png";
        };

        ImageView iv = UIUtils.loadImageView(path, width, height);
        if (iv != null) {
            iv.setPreserveRatio(false);
            iv.setFitWidth(width);
            iv.setFitHeight(height);
            iv.setSmooth(true);
            return iv;
        }
        return loadHeroSprite(act, height * 0.92);
    }

    public static Node loadEnemySprite(String enemyName, double targetHeight) {
        String compactName = enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        String snakeName = enemyName.toLowerCase().trim().replaceAll("[^a-z0-9]+", "_");

        if (compactName.equals("velociraptor")) {
            compactName = "raptor";
            snakeName = "raptor";
        }

        ImageView img = UIUtils.loadImageView("/images/enemies/" + compactName + ".png", 0, targetHeight);
        if (img == null && !snakeName.equals(compactName)) {
            img = UIUtils.loadImageView("/images/enemies/" + snakeName + ".png", 0, targetHeight);
        }

        if (img != null) {
            img.setPreserveRatio(true);
            img.setFitHeight(targetHeight);
            img.setSmooth(true);
            return img;
        }

        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(targetHeight * 0.75, targetHeight * 0.85);
        placeholder.setStyle("-fx-background-color: #1f2335; -fx-border-color: #f7768e; -fx-border-radius: 12; -fx-background-radius: 12;");
        Label icon = new Label("FOE");
        icon.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");
        placeholder.getChildren().add(icon);
        return placeholder;
    }

    public static Node loadEnemyPortrait(String enemyName, double width, double height) {
        String compactName = enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        String snakeName = enemyName.toLowerCase().trim().replaceAll("[^a-z0-9]+", "_");

        ImageView img = UIUtils.loadImageView("/images/portraits/" + compactName + ".png", width, height);
        if (img == null && !snakeName.equals(compactName)) {
            img = UIUtils.loadImageView("/images/portraits/" + snakeName + ".png", width, height);
        }
        if (img == null && compactName.equals("velociraptor")) {
            img = UIUtils.loadImageView("/images/portraits/raptor.png", width, height);
        }

        if (img != null) {
            img.setPreserveRatio(false);
            img.setFitWidth(width);
            img.setFitHeight(height);
            img.setSmooth(true);
            return img;
        }
        return loadEnemySprite(enemyName, height * 0.88);
    }
}
