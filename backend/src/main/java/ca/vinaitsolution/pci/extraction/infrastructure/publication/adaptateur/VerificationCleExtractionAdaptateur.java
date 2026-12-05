package ca.vinaitsolution.pci.extraction.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.VerificationCleExtraction;
import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;
import ca.vinaitsolution.pci.extraction.application.commande.VerifierCleExtractionCommande;
import ca.vinaitsolution.pci.extraction.application.commande.gestionnaire.VerifierCleExtractionGestionnaire;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Vérification des clés d'extraction pour la chaîne de sécurité commune (ST-45, ADR 0049). */
@Component
public class VerificationCleExtractionAdaptateur implements VerificationCleExtraction {

    private final VerifierCleExtractionGestionnaire verification;

    public VerificationCleExtractionAdaptateur(VerifierCleExtractionGestionnaire verification) {
        this.verification = verification;
    }

    @Override
    public Optional<CleExtractionVerifieeVue> verifier(String cle) {
        return verification.traiter(new VerifierCleExtractionCommande(cle));
    }
}
