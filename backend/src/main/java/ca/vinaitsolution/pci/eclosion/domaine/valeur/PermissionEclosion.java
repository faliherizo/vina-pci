package ca.vinaitsolution.pci.eclosion.domaine.valeur;

/** Permissions du module eclosion (ADR 0007) : consulter, gérer les éclosions, paramétrer catalogues et signaux. */
public enum PermissionEclosion {
    LIRE("eclosion.lire"),
    GERER("eclosion.gerer"),
    ADMINISTRER("eclosion.administrer");

    private final String code;

    PermissionEclosion(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
