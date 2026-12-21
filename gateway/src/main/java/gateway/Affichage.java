package gateway;

public interface Affichage {
    void autorise(String lieu, String salarie, String sens);
    void refuse(String lieu, String salarie, String motif);
    void serveurInjoignable(String lieu);
    void pret(String lieu, String serveur, String lecteur);
    void encodage(String salarie, String contenu);
    void encodageReussi(String salarie);
    void encodageEchoue(String raison);
    void progression(String etape, int fait, int total);
    void etatServeur(boolean enLigne);
}
