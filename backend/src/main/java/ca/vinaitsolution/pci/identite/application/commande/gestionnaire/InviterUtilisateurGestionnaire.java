package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.identite.application.commande.InviterUtilisateurCommande;
import ca.vinaitsolution.pci.identite.application.port.GenerateurInvitation;
import ca.vinaitsolution.pci.identite.application.vue.InvitationEmiseVue;
import ca.vinaitsolution.pci.identite.domaine.entite.InvitationRattachement;
import ca.vinaitsolution.pci.identite.domaine.entite.Utilisateur;
import ca.vinaitsolution.pci.identite.domaine.exception.UtilisateurIntrouvable;
import ca.vinaitsolution.pci.identite.domaine.port.InvitationRepository;
import ca.vinaitsolution.pci.identite.domaine.port.UtilisateurRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.CodeInvitation;

/** Émet l'invitation d'un compte à rattacher son identité externe (MT-12, CA-8) ; le code n'est rendu qu'ici. */
public class InviterUtilisateurGestionnaire {

    private final UtilisateurRepository utilisateurs;
    private final InvitationRepository invitations;
    private final GenerateurInvitation generateur;
    private final Horloge horloge;

    public InviterUtilisateurGestionnaire(UtilisateurRepository utilisateurs, InvitationRepository invitations,
                                          GenerateurInvitation generateur, Horloge horloge) {
        this.utilisateurs = utilisateurs;
        this.invitations = invitations;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    @ModificationConfiguration(domaine = "identite.invitation.emettre", objet = "utilisateur")
    public InvitationEmiseVue traiter(InviterUtilisateurCommande commande) {
        Utilisateur utilisateur = utilisateurs.charger(commande.locataire(), commande.utilisateur())
                .orElseThrow(UtilisateurIntrouvable::new);
        CodeInvitation code = generateur.nouveau();
        InvitationRattachement invitation = InvitationRattachement.emettre(utilisateur, generateur.empreinte(code), horloge.maintenant());
        invitations.ajouter(invitation);
        return new InvitationEmiseVue(code.reveler(), invitation.expireLe());
    }
}
