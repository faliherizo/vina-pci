package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.identite.application.commande.AccepterInvitationCommande;
import ca.vinaitsolution.pci.identite.domaine.entite.IdentiteExterne;
import ca.vinaitsolution.pci.identite.domaine.entite.InvitationRattachement;
import ca.vinaitsolution.pci.identite.domaine.exception.InvitationInvalide;
import ca.vinaitsolution.pci.identite.domaine.port.IdentiteExterneRepository;
import ca.vinaitsolution.pci.identite.domaine.port.InvitationRepository;
import ca.vinaitsolution.pci.identite.domaine.valeur.IdentiteExterneId;

/** Rattache l'identité authentifiée au compte invité (MT-12, CA-8) : usage unique, durée limitée, jamais d'après le courriel. */
public class AccepterInvitationGestionnaire {

    private final InvitationRepository invitations;
    private final IdentiteExterneRepository identites;
    private final GenerateurIdentifiant generateur;
    private final Horloge horloge;

    public AccepterInvitationGestionnaire(InvitationRepository invitations, IdentiteExterneRepository identites,
                                          GenerateurIdentifiant generateur, Horloge horloge) {
        this.invitations = invitations;
        this.identites = identites;
        this.generateur = generateur;
        this.horloge = horloge;
    }

    @ModificationConfiguration(domaine = "identite.invitation.accepter")
    public IdentiteExterneId traiter(AccepterInvitationCommande commande) {
        InvitationRattachement invitation = invitations.parEmpreinte(commande.locataire(), commande.code().empreinte())
                .filter(trouvee -> !trouvee.estExpiree(horloge.maintenant())).orElseThrow(InvitationInvalide::new);
        if (!invitations.consommer(invitation)) {
            throw new InvitationInvalide();
        }
        IdentiteExterne identite = new IdentiteExterne(new IdentiteExterneId(generateur.nouveau()), commande.locataire(),
                invitation.utilisateur(), commande.reference());
        identites.ajouter(identite);
        return identite.id();
    }
}
