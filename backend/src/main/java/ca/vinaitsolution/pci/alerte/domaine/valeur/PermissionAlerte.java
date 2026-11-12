package ca.vinaitsolution.pci.alerte.domaine.valeur;

/** Permissions du module alerte (ADR 0007) : lire la file, accuser, gérer les portages, désigner les catalogues. */
public enum PermissionAlerte {
    LIRE("alerte.lire"),
    ACCUSER("alerte.accuser"),
    GERER("alerte.gerer"),
    ADMINISTRER("alerte.administrer");

    private final String code;

    PermissionAlerte(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
