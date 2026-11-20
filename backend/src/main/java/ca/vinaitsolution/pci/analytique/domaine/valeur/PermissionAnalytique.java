package ca.vinaitsolution.pci.analytique.domaine.valeur;

/** Permissions du module analytique (ADR 0007) : consulter et exporter, administrer les indicateurs, exporter nominativement,
 * ventiler par médecin (ST-16 b : taux nominatif d'une personne). */
public enum PermissionAnalytique {
    LIRE("analytique.lire"),
    ADMINISTRER("analytique.administrer"),
    EXPORTER_NOMINATIF("analytique.exporter-nominatif"),
    VENTILER_MEDECIN("analytique.ventiler-medecin");

    private final String code;

    PermissionAnalytique(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
