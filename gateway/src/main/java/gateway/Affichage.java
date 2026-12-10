package gateway;

public interface Affichage {
    void autorise(String lieu, String salarie, String sens);
    void refuse(String lieu, String salarie, String motif);
    void serveurInjoignable(String lieu);
    void pret(String lieu, String serveur, String lecteur);
}
