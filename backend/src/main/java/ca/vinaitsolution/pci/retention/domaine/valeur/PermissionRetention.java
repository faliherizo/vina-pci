package ca.vinaitsolution.pci.retention.domaine.valeur;

/** Permission du module de rétention (ADR 0007) : fixer les durées, consulter le registre des purges. */
public enum PermissionRetention {
    ADMINISTRER("retention.administrer");

    private final String code;

    PermissionRetention(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
