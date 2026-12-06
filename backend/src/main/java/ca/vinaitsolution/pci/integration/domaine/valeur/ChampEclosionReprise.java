package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'une éclosion lue dans un fichier de reprise (ST-50) : le numéro, les codes des installations touchées, le code de la
 * catégorie et le début sont obligatoires ; l'agent, les mesures et la date de clôture sont facultatifs (une éclosion sans clôture est
 * encore ouverte). Installations et mesures sont des listes de codes séparés par {@code |}. Aucune donnée ne désigne un patient.
 * Longueurs maximales : numéro d'éclosion (30), liste d'installations (300), code d'un système source (100), liste de mesures
 * (1 000), date (30).
 */
public enum ChampEclosionReprise implements ChampRepris {
    NUMERO(true, 30),
    INSTALLATIONS(true, 300),
    CATEGORIE(true, 100),
    AGENT(false, 100),
    MESURES(false, 1_000),
    DEBUT(true, 30),
    CLOTURE(false, 30);

    private final boolean estRequis;
    private final int longueurMaximale;

    ChampEclosionReprise(boolean estRequis, int longueurMaximale) {
        this.estRequis = estRequis;
        this.longueurMaximale = longueurMaximale;
    }

    @Override
    public int longueurMaximale() {
        return longueurMaximale;
    }

    @Override
    public boolean estRequis() {
        return estRequis;
    }
}
