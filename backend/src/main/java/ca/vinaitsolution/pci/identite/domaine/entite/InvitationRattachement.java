package ca.vinaitsolution.pci.identite.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.domaine.valeur.CodeInvitation;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/** Invitation d'un compte à rattacher une identité externe : usage unique, durée limitée, empreinte seule conservée (ADR 0036). */
public record InvitationRattachement(LocataireId locataire, UtilisateurId utilisateur, String empreinte, Instant expireLe) {

    private static final Duration DUREE = Duration.ofHours(72);

    public InvitationRattachement {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(utilisateur, "utilisateur");
        Objects.requireNonNull(empreinte, "empreinte");
        Objects.requireNonNull(expireLe, "expireLe");
    }

    public static InvitationRattachement emettre(Utilisateur utilisateur, CodeInvitation code, Instant maintenant) {
        return new InvitationRattachement(utilisateur.locataire(), utilisateur.id(), code.empreinte(), maintenant.plus(DUREE));
    }

    public boolean estExpiree(Instant maintenant) {
        return !maintenant.isBefore(expireLe);
    }
}
