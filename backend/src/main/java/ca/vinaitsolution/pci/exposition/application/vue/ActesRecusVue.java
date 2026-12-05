package ca.vinaitsolution.pci.exposition.application.vue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Actes transmis par un système source (ST-46 : interventions de GIC, séances de Renal insight), en types neutres : patient rapproché,
 * installation du connecteur ou du message, système source, puis chaque acte avec ses codes tels que la source les émet.
 */
public record ActesRecusVue(UUID patientId, UUID installationId, String systemeSource, List<Acte> actes) {

    public ActesRecusVue {
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(installationId, "installationId");
        Objects.requireNonNull(systemeSource, "systemeSource");
        actes = List.copyOf(actes);
    }

    /** Un acte : code de la source, moment, code du chirurgien chez la source (facultatif). */
    public record Acte(String code, LocalDateTime moment, Optional<String> chirurgien) {

        public Acte {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(moment, "moment");
            Objects.requireNonNull(chirurgien, "chirurgien");
        }
    }
}
