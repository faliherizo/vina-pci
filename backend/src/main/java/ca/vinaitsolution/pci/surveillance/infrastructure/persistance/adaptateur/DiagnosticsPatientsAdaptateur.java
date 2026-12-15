package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.DiagnosticsPatients;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasDepot;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Cas des patients publiés au module mortalite (ST-22 ; ST-70 d), en JPQL sous la portée du tenant. Les patients sont lus par lots de
 * {@value #LOT} (SQL Server n'accepte pas plus de 2 100 paramètres par requête), chaque lot borné, puis fusionnés dans l'ordre du port :
 * patient (forme textuelle de l'identifiant, ordre de PostgreSQL), début du plus récent au plus ancien, identifiant du cas.
 */
@Repository
public class DiagnosticsPatientsAdaptateur implements DiagnosticsPatients {

    static final int LOT = 1_000;
    private static final Comparator<CasPatientVue> ORDRE = Comparator.comparing((CasPatientVue cas) -> cas.patientId().toString())
            .thenComparing(Comparator.comparing(CasPatientVue::debut).reversed()).thenComparing(cas -> cas.casId().toString());

    private final CasDepot depot;
    private final PorteeLocataire portee;

    public DiagnosticsPatientsAdaptateur(CasDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CasPatientVue> cas(LocataireId locataire, Set<UUID> patients, Periode periode, int borne) {
        if (patients.isEmpty()) {
            return List.of();
        }
        portee.appliquer(locataire);
        List<UUID> tries = patients.stream().sorted(Comparator.comparing(UUID::toString)).toList();
        return IntStream.iterate(0, debut -> debut < tries.size(), debut -> debut + LOT)
                .mapToObj(debut -> depot.casDesPatients(locataire.valeur(), tries.subList(debut, Math.min(debut + LOT, tries.size())),
                        periode, Limit.of(borne)))
                .flatMap(List::stream).sorted(ORDRE).limit(borne).toList();
    }
}
