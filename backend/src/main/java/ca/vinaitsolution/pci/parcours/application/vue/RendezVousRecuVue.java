package ca.vinaitsolution.pci.parcours.application.vue;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Rendez-vous reçu d'un système source, publié au module integration (ST-51) : patient rapproché, installation, identité chez la
 * source, début, clinique, annulation ({@code S15}) et décision du module appelant : le patient est-il porteur ou sous précautions
 * à la réception ? Types neutres seulement.
 */
public record RendezVousRecuVue(UUID patientId, UUID installationId, Source source, LocalDateTime debut, Optional<String> clinique,
                                boolean estAnnule, boolean estASignaler) {

    /** Système source (code du connecteur) et identifiant du rendez-vous chez lui (SCH-2). */
    public record Source(String systeme, String identifiant) {

        public Source {
            Objects.requireNonNull(systeme, "systeme");
            Objects.requireNonNull(identifiant, "identifiant");
        }
    }

    public RendezVousRecuVue {
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(installationId, "installationId");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(clinique, "clinique");
    }
}
