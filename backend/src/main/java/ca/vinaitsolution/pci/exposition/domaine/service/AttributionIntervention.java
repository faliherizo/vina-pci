package ca.vinaitsolution.pci.exposition.domaine.service;

import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

/**
 * Attribution d'un cas à une intervention (ST-21, ADR 0033) : l'intervention la plus récente du même patient, dans la même installation,
 * commencée au plus {@link #FENETRE_JOURS} jours avant le début du cas (le jour même compris).
 */
public final class AttributionIntervention {

    public static final int FENETRE_JOURS = 30;

    private AttributionIntervention() {
    }

    public static Optional<Exposition> attribuee(Collection<Exposition> interventions, PatientRef patient, InstallationRef installation,
                                                 LocalDate debutCas) {
        LocalDate ouverture = debutCas.minusDays(FENETRE_JOURS);
        return interventions.stream().filter(intervention -> intervention.declaration().patient().equals(patient)
                        && intervention.declaration().installation().equals(installation)
                        && !intervention.declaration().debut().toLocalDate().isBefore(ouverture)
                        && !intervention.declaration().debut().toLocalDate().isAfter(debutCas))
                .max(Comparator.comparing((Exposition intervention) -> intervention.declaration().debut())
                        .thenComparing(intervention -> intervention.id().valeur().toString()));
    }
}
