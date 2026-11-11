package ca.vinaitsolution.pci.precaution.domaine.valeur;

/** Permissions définies par le module precaution (ADR 0007) : attribuables par les rôles du tenant, par portée (MT-07). */
public enum PermissionPrecaution {
    LIRE("precaution.lire"),
    GERER("precaution.gerer"),
    ADMINISTRER("precaution.administrer");

    private final String code;

    PermissionPrecaution(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
