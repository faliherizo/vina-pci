package ca.vinaitsolution.pci.transmission.domaine.valeur;

/**
 * Permissions des transmissions (ADR 0007) : désignation du déclencheur et file des transmissions ; saisie manuelle d'une déclaration
 * dans SI-SPIN (ST-76).
 */
public enum PermissionTransmission {
    ADMINISTRER("transmission.administrer"),
    SAISIR("transmission.saisir");

    private final String code;

    PermissionTransmission(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }
}
