package ca.vinaitsolution.pci.precaution.domaine.valeur;

/** Rôle d'une valeur de catalogue dans une précaution : son champ et ses codes d'erreur. */
public enum RolePrecaution {
    TYPE("typeId", "precaution.type-requis", "precaution.type-inconnu"),
    MOTIF("motifId", "precaution.motif-requis", "precaution.motif-inconnu"),
    MOTIF_LEVEE("motifLevee", "precaution.motif-levee-requis", "precaution.motif-levee-inconnu");

    private final String champ;
    private final String requis;
    private final String inconnu;

    RolePrecaution(String champ, String requis, String inconnu) {
        this.champ = champ;
        this.requis = requis;
        this.inconnu = inconnu;
    }

    public String champ() {
        return champ;
    }

    public String requis() {
        return requis;
    }

    public String inconnu() {
        return inconnu;
    }
}
