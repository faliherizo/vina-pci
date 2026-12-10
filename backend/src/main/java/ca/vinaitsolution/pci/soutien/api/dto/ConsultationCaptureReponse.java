package ca.vinaitsolution.pci.soutien.api.dto;

import java.time.Instant;

/** Lecture de la capture par le soutien de l'éditeur, montrée au demandeur (ADR 0060, transparence). */
public record ConsultationCaptureReponse(Instant consulteeLe) {
}
