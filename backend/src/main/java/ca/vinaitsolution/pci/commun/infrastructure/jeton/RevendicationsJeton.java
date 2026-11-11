package ca.vinaitsolution.pci.commun.infrastructure.jeton;

/** Noms des revendications du jeton d'accès lues par la plateforme. */
public final class RevendicationsJeton {

    /** Tenant de la session, UUID ; établi par l'émetteur, jamais par le client. */
    public static final String LOCATAIRE = "locataire";
    /** Permissions effectives (ADR 0007) ; remplacées par la résolution côté serveur avec le module identite (MT-07). */
    public static final String PERMISSIONS = "permissions";

    /** Portée du jeton : absente pour un utilisateur de tenant, {@value #PORTEE_PLATEFORME} pour un opérateur (ADR 0011). */
    public static final String PORTEE = "portee";
    public static final String PORTEE_PLATEFORME = "plateforme";
    /** Préfixe des permissions de la console plateforme, jamais accordées à un jeton de tenant (et réciproquement). */
    public static final String PREFIXE_PLATEFORME = "plateforme.";

    private RevendicationsJeton() {
    }
}
