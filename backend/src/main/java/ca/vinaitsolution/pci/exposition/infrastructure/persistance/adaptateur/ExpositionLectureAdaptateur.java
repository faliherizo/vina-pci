package ca.vinaitsolution.pci.exposition.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.exposition.application.port.ExpositionLecture;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.exposition.application.vue.CumulVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Periode;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ExpositionDepot;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.depot.ParametresExpositionDepot;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.jpa.ExpositionJpa;
import ca.vinaitsolution.pci.exposition.infrastructure.persistance.mappeur.ExpositionPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Lectures du module (fiche patient, cumuls des dénominateurs) et port publié à la surveillance. */
@Repository
public class ExpositionLectureAdaptateur implements ExpositionLecture, RepertoireExpositions {

    /** Tri par la forme textuelle du type, qui reproduit l'ordre des UUID de PostgreSQL sur chaque moteur (ST-70 d). */
    private static final Comparator<CumulVue> PAR_TYPE = Comparator.comparing(cumul -> cumul.typeId().toString());

    private final ExpositionDepot expositions;
    private final ParametresExpositionDepot parametres;
    private final PorteeLocataire portee;

    public ExpositionLectureAdaptateur(ExpositionDepot expositions, ParametresExpositionDepot parametres, PorteeLocataire portee) {
        this.expositions = expositions;
        this.parametres = parametres;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ExpositionVue> duPatient(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<ExpositionVue> page = expositions.findByLocataireIdAndPatientIdInOrderByDebutDescIdAsc(
                locataire.valeur(), dossiers.stream().map(PatientRef::valeur).toList(), PageRequest.of(pagination.page() - 1, pagination.taille()))
                .map(ExpositionPersistanceMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CumulVue> cumuls(LocataireId locataire, InstallationRef installation, Periode periode) {
        portee.appliquer(locataire);
        return expositions.cumuls(locataire.valeur(), installation.valeur(), periode.debut(), periode.fin().plusDays(1)).stream()
                .map(ligne -> new CumulVue((UUID) ligne[0], ((Number) ligne[1]).longValue(), ((Number) ligne[2]).longValue()))
                .sorted(PAR_TYPE).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<String> catalogueTypes(LocataireId locataire) {
        portee.appliquer(locataire);
        return parametres.findById(locataire.valeur()).flatMap(jpa -> Optional.ofNullable(jpa.catalogueTypesId()))
                .map(UUID::toString);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpositionObservee> commenceesAvant(LocataireId locataire, String patientId, LocalDateTime moment) {
        portee.appliquer(locataire);
        return expositions.findByLocataireIdAndPatientIdAndDebutLessThanEqualOrderByDebutDescIdAsc(locataire.valeur(),
                UUID.fromString(patientId), moment, PageRequest.of(0, BORNE)).stream()
                .map(ExpositionLectureAdaptateur::observee).toList();
    }

    private static ExpositionObservee observee(ExpositionJpa jpa) {
        return new ExpositionObservee(jpa.typeId(), jpa.debut(), Optional.ofNullable(jpa.fin()));
    }
}
