package ca.vinaitsolution.pci.identiteoidc.domaine.exception;

/** Défi anti-robot incohérent (sel ou empreinte vide, borne nulle) : erreur de programmation ou note de session altérée. */
public final class DefiAntiRobotInvalideException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public DefiAntiRobotInvalideException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Code stable de l'erreur, pour l'exploitation. */
    public String code() {
        return code;
    }
}
