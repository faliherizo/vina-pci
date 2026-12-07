package ca.vinaitsolution.pci.precaution.infrastructure.persistance.adaptateur;

import java.util.UUID;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.precaution.application.port.PrecautionLecture;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionVue;
import ca.vinaitsolution.pci.precaution.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.precaution.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot.OrigineRepriseDepot;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.depot.PrecautionDepot;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.OrigineRepriseJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa.PrecautionJpa;
import ca.vinaitsolution.pci.precaution.infrastructure.persistance.mappeur.PrecautionPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class PrecautionLectureAdaptateur implements PrecautionLecture {

    private final PrecautionDepot depot;
    private final OrigineRepriseDepot origines;
    private final PorteeLocataire portee;

    public PrecautionLectureAdaptateur(PrecautionDepot depot, OrigineRepriseDepot origines, PorteeLocataire portee) {
        this.depot = depot;
        this.origines = origines;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PrecautionVue> precautions(LocataireId locataire, List<PatientRef> dossiers, Optional<Set<InstallationRef>> visibles,
                                           Pagination pagination) {
        portee.appliquer(locataire);
        PageRequest demande = PageRequest.of(pagination.page() - 1, pagination.taille());
        List<UUID> patients = dossiers.stream().map(PatientRef::valeur).toList();
        if (visibles.filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        org.springframework.data.domain.Page<PrecautionJpa> page = visibles
                .map(installations -> depot.findByLocataireIdAndPatientIdInAndInstallationIdInOrderByDebutDescIdAsc(
                        locataire.valeur(), patients, installations.stream().map(InstallationRef::valeur).toList(), demande))
                .orElseGet(() -> depot.findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(locataire.valeur(), patients,
                        demande));
        Map<UUID, OrigineRepriseJpa> parPrecaution = origines.findByLocataireIdAndIdIn(locataire.valeur(),
                page.getContent().stream().map(PrecautionJpa::id).toList()).stream()
                .collect(Collectors.toMap(OrigineRepriseJpa::id, Function.identity()));
        List<PrecautionVue> vues = page.getContent().stream()
                .map(jpa -> PrecautionPersistanceMappeur.vue(jpa, Optional.ofNullable(parPrecaution.get(jpa.id())))).toList();
        return new Page<>(vues, pagination.page(), pagination.taille(), page.getTotalElements());
    }
}
