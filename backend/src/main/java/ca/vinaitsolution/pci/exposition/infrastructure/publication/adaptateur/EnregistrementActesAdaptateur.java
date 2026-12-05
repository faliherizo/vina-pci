package ca.vinaitsolution.pci.exposition.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.RecevoirActesCommande;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.RecevoirActesGestionnaire;
import ca.vinaitsolution.pci.exposition.application.port.EnregistrementActes;
import ca.vinaitsolution.pci.exposition.application.vue.ActesRecusVue;
import org.springframework.stereotype.Component;

/** Implémente le port publié en déléguant au cas d'utilisation de réception des actes (ST-46). */
@Component
public class EnregistrementActesAdaptateur implements EnregistrementActes {

    private final RecevoirActesGestionnaire reception;

    public EnregistrementActesAdaptateur(RecevoirActesGestionnaire reception) {
        this.reception = reception;
    }

    @Override
    public int enregistrer(LocataireId locataire, ActesRecusVue actes) {
        return reception.traiter(new RecevoirActesCommande(locataire, actes));
    }
}
