package ca.vinaitsolution.pci.identite.api.dto;

import java.util.UUID;

public record UtilisateurReponse(UUID id, String sujet, String nomAffiche, boolean estActif) {
}
