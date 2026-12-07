package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'une précaution additionnelle lue dans un fichier de reprise (ST-48) : l'identifiant du patient, le code de l'installation,
 * les codes du type et du motif, et le début sont obligatoires ; la fin et le code du motif de levée décrivent une précaution levée.
 * Le nom, le prénom et la date de naissance, facultatifs et absents du gabarit, permettent de créer le dossier d'un usager inconnu
 * (ST-53). Les notes complémentaires, la date et le résultat du prélèvement d'origine, facultatifs, accompagnent la donnée reprise
 * (ST-54). Longueurs maximales : valeur d'identifiant du référentiel (64), code d'installation (30), code d'un système source (100), date (30), notes (4 000).
 */
public enum ChampPrecautionReprise implements ChampRepris {
    IDENTIFIANT(true, 64),
    INSTALLATION(true, 30),
    TYPE(true, 100),
    MOTIF(true, 100),
    DEBUT(true, 30),
    FIN(false, 30),
    MOTIF_LEVEE(false, 100),
    NOM(false, 100),
    PRENOM(false, 100),
    NAISSANCE(false, 30),
    NOTES(false, 4000),
    PRELEVEMENT(false, 30),
    RESULTAT(false, 100);

    private final boolean estRequis;
    private final int longueurMaximale;

    ChampPrecautionReprise(boolean estRequis, int longueurMaximale) {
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
