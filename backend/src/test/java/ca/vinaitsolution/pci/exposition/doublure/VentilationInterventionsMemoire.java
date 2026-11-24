package ca.vinaitsolution.pci.exposition.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.mappeur.ValeurInterventionMappeur;
import ca.vinaitsolution.pci.exposition.application.port.VentilationInterventions;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CasAttribuableVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.service.AttributionIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Ventilation par intervention en mémoire, lue sur une {@link ExpositionMemoire} : même contrat que l'adaptateur PostgreSQL. */
public final class VentilationInterventionsMemoire implements VentilationInterventions {

    private final ExpositionMemoire expositions;

    public VentilationInterventionsMemoire(ExpositionMemoire expositions) {
        this.expositions = expositions;
    }

    @Override
    public Map<UUID, ValeurInterventionVue> attribuer(LocataireId locataire, AttributionInterventionsVue demande) {
        List<Exposition> candidates = expositions.toutes().stream().filter(exposition -> exposition.locataire().equals(locataire)
                && exposition.declaration().type().valeur().equals(demande.typeId())).toList();
        Map<UUID, ValeurInterventionVue> valeurs = new HashMap<>();
        for (CasAttribuableVue cas : demande.cas()) {
            AttributionIntervention.attribuee(candidates, new PatientRef(cas.patientId()), new InstallationRef(cas.installationId()), cas.debut())
                    .flatMap(intervention -> ValeurInterventionMappeur.valeur(intervention.precisions(), demande.axe()))
                    .ifPresent(valeur -> valeurs.put(cas.id(), valeur));
        }
        return valeurs;
    }

    @Override
    public List<CompteInterventionsVue> interventions(LocataireId locataire, AxeInterventionVue axe, PeriodeInterventionsVue periode) {
        Map<String, List<ValeurInterventionVue>> parCle = expositions.toutes().stream().filter(exposition -> exposition.locataire().equals(locataire)
                        && exposition.declaration().type().valeur().equals(periode.typeId())
                        && exposition.declaration().installation().valeur().equals(periode.installationId()) && dans(exposition, periode))
                .flatMap(exposition -> ValeurInterventionMappeur.valeur(exposition.precisions(), axe).stream())
                .collect(Collectors.groupingBy(ValeurInterventionVue::cle));
        return parCle.values().stream().map(valeurs -> new CompteInterventionsVue(ValeurInterventionMappeur.valeur(valeurs.getFirst().code(),
                valeurs.stream().map(ValeurInterventionVue::nom).flatMap(Optional::stream).max(Comparator.naturalOrder())), valeurs.size())).toList();
    }

    private static boolean dans(Exposition exposition, PeriodeInterventionsVue periode) {
        LocalDate debut = exposition.declaration().debut().toLocalDate();
        return !debut.isBefore(periode.debut()) && !debut.isAfter(periode.fin());
    }
}
