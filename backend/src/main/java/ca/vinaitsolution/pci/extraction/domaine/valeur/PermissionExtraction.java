package ca.vinaitsolution.pci.extraction.domaine.valeur;

/** Permissions du module extraction (ADR 0007). */
public enum PermissionExtraction {
    UTILISER("extraction.utiliser"),
    /** Créer, renouveler et révoquer les comptes ODBC du tenant (ST-74, ADR 0064) : réservé au pilote. */
    GERER_ODBC("extraction.odbc.gerer");

    private final String code;

    PermissionExtraction(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
