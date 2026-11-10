package ca.vinaitsolution.pci.referentiel.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.TypeIdentifiantLecture;
import ca.vinaitsolution.pci.referentiel.application.port.VerificationIdentifiants;
import ca.vinaitsolution.pci.referentiel.application.requete.VerifierIdentifiantRequete;
import ca.vinaitsolution.pci.referentiel.application.requete.gestionnaire.VerifierIdentifiantGestionnaire;
import ca.vinaitsolution.pci.referentiel.application.vue.IdentifiantVerifieVue;
import ca.vinaitsolution.pci.referentiel.application.vue.TypeIdentifiantVue;
import ca.vinaitsolution.pci.referentiel.domaine.valeur.TypeIdentifiantId;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

/** Implémente le port publié aux autres modules en déléguant aux cas d'utilisation de ce module. */
@Component
public class VerificationIdentifiantsAdaptateur implements VerificationIdentifiants {

    private final VerifierIdentifiantGestionnaire verification;
    private final TypeIdentifiantLecture types;

    public VerificationIdentifiantsAdaptateur(VerifierIdentifiantGestionnaire verification,
                                              TypeIdentifiantLecture types) {
        this.verification = verification;
        this.types = types;
    }

    @Override
    public Optional<IdentifiantVerifieVue> verifier(LocataireId locataire, String codeType, String valeurSaisie) {
        return verification.traiter(new VerifierIdentifiantRequete(locataire, codeType, valeurSaisie));
    }

    @Override
    public Optional<TypeIdentifiantVue> type(LocataireId locataire, String typeIdentifiantId) {
        return types.parIdentifiant(locataire, new TypeIdentifiantId(UUID.fromString(typeIdentifiantId)));
    }
}
