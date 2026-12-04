package ca.vinaitsolution.pci.mortalite.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.RecevoirDecesCommande;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RecevoirDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.port.EnregistrementDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import org.springframework.stereotype.Component;

/** Implémente le port publié en déléguant au cas d'utilisation de réception (ST-34). */
@Component
public class EnregistrementDecesAdaptateur implements EnregistrementDeces {

    private final RecevoirDecesGestionnaire reception;

    public EnregistrementDecesAdaptateur(RecevoirDecesGestionnaire reception) {
        this.reception = reception;
    }

    @Override
    public boolean signaler(LocataireId locataire, DecesSignaleVue signale) {
        return reception.traiter(new RecevoirDecesCommande(locataire, signale));
    }
}
