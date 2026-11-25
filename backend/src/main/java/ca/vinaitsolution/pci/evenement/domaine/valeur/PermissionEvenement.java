package ca.vinaitsolution.pci.evenement.domaine.valeur;

/** Permissions du module des événements (MT-06 b, ADR 0007) : consulter, saisir, administrer les alertes de complication (ST-23). */
public enum PermissionEvenement {
    LIRE("evenement.lire"),
    SAISIR("evenement.saisir"),
    ADMINISTRER("evenement.administrer");

    private final String code;

    PermissionEvenement(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
