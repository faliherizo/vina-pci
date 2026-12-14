package ca.vinaitsolution.pci.audit.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.audit.application.critere.CriteresConsultations;
import ca.vinaitsolution.pci.audit.application.port.ConsultationLecture;
import ca.vinaitsolution.pci.audit.application.vue.ConsultationVue;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.ConsultationSensibleDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.ConsultationSensibleJpa;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/** Journal des consultations sensibles (MT-09 c), sous l'isolement du tenant ; jours convertis au fuseau de l'horloge. */
@Repository
public class ConsultationLectureAdaptateur implements ConsultationLecture {

    private static final Sort PLUS_RECENTES = Sort.by(Sort.Order.desc("horodatage"), Sort.Order.asc("id"));

    private final ConsultationSensibleDepot depot;
    private final PorteeLocataire portee;
    private final Clock horloge;

    public ConsultationLectureAdaptateur(ConsultationSensibleDepot depot, PorteeLocataire portee, Clock horloge) {
        this.depot = depot;
        this.portee = portee;
        this.horloge = horloge;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConsultationVue> lister(LocataireId locataire, CriteresConsultations criteres, Pagination pagination) {
        portee.appliquer(locataire);
        Specification<ConsultationSensibleJpa> filtre = egal("locataireId", locataire.valeur())
                .and(criteres.acteur().map(acteur -> egal("acteur", acteur)).orElse(Specification.unrestricted()))
                .and(criteres.debut().map(debut -> depuis(debut(debut))).orElse(Specification.unrestricted()))
                .and(criteres.fin().map(fin -> avant(debut(fin.plusDays(1)))).orElse(Specification.unrestricted()));
        var lues = depot.findAll(filtre, PageRequest.of(pagination.page() - 1, pagination.taille(), PLUS_RECENTES));
        return new Page<>(lues.stream().map(ConsultationLectureAdaptateur::vue).toList(), pagination.page(), pagination.taille(),
                lues.getTotalElements());
    }

    private Instant debut(LocalDate jour) {
        return jour.atStartOfDay(horloge.getZone()).toInstant();
    }

    private static Specification<ConsultationSensibleJpa> egal(String attribut, Object valeur) {
        return (racine, requete, criteres) -> criteres.equal(racine.get(attribut), valeur);
    }

    private static Specification<ConsultationSensibleJpa> depuis(Instant instant) {
        return (racine, requete, criteres) -> criteres.greaterThanOrEqualTo(racine.get("horodatage"), instant);
    }

    private static Specification<ConsultationSensibleJpa> avant(Instant instant) {
        return (racine, requete, criteres) -> criteres.lessThan(racine.get("horodatage"), instant);
    }

    private static ConsultationVue vue(ConsultationSensibleJpa ligne) {
        ConsultationSensibleJpa.Detail detail = ligne.detail();
        return new ConsultationVue(ligne.id(), detail.acteur(), detail.nature(), detail.patientId(), detail.elementId(),
                Optional.ofNullable(detail.motif()), detail.horodatage());
    }
}
