package se.william.firstgameturnbasedcard.model;
public enum ActTheme {
    // Standard Act 1–4
    ACT_1(Biome.OCEAN, "Act I: Deep Ocean", "bg_ocean.png", "bg_oceanboss.png", "bgm_act1.wav", "bgm_act1_boss.wav", "#0f2027", "#203a43"),
    ACT_2(Biome.FOREST, "Act II: Ancient Forest", "bg_forest.png", "bg_forestboss.png", "bgm_act2.wav", "bgm_act2_boss.wav", "#132a13", "#1b3a2b"),
    ACT_3(Biome.METROPOLIS, "Act III: Sunspire Metropolis", "bg_metropolis.jpg", "bg_metropolisboss.jpg", "bgm_act3.wav", "bgm_act3_boss.wav", "#1e3a5f", "#b48a3e"),
    ACT_4(Biome.SPACE, "Act IV: Cosmic Nebula", "bg_space.png", "bg_spaceboss.png", "bgm_act4.wav", "bgm_act4_boss.wav", "#0b091a", "#1d1135"),
    // Framtida / Alternativa biotoper (Steg 2: Akt 5–8)
    ACT_5_FORGE(Biome.FORGE, "Act V: Clockwork Forge", "bg_forge.png", "bg_forgeboss.png", "bgm_act3.wav", "bgm_act3_boss.wav", "#2c1a12", "#4a2511"),
    ALT_TEMPLE(Biome.TEMPLE, "Act III: Ancient Ruins", "bg_temple.png", "bg_templeboss.png", "bgm_act3.wav", "bgm_act3_boss.wav", "#2b2618", "#3d3522"),
    ALT_MOUNTAIN(Biome.MOUNTAIN, "Act III: Frozen Peaks", "bg_mountain.png", "bg_mountain.png", "bgm_act3.wav", "bgm_act3_boss.wav", "#1c2833", "#2e4053");
    private final Biome biome;
    private final String displayName;
    private final String bgFileName;
    private final String bossBgFileName;
    private final String bgmFileName;
    private final String bossBgmFileName;
    private final String topGradientHex;
    private final String bottomGradientHex;
    ActTheme(Biome biome, String displayName, String bgFileName, String bossBgFileName,
             String bgmFileName, String bossBgmFileName, String topGradientHex, String bottomGradientHex) {
        this.biome = biome;
        this.displayName = displayName;
        this.bgFileName = bgFileName;
        this.bossBgFileName = bossBgFileName;
        this.bgmFileName = bgmFileName;
        this.bossBgmFileName = bossBgmFileName;
        this.topGradientHex = topGradientHex;
        this.bottomGradientHex = bottomGradientHex;
    }
    public static ActTheme forAct(int act) {
        return switch (act) {
            case 1 -> ACT_1;
            case 2 -> ACT_2;
            case 3 -> ACT_3;
            case 4 -> ACT_4;
            case 5 -> ACT_5_FORGE;
            default -> ACT_4;
        };
    }
    public static ActTheme forBiome(Biome biome) {
        for (ActTheme theme : values()) {
            if (theme.biome == biome) return theme;
        }
        return ACT_1;
    }
    public Biome getBiome() { return biome; }
    public String getDisplayName() { return displayName; }
    public String getBgFileName() { return bgFileName; }
    public String getBossBgFileName() { return bossBgFileName; }
    public String getBgmFileName() { return bgmFileName; }
    public String getBossBgmFileName() { return bossBgmFileName; }
    public String getFallbackGradient() {
        return "-fx-background-color: linear-gradient(to bottom, " + topGradientHex + ", " + bottomGradientHex + ", #16161e);";
    }
}