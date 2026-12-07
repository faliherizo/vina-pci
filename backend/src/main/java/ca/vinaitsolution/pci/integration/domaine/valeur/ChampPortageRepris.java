package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'un portage lue dans un fichier de reprise (ST-47) : l'identifiant du patient, l'agent et le début sont obligatoires ; la fin
 * et son motif décrivent un portage levé. Stratégies du code ; le nom de la colonne qui porte chacune est une donnée du tenant.
 * Le nom, le prénom et la date de naissance, facultatifs et absents du gabarit, permettent de créer le dossier d'un usager inconnu
 * (ST-53). Longueurs maximales : valeur d'identifiant du référentiel (64), code d'un système source (100), date (30).
 */
public enum ChampPortageRepris implements ChampRepris {
    IDENTIFIANT(true, 64),
    AGENT(true, 100),
    DEBUT(true, 30),
    FIN(false, 30),
    MOTIF_FIN(false, 100),
    NOM(false, 100),
    PRENOM(false, 100),
    NAISSANCE(false, 30);

    private final boolean estRequis;
    private final int longueurMaximale;

    ChampPortageRepris(boolean estRequis, int longueurMaximale) {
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
