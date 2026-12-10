package ca.vinaitsolution.pci.soutien.api.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Billet en détail (ST-68, CA-3, CA-4), forme plate de la fiche : champs du résumé, contenu, échéances de l'annexe 5 et jalons
 * (absents tant qu'ils ne sont pas atteints), fil, consultations de la capture.
 */
public record BilletReponse(UUID id, String titre, String priorite, String statut, Instant creeLe, Instant echeance,
                            boolean estEnRetard, String locataireCode, String description, String ecran, String demandeur,
                            Instant echeancePriseEnCharge, Instant echeanceResolution, Instant prisEnChargeLe, Instant resoluLe,
                            boolean aCapture, List<MessageReponse> messages, List<ConsultationCaptureReponse> consultationsCapture) {

    public BilletReponse {
        messages = List.copyOf(messages);
        consultationsCapture = List.copyOf(consultationsCapture);
    }

    @Override
    public String toString() {
        return "BilletReponse[" + id + "]";
    }
}
