package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
        // Classe utilitaire — instanciation interdite
    }

    public static boolean isNotEmpty(String str) {
        return str != null && !str.trim().isEmpty();
    }

}

