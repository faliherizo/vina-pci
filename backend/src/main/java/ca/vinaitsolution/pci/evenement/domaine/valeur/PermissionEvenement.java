package ca.vinaitsolution.pci.evenement.domaine.valeur;

/** Permissions du module des événements (MT-06 b, ADR 0007) : consulter, saisir. */
public enum PermissionEvenement {
    LIRE("evenement.lire"),
    SAISIR("evenement.saisir");

    private final String code;

    PermissionEvenement(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
