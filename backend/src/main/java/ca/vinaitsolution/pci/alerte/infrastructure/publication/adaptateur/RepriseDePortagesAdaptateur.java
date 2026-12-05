package ca.vinaitsolution.pci.alerte.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.alerte.application.commande.ReprendrePortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ReprendrePortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implémente le port publié en déléguant au cas d'utilisation, dans une transaction par portage (ST-47, R-7) : une reprise
 * interrompue garde les portages déjà repris, que la relance compte comme doublons.
 */
@Component
public class RepriseDePortagesAdaptateur implements RepriseDePortages {

    private final ReprendrePortageGestionnaire reprise;

    public RepriseDePortagesAdaptateur(ReprendrePortageGestionnaire reprise) {
        this.reprise = reprise;
    }

    /** Transaction propre à chaque portage (R-7), même si l'appelant en a ouvert une : un refus n'annule pas les portages repris. */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public IssueReprisePortageVue reprendre(LocataireId locataire, PortageReprisVue portage) {
        return reprise.traiter(new ReprendrePortageCommande(locataire, portage));
    }
}
