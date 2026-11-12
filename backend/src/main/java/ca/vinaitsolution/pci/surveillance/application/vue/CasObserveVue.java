package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Cas vu d'un autre module (ST-06) : identifiants internes, programme, installation et date de début ; aucun nom. */
public record CasObserveVue(UUID id, UUID patientId, UUID programmeId, Optional<UUID> installationId, LocalDate debut) {

    public CasObserveVue {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(programmeId, "programmeId");
        Objects.requireNonNull(installationId, "installationId");
        Objects.requireNonNull(debut, "debut");
    }
}
