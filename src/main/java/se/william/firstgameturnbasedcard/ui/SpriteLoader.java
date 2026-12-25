package se.william.firstgameturnbasedcard.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;

import java.net.URL;

public class SpriteLoader {

    private static final String[] IMAGE_EXTENSIONS = {".png", ".jpg", ".jpeg"};

    /**
     * Letar efter en bildresurs med stöd för .png, .jpg och .jpeg.
     * Exempel: findImageResource("/images/backgrounds/bg_ocean.png") -> hittar bg_ocean.jpg
     */
    private static String findImageResourcePath(String pathWithOrWithoutExtension) {
        String cleanBase = pathWithOrWithoutExtension.replaceFirst("\\.(png|jpg|jpeg)$", "");

        for (String ext : IMAGE_EXTENSIONS) {
            String candidate = cleanBase + ext;
            URL url = SpriteLoader.class.getResource(candidate);
            if (url != null) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Laddar en ImageView via UIUtils men provar automatiskt .png, .jpg och .jpeg.
     */
    private static ImageView loadFlexibleImageView(String path, double width, double height) {
        String resolvedPath = findImageResourcePath(path);
        if (resolvedPath != null) {
            return UIUtils.loadImageView(resolvedPath, width, height);
        }
        return null;
    }

    public static ImageView loadActBackgroundImage(int act) {
        return loadActBackgroundImage(act, false);
    }

    public static ImageView loadActBackgroundImage(int act, boolean isBoss) {
        return loadBiomeBackgroundImage(Biome.getStandardBiomeForAct(act), isBoss);
    }

    public static ImageView loadBiomeBackgroundImage(Biome biome, boolean isBoss) {
        ActTheme theme = ActTheme.forBiome(biome);
        String rawFile = isBoss ? theme.getBossBgFileName() : theme.getBgFileName();
        String baseName = rawFile.replace(".png", "").replace(".jpg", "");
        return loadFlexibleImageView("/images/backgrounds/" + baseName, 0, 0);
    }

    public static ImageView loadActForegroundImage(int act, boolean isBoss) {
        return loadBiomeForegroundImage(Biome.getStandardBiomeForAct(act), isBoss);
    }

    public static ImageView loadBiomeForegroundImage(Biome biome, boolean isBoss) {
        String baseFile = switch (biome) {
            case OCEAN -> "overlay_ocean";
            case FOREST -> "overlay_forest";
            case FORGE -> "overlay_forge";
            case SPACE -> "overlay_space";
            case TEMPLE -> "overlay_temple";
            case MOUNTAIN -> "overlay_mountain";
        };
        if (isBoss) {
            ImageView bossOverlay = loadFlexibleImageView("/images/overlays/" + baseFile + "boss", 1580, 840);
            if (bossOverlay != null) {
                return bossOverlay;
            }
        }
        return loadFlexibleImageView("/images/overlays/" + baseFile, 1580, 840);
    }

    public static ImageView loadTransitionBackground(int completedAct) {
        String path = switch (completedAct) {
            case 1 -> "/images/backgrounds/transition_ocean_to_forest";
            case 2 -> "/images/backgrounds/transition_forest_to_forge";
            case 3 -> "/images/backgrounds/transition_forge_to_space";
            default -> "/images/backgrounds/bg_victory";
        };
        return loadFlexibleImageView(path, 0, 0);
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
        targetHeight = 260; // <--- Lägg till denna rad här så blir hjälten större direkt!
        String path = switch (act) {
            case 1 -> "/images/hero/hero_act1";
            case 2 -> "/images/hero/hero_act2";
            case 3 -> "/images/hero/hero_act3";
            default -> "/images/hero/hero_act4";
        };


        ImageView iv = loadFlexibleImageView(path, 0, targetHeight);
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
            case 1 -> "/images/portraits/hero_act1";
            case 2 -> "/images/portraits/hero_act2";
            case 3 -> "/images/portraits/hero_act3";
            default -> "/images/portraits/hero_act4";
        };

        ImageView iv = loadFlexibleImageView(path, width, height);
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
        System.out.println("Laddar fiende-sprite: enemyName='" + enemyName + "' -> compact='" + compactName + "', snake='" + snakeName + "'");
        if (compactName.equals("velociraptor")) {
            compactName = "raptor";
            snakeName = "raptor";
        }

        ImageView img = loadFlexibleImageView("/images/enemies/" + compactName, 0, targetHeight);
        if (img == null && !snakeName.equals(compactName)) {
            img = loadFlexibleImageView("/images/enemies/" + snakeName, 0, targetHeight);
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

        ImageView img = loadFlexibleImageView("/images/portraits/" + compactName, width, height);
        if (img == null && !snakeName.equals(compactName)) {
            img = loadFlexibleImageView("/images/portraits/" + snakeName, width, height);
        }
        if (img == null && compactName.equals("velociraptor")) {
            img = loadFlexibleImageView("/images/portraits/raptor", width, height);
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