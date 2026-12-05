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
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.sql.InterventionsSql;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Ventilation par intervention sur PostgreSQL (ST-21, Spring Data JPA, ADR 0009 et 0033), dans la portée du tenant (RLS) : codes
 * seulement, nommés par {@code NommageChirurgiensGestionnaire} (ST-37).
 */
@Repository
public class VentilationInterventionsAdaptateur implements VentilationInterventions {

    private final ExpositionDepot depot;
    private final JdbcClient jdbc;
    private final PorteeLocataire portee;

    public VentilationInterventionsAdaptateur(ExpositionDepot depot, JdbcClient jdbc, PorteeLocataire portee) {
        this.depot = depot;
        this.jdbc = jdbc;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<UUID, ValeurInterventionVue> attribuer(LocataireId locataire, AttributionInterventionsVue demande) {
        if (demande.cas().isEmpty()) {
            return Map.of();
        }
        portee.appliquer(locataire);
        Set<UUID> patients = demande.cas().stream().map(CasAttribuableVue::patientId).collect(Collectors.toSet());
        LocalDate premier = demande.cas().stream().map(CasAttribuableVue::debut).min(Comparator.naturalOrder()).orElseThrow();
        List<Exposition> candidates = depot.candidates(locataire.valeur(), demande.typeId(), patients,
                premier.minusDays(AttributionIntervention.FENETRE_JOURS)).stream().map(ExpositionPersistanceMappeur::exposition).toList();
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
        String requete = AxeInterventionVue.CHIRURGIEN.equals(axe) ? InterventionsSql.PAR_CHIRURGIEN : InterventionsSql.PAR_TYPE_CHIRURGIE;
        return jdbc.sql(requete).param("locataire", locataire.valeur()).param("type", periode.typeId())
                .param("installation", periode.installationId()).param("debut", periode.debut()).param("fin", periode.fin())
                .query((ligne, rang) -> new CompteInterventionsVue(ValeurInterventionMappeur.valeur(ligne.getString("code"),
                        Optional.empty()), ligne.getLong("nombre"))).list();
    }
}
