package se.william.firstgameturnbasedcard.ui;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import se.william.firstgameturnbasedcard.model.ActTheme;
import se.william.firstgameturnbasedcard.model.Biome;
import se.william.firstgameturnbasedcard.model.PlayerClass;

import java.net.URL;

public class SpriteLoader {

    private static final String[] IMAGE_EXTENSIONS = {".png", ".jpg", ".jpeg"};
    private static final java.util.Map<String, String> RESOLVED_PATH_CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    private static final String MISSING_PATH = "__MISSING__";

    public enum HeroPose {
        IDLE(""),
        ATTACK("_attack"),
        BASH("_bash"),
        IMPACT("_impact"),
        BLOCK("_block");

        private final String suffix;

        HeroPose(String suffix) {
            this.suffix = suffix;
        }

        public String getSuffix() {
            return suffix;
        }
    }

    /**
     * Letar efter en bildresurs med stöd för .png, .jpg och .jpeg (med cache så disken bara söks en gång).
     */
    private static String findImageResourcePath(String pathWithOrWithoutExtension) {
        String cleanBase = pathWithOrWithoutExtension.replaceFirst("\\.(png|jpg|jpeg)$", "");
        String cached = RESOLVED_PATH_CACHE.computeIfAbsent(cleanBase, base -> {
            for (String ext : IMAGE_EXTENSIONS) {
                String candidate = base + ext;
                if (SpriteLoader.class.getResource(candidate) != null) {
                    return candidate;
                }
            }
            return MISSING_PATH;
        });
        return MISSING_PATH.equals(cached) ? null : cached;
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

    private static String getClassPrefix(PlayerClass playerClass) {
        if (playerClass == null) return "";
        return switch (playerClass) {
            case IRON_VANGUARD -> "vanguard_";
            case PHANTOM_DANCER -> "dancer_";
            case VENOMANCER -> "venom_";
        };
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
            case METROPOLIS -> "overlay_metropolis";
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
        String primaryPath = switch (completedAct) {
            case 1 -> "/images/backgrounds/transition_ocean_to_forest";
            case 2 -> "/images/backgrounds/transition_forest_to_metropolis";
            case 3 -> "/images/backgrounds/transition_metropolis_to_space";
            default -> "/images/backgrounds/bg_victory";
        };
        ImageView iv = loadFlexibleImageView(primaryPath, 0, 0);
        if (iv != null) return iv;

        String fallbackPath = switch (completedAct) {
            case 2 -> "/images/backgrounds/transition_forest_to_forge";
            case 3 -> "/images/backgrounds/transition_forge_to_space";
            default -> "/images/backgrounds/bg_victory";
        };
        return loadFlexibleImageView(fallbackPath, 0, 0);
    }


    public static Node roundCorners(Node node, double size) {
        Rectangle clip = new Rectangle(size, size);
        clip.setArcWidth(28);
        clip.setArcHeight(28);
        node.setClip(clip);
        return node;
    }

    /**
     * Hämtar råbilden (Image) för en specifik klass, akt och pose.
     * Söker i ordning:
     * 1. hero_<klass>_act<X>_<pose> (t.ex. hero_vanguard_act1_bash.png)
     * 2. hero_<klass>_act<X>        (t.ex. hero_vanguard_act1.png)
     * 3. hero_act<X>_<pose>         (t.ex. hero_act1_bash.png)
     * 4. hero_act<X>                (din befintliga grundbild)
     */
    public static Image loadHeroPoseImage(PlayerClass playerClass, int act, HeroPose pose) {
        int clampedAct = Math.max(1, Math.min(4, act));
        String cls = getClassPrefix(playerClass);
        String suffix = (pose != null) ? pose.getSuffix() : "";

        String[] candidates = {
                "/images/hero/hero_" + cls + "act" + clampedAct + suffix,
                "/images/hero/hero_" + cls + "act" + clampedAct,
                "/images/hero/hero_act" + clampedAct + suffix,
                "/images/hero/hero_act" + clampedAct
        };

        for (String candidate : candidates) {
            ImageView iv = loadFlexibleImageView(candidate, 0, 260);
            if (iv != null && iv.getImage() != null) {
                return iv.getImage();
            }
        }
        return null;
    }

    public static Node loadHeroSprite(int act) {
        return loadHeroSprite(null, act, 260);
    }

    public static Node loadHeroSprite(int act, double targetHeight) {
        return loadHeroSprite(null, act, targetHeight);
    }

    public static Node loadHeroSprite(PlayerClass playerClass, int act, double targetHeight) {
        double finalHeight = 260;
        Image img = loadHeroPoseImage(playerClass, act, HeroPose.IDLE);
        if (img != null) {
            ImageView iv = new ImageView(img);
            iv.setPreserveRatio(true);
            iv.setFitHeight(finalHeight);
            iv.setSmooth(true);
            return iv;
        }

        StackPane fallback = new StackPane();
        fallback.setPrefSize(160, finalHeight);
        fallback.setStyle("-fx-background-color: #24283b; -fx-border-color: #7aa2f7; -fx-border-width: 2; -fx-border-radius: 16; -fx-background-radius: 16;");
        Label placeholder = new Label("HJÄLTE");
        placeholder.setStyle("-fx-text-fill: #a9b1d6; -fx-font-weight: bold;");
        fallback.getChildren().add(placeholder);
        return fallback;
    }

    public static Node loadHeroPortrait(int act, double width, double height) {
        return loadHeroPortrait(null, act, width, height);
    }

    public static Node loadHeroPortrait(PlayerClass playerClass, int act, double width, double height) {
        int clampedAct = Math.max(1, Math.min(4, act));
        String cls = getClassPrefix(playerClass);

        ImageView iv = loadFlexibleImageView("/images/portraits/hero_" + cls + "act" + clampedAct, width, height);
        if (iv == null) {
            iv = loadFlexibleImageView("/images/portraits/hero_act" + clampedAct, width, height);
        }
        if (iv != null) {
            iv.setPreserveRatio(false);
            iv.setFitWidth(width);
            iv.setFitHeight(height);
            iv.setSmooth(true);
            return iv;
        }
        return loadHeroSprite(playerClass, clampedAct, height * 0.92);
    }

    public static Node loadEnemySprite(String enemyName, double targetHeight) {
        String compactName = enemyName.toLowerCase().replaceAll("[^a-z0-9]", "");
        String snakeName = enemyName.toLowerCase().trim().replaceAll("[^a-z0-9]+", "_");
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

        ImageView img = loadFlexibleImageView("/images/portraits/" + compactName, 0, 0);
        if (img == null && !snakeName.equals(compactName)) {
            img = loadFlexibleImageView("/images/portraits/" + snakeName, 0, 0);
        }
        if (img == null && compactName.equals("velociraptor")) {
            img = loadFlexibleImageView("/images/portraits/raptor", 0, 0);
        }

        if (img != null) {
            return img;
        }
        return loadEnemySprite(enemyName, height * 0.88);
    }
}
