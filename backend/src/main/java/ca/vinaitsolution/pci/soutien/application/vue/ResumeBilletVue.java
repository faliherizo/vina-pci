package ca.vinaitsolution.pci.soutien.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Billet dans une liste (ST-68) : échéance de l'étape en cours, retard ; code du tenant pour la seule console. */
public record ResumeBilletVue(UUID id, UUID locataireId, String titre, String priorite, String statut, Instant creeLe, Instant echeance,
                              boolean estEnRetard, Optional<String> locataireCode) {

    public ResumeBilletVue avecCode(String code) {
        return new ResumeBilletVue(id, locataireId, titre, priorite, statut, creeLe, echeance, estEnRetard, Optional.of(code));
    }

    @Override
    public String toString() {
        return "ResumeBilletVue[" + id + ", " + priorite + ", " + statut + "]";
    }
}
