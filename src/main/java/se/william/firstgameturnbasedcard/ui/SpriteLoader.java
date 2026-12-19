package se.william.firstgameturnbasedcard.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

public class SpriteLoader {

    public static ImageView loadActBackgroundImage(int act) {
        return loadActBackgroundImage(act, false);
    }

    public static ImageView loadActBackgroundImage(int act, boolean isBoss) {
        String filename;
        if (isBoss) {
            filename = switch (act) {
                case 1 -> "/images/backgrounds/bg_oceanboss.png";
                case 2 -> "/images/backgrounds/bg_forestboss.png";
                case 3 -> "/images/backgrounds/bg_templeboss.png";
                default -> "/images/backgrounds/bg_spaceboss.png";
            };
        } else {
            filename = switch (act) {
                case 1 -> "/images/backgrounds/bg_ocean.png";
                case 2 -> "/images/backgrounds/bg_forest.png";
                case 3 -> "/images/backgrounds/bg_temple.png";
                default -> "/images/backgrounds/bg_space.png";
            };
        }
        return UIUtils.loadImageView(filename, 0, 0);
    }


    public static Node roundCorners(Node node, double size) {
        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        node.setClip(clip);
        return node;
    }

    public static Node loadHeroSprite(int act) {
        String path = switch (act) {
            case 1 -> "/images/hero/hero_act1.png";
            case 2 -> "/images/hero/hero_act2.png";
            case 3 -> "/images/hero/hero_act3.png";
            default -> "/images/hero/hero_act4.png";
        };

        ImageView iv = UIUtils.loadImageView(path, 195, 195);
        if (iv != null) {
            iv.setSmooth(true);
            return iv;
        }

        StackPane fallback = new StackPane();
        fallback.setPrefSize(195, 195);
        fallback.setStyle("-fx-background-color: #24283b; -fx-border-color: #7aa2f7; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        Label placeholder = new Label("HJÄLTE");
        placeholder.setStyle("-fx-text-fill: #a9b1d6; -fx-font-weight: bold;");
        fallback.getChildren().add(placeholder);
        return fallback;
    }

    public static Node loadEnemySprite(String enemyName, double size) {
        String cleanName = enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        ImageView img = UIUtils.loadImageView("/images/enemies/" + cleanName + ".png", size, size);
        if (img != null) return img;

        StackPane placeholder = new StackPane();
        placeholder.setPrefSize(size - 10, size - 10);
        placeholder.setStyle("-fx-background-color: #1f2335; -fx-border-color: #f7768e; -fx-border-radius: 12; -fx-background-radius: 12;");
        Label icon = new Label("FOE");
        icon.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #f7768e;");
        placeholder.getChildren().add(icon);
        return placeholder;
    }
}
