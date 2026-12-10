package gateway;

public record ReponseServeur(String resultat, String sens, String salarie, String motif) {
    public boolean autorise() {
        return "AUTORISE".equals(resultat);
    }
}
