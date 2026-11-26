package ca.vinaitsolution.pci.identite.api.dto;

import java.time.Instant;

/** Code d'invitation, rendu une seule fois. */
public record InvitationReponse(String code, Instant expireLe) {
}
