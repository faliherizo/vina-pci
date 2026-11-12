package ca.vinaitsolution.pci.analytique.domaine.valeur;

/** Permissions du module analytique (ADR 0007) : consulter et exporter, administrer les indicateurs, exporter nominativement. */
public enum PermissionAnalytique {
    LIRE("analytique.lire"),
    ADMINISTRER("analytique.administrer"),
    EXPORTER_NOMINATIF("analytique.exporter-nominatif");

    private final String code;

    PermissionAnalytique(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
