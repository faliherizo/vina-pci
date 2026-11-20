package ca.vinaitsolution.pci.parcours.api.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/** Séjour de la liste d'une installation (ST-16 a) : lien vers la fiche par {@code patientId}, aucun nom ni identifiant du patient. */
public record SejourListeReponse(UUID id, UUID patientId, String numeroVisite, LocalDateTime admisLe, LocalDateTime sortiLe, long dureeJours,
                                 SejourReponse.CliniqueReponse clinique) {
}
