package ca.vinaitsolution.pci.locataire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.locataire.application.commande.RetirerAvisArretCommande;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;

/** Retire un avis d'arrêt planifié (ST-41, règle 6) : il quitte aussitôt le bandeau des tenants visés. */
public class RetirerAvisArretGestionnaire {

    private final AvisArretRepository avis;
    private final Horloge horloge;

    public RetirerAvisArretGestionnaire(AvisArretRepository avis, Horloge horloge) {
        this.avis = avis;
        this.horloge = horloge;
    }

    public void traiter(RetirerAvisArretCommande commande) {
        AvisArret retire = avis.charger(commande.avis()).orElseThrow(AvisArretIntrouvable::new);
        retire.retirer(horloge.maintenant());
        avis.mettreAJour(retire);
    }
}
