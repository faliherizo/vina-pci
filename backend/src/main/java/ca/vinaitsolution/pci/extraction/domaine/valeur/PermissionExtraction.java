package ca.vinaitsolution.pci.extraction.domaine.valeur;

/** Permissions du module extraction (ADR 0007). */
public enum PermissionExtraction {
    UTILISER("extraction.utiliser");

    private final String code;

    PermissionExtraction(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
