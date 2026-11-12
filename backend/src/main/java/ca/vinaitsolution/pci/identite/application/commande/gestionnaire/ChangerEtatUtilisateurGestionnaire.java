package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.identite.application.commande.DesactiverUtilisateurCommande;
import ca.vinaitsolution.pci.identite.application.commande.ReactiverUtilisateurCommande;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.exception.UtilisateurIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;

/** Désactive (aucune permission dès la requête suivante, CA-4) ou réactive un utilisateur du tenant. */
public class ChangerEtatUtilisateurGestionnaire {

    private final UtilisateurRepository utilisateurs;

    public ChangerEtatUtilisateurGestionnaire(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @ModificationConfiguration(domaine = "identite.utilisateur.desactiver", objet = "utilisateur")
    public void traiter(DesactiverUtilisateurCommande commande) {
        Utilisateur utilisateur = utilisateurs.charger(commande.locataire(), commande.utilisateur())
                .orElseThrow(UtilisateurIntrouvable::new);
        utilisateur.desactiver();
        utilisateurs.mettreAJour(utilisateur);
    }

    @ModificationConfiguration(domaine = "identite.utilisateur.reactiver", objet = "utilisateur")
    public void traiter(ReactiverUtilisateurCommande commande) {
        Utilisateur utilisateur = utilisateurs.charger(commande.locataire(), commande.utilisateur())
                .orElseThrow(UtilisateurIntrouvable::new);
        utilisateur.reactiver();
        utilisateurs.mettreAJour(utilisateur);
    }
}
