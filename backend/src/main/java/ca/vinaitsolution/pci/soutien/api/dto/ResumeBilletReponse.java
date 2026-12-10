package ca.vinaitsolution.pci.soutien.api.dto;

import java.time.Instant;
import java.util.UUID;

/** Billet dans une liste : échéance de l'étape en cours et retard ; code du tenant pour la seule console (sinon absent). */
public record ResumeBilletReponse(UUID id, String titre, String priorite, String statut, Instant creeLe, Instant echeance,
                                  boolean estEnRetard, String locataireCode) {

    @Override
    public String toString() {
        return "ResumeBilletReponse[" + id + "]";
    }
}
