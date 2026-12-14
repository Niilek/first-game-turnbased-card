package se.william.firstgameturnbasedcard.engine;

public class ConsoleColor {

    private static final String RED = "\u001B[38;5;167m";
    private static final String GREEN = "\u001B[92m";
    private static final String BLUE = "\u001B[34m";
    private static final String CYAN = "\u001B[96m";
    private static final String YELLOW = "\u001B[93m";
    private static final String PURPLE = "\u001B[35m";
    private static final String RESET = "\u001B[0m";

    public static String red(Object text) {
        return RED + text + RESET;
    }

    public static String green(Object text) {
        return GREEN + text + RESET;
    }

    public static String blue(Object text) {
        return BLUE + text + RESET;
    }

    public static String cyan(Object text) {
        return CYAN + text + RESET;
    }

    public static String yellow(Object text) {
        return YELLOW + text + RESET;
    }

    public static String purple(Object text) {
        return PURPLE + text + PURPLE;
    }

}
