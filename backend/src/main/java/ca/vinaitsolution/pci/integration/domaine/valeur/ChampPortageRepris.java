package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'un portage lue dans un fichier de reprise (ST-47) : l'identifiant du patient, l'agent et le début sont obligatoires ; la fin
 * et son motif décrivent un portage levé. Stratégies du code ; le nom de la colonne qui porte chacune est une donnée du tenant.
 */
public enum ChampPortageRepris {
    IDENTIFIANT(true),
    AGENT(true),
    DEBUT(true),
    FIN(false),
    MOTIF_FIN(false);

    private final boolean estRequis;

    ChampPortageRepris(boolean estRequis) {
        this.estRequis = estRequis;
    }

    public boolean estRequis() {
        return estRequis;
    }
}
