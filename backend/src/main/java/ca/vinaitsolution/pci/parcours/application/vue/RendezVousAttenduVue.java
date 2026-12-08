package ca.vinaitsolution.pci.parcours.application.vue;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Porteur attendu en clinique (ST-51, UI-92) : identifiants internes, début et clinique seulement ; ni nom ni identifiant patient. */
public record RendezVousAttenduVue(UUID id, UUID patientId, UUID installationId, LocalDateTime debut, Optional<String> clinique) {

    public RendezVousAttenduVue {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(installationId, "installationId");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(clinique, "clinique");
    }
}
