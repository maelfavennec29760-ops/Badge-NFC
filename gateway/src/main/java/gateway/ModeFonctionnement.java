package gateway;

public record ModeFonctionnement(Mode mode, Integer numeroPorte) {
    public static ModeFonctionnement porte(int numero) {
        return new ModeFonctionnement(Mode.PORTE, numero);
    }

    public static ModeFonctionnement pointeuse() {
        return new ModeFonctionnement(Mode.POINTEUSE, null);
    }

    public String description() {
        return mode == Mode.PORTE ? "PORTE n° " + numeroPorte : "POINTEUSE";
    }

    public static ModeFonctionnement depuisTexte(String texte) {
        String t = texte.trim().toUpperCase();
        if(t.equals("POINTEUSE")) {
            return pointeuse();
        }
        if(t.startsWith("PORTE:")) {
            try {
                int numero = Integer.parseInt(t.substring(6));
                if(numero >= 1) {
                    return porte(numero);
                }
            } catch (NumberFormatException e) {
                // On tombe sur l'erreur ci-dessous
            }
        }
        throw new IllegalArgumentException("PASSERELLE_MODE invalide : \"" + texte + "\" (attendu : POINTEUSE ou PORTE:<numéro>");
    }
}
