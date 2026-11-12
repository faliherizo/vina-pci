package ca.vinaitsolution.pci.surveillance.domaine.valeur;

/**
 * Permissions du module surveillance (ADR 0007) : l'approbation d'une définition est distincte de sa rédaction (ST-03, règle 2) ;
 * déclarer un cas et le décider sont distincts (ST-02).
 */
public enum PermissionSurveillance {
    LIRE("surveillance.lire"),
    ADMINISTRER("surveillance.administrer"),
    APPROUVER("surveillance.approuver"),
    DECLARER("surveillance.declarer"),
    VALIDER("surveillance.valider");

    private final String code;

    PermissionSurveillance(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
