package ca.vinaitsolution.pci.surveillance.domaine.valeur;

/** Permissions du module surveillance (ADR 0007) ; l'approbation est distincte de la rédaction (ST-03, règle 2). */
public enum PermissionSurveillance {
    LIRE("surveillance.lire"),
    ADMINISTRER("surveillance.administrer"),
    APPROUVER("surveillance.approuver");

    private final String code;

    PermissionSurveillance(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
