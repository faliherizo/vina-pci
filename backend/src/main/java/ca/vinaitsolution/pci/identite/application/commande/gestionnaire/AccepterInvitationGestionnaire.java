package ca.vinaitsolution.pci.identite.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.identite.application.commande.AccepterInvitationCommande;
import ca.vinaitsolution.pci.identite.application.port.GenerateurInvitation;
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
    private final GenerateurInvitation codes;
    private final Services services;

    /** Identifiants et horloge injectés. */
    public record Services(GenerateurIdentifiant generateur, Horloge horloge) {
    }

    public AccepterInvitationGestionnaire(InvitationRepository invitations, IdentiteExterneRepository identites, GenerateurInvitation codes,
                                          Services services) {
        this.invitations = invitations;
        this.identites = identites;
        this.codes = codes;
        this.services = services;
    }

    @ModificationConfiguration(domaine = "identite.invitation.accepter")
    public IdentiteExterneId traiter(AccepterInvitationCommande commande) {
        InvitationRattachement invitation = invitations.parEmpreinte(commande.locataire(), codes.empreinte(commande.code()))
                .filter(trouvee -> !trouvee.estExpiree(services.horloge().maintenant())).orElseThrow(InvitationInvalide::new);
        if (!invitations.consommer(invitation)) {
            throw new InvitationInvalide();
        }
        IdentiteExterne identite = new IdentiteExterne(new IdentiteExterneId(services.generateur().nouveau()), commande.locataire(),
                invitation.utilisateur(), commande.reference());
        identites.ajouter(identite);
        return identite.id();
    }
}
