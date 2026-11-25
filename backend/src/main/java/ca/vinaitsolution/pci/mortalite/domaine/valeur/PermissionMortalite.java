package ca.vinaitsolution.pci.mortalite.domaine.valeur;

/** Permissions du module mortalite (ADR 0007). */
public enum PermissionMortalite {
    LIRE("mortalite.lire"),
    DECLARER("mortalite.declarer");

    private final String code;

    PermissionMortalite(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
