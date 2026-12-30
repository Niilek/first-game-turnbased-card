package se.william.firstgameturnbasedcard.model;
public enum Biome {
    // Standard Playthrough (Steg 1: Act 1–4)
    OCEAN("Deep Ocean", 1, true),
    FOREST("Ancient Forest", 2, true),
    METROPOLIS("Sunspire Metropolis", 3, true),
    SPACE("Cosmic Nebula", 4, true),
    // Alternativa / Sena Biotoper (Steg 2: Akt 5–8 bortom Portalen)
    FORGE("Clockwork Forge", 5, false),
    TEMPLE("Ancient Ruins", 3, false),
    MOUNTAIN("Frozen Peaks", 3, false);
    private final String displayName;
    private final int defaultActTier;
    private final boolean standardCampaign;
    Biome(String displayName, int defaultActTier, boolean standardCampaign) {
        this.displayName = displayName;
        this.defaultActTier = defaultActTier;
        this.standardCampaign = standardCampaign;
    }
    public String getDisplayName() { return displayName; }
    public int getDefaultActTier() { return defaultActTier; }
    public boolean isStandardCampaign() { return standardCampaign; }
    public static Biome getStandardBiomeForAct(int act) {
        return switch (act) {
            case 1 -> OCEAN;
            case 2 -> FOREST;
            case 3 -> METROPOLIS;
            case 4 -> SPACE;
            case 5 -> FORGE;
            default -> OCEAN;
        };
    }
}