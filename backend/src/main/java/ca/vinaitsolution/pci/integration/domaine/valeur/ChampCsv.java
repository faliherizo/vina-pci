package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Champ d'un mouvement d'admission lu dans un CSV (ST-29) : l'événement, le moment, le dossier et la visite sont obligatoires ; les
 * autres complètent le patient et la visite (type d'admission : PV1-4, ST-33). Stratégies du code ; le nom de la colonne qui porte chacun est une donnée du tenant.
 */
public enum ChampCsv {
    EVENEMENT(true),
    MOMENT(true),
    DOSSIER(true),
    VISITE(true),
    NAM(false),
    NOM(false),
    PRENOM(false),
    NAISSANCE(false),
    SEXE(false),
    UNITE(false),
    TYPE_ADMISSION(false),
    CONTROLE(false);

    private final boolean estRequis;

    ChampCsv(boolean estRequis) {
        this.estRequis = estRequis;
    }

    public boolean estRequis() {
        return estRequis;
    }
}
