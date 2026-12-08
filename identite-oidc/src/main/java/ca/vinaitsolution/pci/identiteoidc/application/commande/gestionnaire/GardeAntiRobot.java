package ca.vinaitsolution.pci.identiteoidc.application.commande.gestionnaire;

import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.service.ServiceDefiAntiRobot;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.Verdict;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefi;

import java.util.Objects;

/**
 * Garde du formulaire de connexion : présente un défi à chaque affichage et contrôle la réponse à chaque soumission,
 * avant toute vérification du mot de passe.
 */
public final class GardeAntiRobot {

    private final ServiceDefiAntiRobot service;
    private final RegistreDefi registre;

    public GardeAntiRobot(ServiceDefiAntiRobot service, RegistreDefi registre) {
        this.service = Objects.requireNonNull(service, "service");
        this.registre = Objects.requireNonNull(registre, "registre");
    }

    /** Émet un nouveau défi et le conserve dans la session d'authentification (il remplace le précédent). */
    public DefiAntiRobot presenter() {
        DefiAntiRobot defi = service.emettre();
        registre.conserver(defi);
        return defi;
    }

    /** Consomme le défi en attente, quelle que soit l'issue (usage unique), puis juge la réponse. */
    public Verdict controler(String reponse) {
        return service.verifier(registre.retirer(), reponse);
    }
}
