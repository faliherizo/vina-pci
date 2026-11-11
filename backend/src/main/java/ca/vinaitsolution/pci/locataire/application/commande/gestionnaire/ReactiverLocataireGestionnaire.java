package ca.vinaitsolution.pci.locataire.application.commande.gestionnaire;

import ca.vinaitsolution.pci.locataire.application.commande.ReactiverLocataireCommande;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.exception.LocataireIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;

/** Réactive un tenant suspendu (MT-01, CA-3) : effet à la requête suivante. */
public class ReactiverLocataireGestionnaire {

    private final LocataireRepository locataires;

    public ReactiverLocataireGestionnaire(LocataireRepository locataires) {
        this.locataires = locataires;
    }

    public void traiter(ReactiverLocataireCommande commande) {
        Locataire locataire = locataires.charger(commande.locataire()).orElseThrow(LocataireIntrouvable::new);
        locataire.reactiver();
        locataires.mettreAJour(locataire);
    }
}
