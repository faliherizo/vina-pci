package ca.vinaitsolution.pci.precaution.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.commande.ReprendrePrecautionCommande;
import ca.vinaitsolution.pci.precaution.application.commande.gestionnaire.ReprendrePrecautionGestionnaire;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémente le port publié en déléguant au cas d'utilisation, dans une transaction par précaution (ST-48, R-8) : une reprise
 * interrompue garde les précautions déjà reprises, que la relance compte comme doublons.
 */
@Component
public class RepriseDePrecautionsAdaptateur implements RepriseDePrecautions {

    private final ReprendrePrecautionGestionnaire reprise;

    public RepriseDePrecautionsAdaptateur(ReprendrePrecautionGestionnaire reprise) {
        this.reprise = reprise;
    }

    /** Transaction propre à chaque précaution (R-8), même si l'appelant en a ouvert une : un refus n'annule pas les précautions reprises. */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IssueReprisePrecautionVue reprendre(LocataireId locataire, PrecautionReprisVue precaution) {
        return reprise.traiter(new ReprendrePrecautionCommande(locataire, precaution));
    }
}
