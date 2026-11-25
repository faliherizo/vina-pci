package ca.vinaitsolution.pci.surveillance.application.vue;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/** Cas d'un patient publié aux autres modules (ST-22) : programme, début et acquisition (NOSOCOMIALE, COMMUNAUTAIRE, INDETERMINEE). */
public record CasPatientVue(UUID casId, UUID patientId, UUID programmeId, LocalDate debut, String acquisition) {

    public CasPatientVue {
        Objects.requireNonNull(casId, "casId");
        Objects.requireNonNull(patientId, "patientId");
        Objects.requireNonNull(programmeId, "programmeId");
        Objects.requireNonNull(debut, "debut");
        Objects.requireNonNull(acquisition, "acquisition");
    }
}
