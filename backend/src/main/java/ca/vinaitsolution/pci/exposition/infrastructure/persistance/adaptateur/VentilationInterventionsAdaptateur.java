package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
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
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ExpositionDepot;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.mappeur.ExpositionPersistanceMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Ventilation par intervention (ST-21, Spring Data JPA, ADR 0009 et 0033 ; JPQL portable, ST-70 d), dans la portée du tenant : codes
 * seulement, nommés par {@code NommageChirurgiensGestionnaire} (ST-37). Les candidates sont lues par lots de {@value #LOT} patients :
 * SQL Server n'accepte pas plus de 2 100 paramètres par requête.
 */
@Repository
public class VentilationInterventionsAdaptateur implements VentilationInterventions {

    static final int LOT = 1_000;

    private final ExpositionDepot depot;
    private final PorteeLocataire portee;

    public VentilationInterventionsAdaptateur(ExpositionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, ValeurInterventionVue> attribuer(LocataireId locataire, AttributionInterventionsVue demande) {
        if (demande.cas().isEmpty()) {
            return Map.of();
        }
        portee.appliquer(locataire);
        List<UUID> patients = demande.cas().stream().map(CasAttribuableVue::patientId).distinct().toList();
        LocalDate depuis = demande.cas().stream().map(CasAttribuableVue::debut).min(Comparator.naturalOrder()).orElseThrow()
                .minusDays(AttributionIntervention.FENETRE_JOURS);
        List<Exposition> candidates = IntStream.iterate(0, debut -> debut < patients.size(), debut -> debut + LOT)
                .mapToObj(debut -> depot.candidates(locataire.valeur(), demande.typeId(),
                        patients.subList(debut, Math.min(debut + LOT, patients.size())), depuis))
                .flatMap(List::stream).map(ExpositionPersistanceMappeur::exposition).toList();
        Map<UUID, ValeurInterventionVue> valeurs = new HashMap<>();
        for (CasAttribuableVue cas : demande.cas()) {
            AttributionIntervention.attribuee(candidates, new PatientRef(cas.patientId()), new InstallationRef(cas.installationId()), cas.debut())
                    .flatMap(intervention -> ValeurInterventionMappeur.valeur(intervention.precisions(), demande.axe()))
                    .ifPresent(valeur -> valeurs.put(cas.id(), valeur));
        }
        return valeurs;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteInterventionsVue> interventions(LocataireId locataire, AxeInterventionVue axe, PeriodeInterventionsVue periode) {
        portee.appliquer(locataire);
        List<Object[]> lignes = AxeInterventionVue.CHIRURGIEN.equals(axe) ? depot.parChirurgien(locataire.valeur(), periode)
                : depot.parTypeChirurgie(locataire.valeur(), periode);
        return lignes.stream().map(ligne -> new CompteInterventionsVue(ValeurInterventionMappeur.valeur((String) ligne[0], Optional.empty()),
                (Long) ligne[1])).toList();
    }
}
