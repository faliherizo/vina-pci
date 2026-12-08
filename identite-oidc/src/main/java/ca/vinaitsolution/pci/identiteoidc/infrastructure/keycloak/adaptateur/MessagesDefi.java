package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;

/** Clé du message du thème « pci » (messages_fr / messages_en) affiché pour un défi refusé. */
public final class MessagesDefi {

    public static final String MANQUANT = "defiAntiRobotManquant";
    public static final String ECHU = "defiAntiRobotEchu";
    public static final String REFUSE = "defiAntiRobotRefuse";

    private MessagesDefi() {
    }

    /** Le message dit quoi faire : activer JavaScript, ou simplement réessayer (un nouveau défi est déjà lancé). */
    public static String cle(Verdict verdict) {
        return switch (verdict) {
            case REPONSE_ABSENTE -> MANQUANT;
            case DEFI_ECHU -> ECHU;
            case ACCEPTE, DEFI_INCONNU, REPONSE_FAUSSE -> REFUSE;
        };
    }
}
