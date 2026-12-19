package se.william.firstgameturnbasedcard.model;

public enum ActTheme {
    ACT_1(1, "Act I: Deep Ocean", "act1_bg.png", "#0f2027", "#203a43"),
    ACT_2(2, "Act II: Ancient Forest", "act2_bg.png", "#132a13", "#1b3a2b"),
    ACT_3(3, "Act III: Ancient Ruins", "act3_bg.png", "#2b2618", "#3d3522"),
    ACT_4(4, "Act IV: Cosmic Nebula", "act4_bg.png", "#0b091a", "#1d1135");

    private final int actNumber;
    private final String displayName;
    private final String bgFileName;
    private final String topGradientHex;
    private final String bottomGradientHex;

    ActTheme(int actNumber, String displayName, String bgFileName, String topGradientHex, String bottomGradientHex) {
        this.actNumber = actNumber;
        this.displayName = displayName;
        this.bgFileName = bgFileName;
        this.topGradientHex = topGradientHex;
        this.bottomGradientHex = bottomGradientHex;
    }

    public static ActTheme forAct(int act) {
        return switch (act) {
            case 1 -> ACT_1;
            case 2 -> ACT_2;
            case 3 -> ACT_3;
            default -> ACT_4;
        };
    }

    public String getDisplayName() { return displayName; }
    public String getBgFileName() { return bgFileName; }
    public String getFallbackGradient() {
        return "-fx-background-color: linear-gradient(to bottom, " + topGradientHex + ", " + bottomGradientHex + ", #16161e);";
    }
}
