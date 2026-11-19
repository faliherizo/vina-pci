package ca.vinaitsolution.pci.alerte.domaine.valeur;

import java.util.List;
import java.util.Objects;

/** Contact d'un patient index (ST-17) : ses expositions, dans l'ordre chronologique, et leur durée totale. */
public record Contact(PatientRef patient, List<Exposition> expositions) {

    public Contact {
        Objects.requireNonNull(patient, "patient");
        expositions = List.copyOf(expositions);
    }

    public long minutes() {
        return expositions.stream().mapToLong(Exposition::minutes).sum();
    }
}
