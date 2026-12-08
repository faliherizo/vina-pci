package ca.vinaitsolution.pci.identiteoidc.domaine.exception;

/** Configuration de l'authentificateur hors des limites admises (difficulté ou durée de validité). */
public final class ParametresDefiInvalidesException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String code;

    public ParametresDefiInvalidesException(String code, String message) {
        super(message);
        this.code = code;
    }

    /** Code stable de l'erreur, pour l'exploitation. */
    public String code() {
        return code;
    }
}
