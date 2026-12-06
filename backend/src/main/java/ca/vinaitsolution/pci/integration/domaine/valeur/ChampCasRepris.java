package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'un cas de surveillance lue dans un fichier de reprise (ST-49) : toutes sont obligatoires — l'identifiant du patient, le
 * code de l'installation, les codes du programme et de l'état dans le système source, et la date de début. Un cas repris est
 * historique : son état est celui du système maison, il n'entre pas dans le workflow. Longueurs maximales : valeur d'identifiant du
 * référentiel (64), code d'installation (30), code d'un système source (100), date (30).
 */
public enum ChampCasRepris implements ChampRepris {
    IDENTIFIANT(64),
    INSTALLATION(30),
    PROGRAMME(100),
    ETAT(100),
    DEBUT(30);

    private final int longueurMaximale;

    ChampCasRepris(int longueurMaximale) {
        this.longueurMaximale = longueurMaximale;
    }

    @Override
    public int longueurMaximale() {
        return longueurMaximale;
    }

    @Override
    public boolean estRequis() {
        return true;
    }
}
