package ca.vinaitsolution.pci.eclosion.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.ReprendreEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ReprendreEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémente le port publié en déléguant au cas d'utilisation, dans une transaction par éclosion (ST-50, R-8) : une reprise
 * interrompue garde les éclosions déjà reprises, que la relance compte comme doublons.
 */
@Component
public class RepriseDEclosionsAdaptateur implements RepriseDEclosions {

    private final ReprendreEclosionGestionnaire reprise;

    public RepriseDEclosionsAdaptateur(ReprendreEclosionGestionnaire reprise) {
        this.reprise = reprise;
    }

    /** Transaction propre à chaque éclosion (R-8), même si l'appelant en a ouvert une : un refus n'annule pas les éclosions reprises. */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IssueRepriseEclosionVue reprendre(LocataireId locataire, EclosionReprisVue eclosion) {
        return reprise.traiter(new ReprendreEclosionCommande(locataire, eclosion));
    }
}
