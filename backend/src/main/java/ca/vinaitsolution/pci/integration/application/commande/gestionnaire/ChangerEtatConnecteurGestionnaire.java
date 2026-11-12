package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.integration.application.commande.ChangerEtatConnecteurCommande;
import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.ConnecteurIntrouvable;
import ca.vinaitsolution.pci.integration.domaine.port.ConnecteurRepository;

/** Désactive (tout message refusé, CA-8) ou réactive un connecteur du tenant. */
public class ChangerEtatConnecteurGestionnaire {

    private final ConnecteurRepository connecteurs;

    public ChangerEtatConnecteurGestionnaire(ConnecteurRepository connecteurs) {
        this.connecteurs = connecteurs;
    }

    @ModificationConfiguration(domaine = "integration.connecteur.changer-etat", objet = "connecteur")
    public void traiter(ChangerEtatConnecteurCommande commande) {
        Connecteur connecteur = connecteurs.charger(commande.locataire(), commande.connecteur())
                .orElseThrow(ConnecteurIntrouvable::new);
        if (commande.actif()) {
            connecteur.reactiver();
        } else {
            connecteur.desactiver();
        }
        connecteurs.mettreAJour(connecteur);
    }
}
