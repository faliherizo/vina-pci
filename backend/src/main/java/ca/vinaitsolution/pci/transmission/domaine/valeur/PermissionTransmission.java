package ca.vinaitsolution.pci.transmission.domaine.valeur;

/** Permission des transmissions (ADR 0007) : désignation du déclencheur, file des transmissions. */
public enum PermissionTransmission {
    ADMINISTRER("transmission.administrer");

    private final String code;

    PermissionTransmission(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
