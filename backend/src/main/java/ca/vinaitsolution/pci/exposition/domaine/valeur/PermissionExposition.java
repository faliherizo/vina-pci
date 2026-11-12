package ca.vinaitsolution.pci.exposition.domaine.valeur;

/** Permissions du module exposition (ADR 0007). */
public enum PermissionExposition {
    LIRE("exposition.lire"),
    GERER("exposition.gerer"),
    ADMINISTRER("exposition.administrer");

    private final String code;

    PermissionExposition(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
