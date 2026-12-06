package ca.vinaitsolution.pci.surveillance.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.commande.ReprendreCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ReprendreCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémente le port publié en déléguant au cas d'utilisation, dans une transaction par cas (ST-49, R-8) : une reprise interrompue
 * garde les cas déjà repris, que la relance compte comme doublons.
 */
@Component
public class RepriseDeCasAdaptateur implements RepriseDeCas {

    private final ReprendreCasGestionnaire reprise;

    public RepriseDeCasAdaptateur(ReprendreCasGestionnaire reprise) {
        this.reprise = reprise;
    }

    /** Transaction propre à chaque cas (R-8), même si l'appelant en a ouvert une : un refus n'annule pas les cas repris. */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IssueRepriseCasVue reprendre(LocataireId locataire, CasReprisVue cas) {
        return reprise.traiter(new ReprendreCasCommande(locataire, cas));
    }
}
