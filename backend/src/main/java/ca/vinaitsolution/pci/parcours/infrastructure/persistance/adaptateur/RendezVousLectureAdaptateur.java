package ca.vinaitsolution.pci.parcours.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresRendezVousAttendus;
import ca.vinaitsolution.pci.parcours.application.port.RendezVousLecture;
import ca.vinaitsolution.pci.parcours.application.vue.RendezVousAttenduVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.RendezVousDepot;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.mappeur.RendezVousPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/** Porteurs attendus en clinique (ST-51), lus par Spring Data JPA dans la portée du tenant. */
@Repository
public class RendezVousLectureAdaptateur implements RendezVousLecture {

    private final RendezVousDepot depot;
    private final PorteeLocataire portee;

    public RendezVousLectureAdaptateur(RendezVousDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RendezVousAttenduVue> attendus(LocataireId locataire, CriteresRendezVousAttendus criteres) {
        Pagination pagination = criteres.pagination();
        if (criteres.installations().filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        portee.appliquer(locataire);
        PageRequest demande = PageRequest.of(pagination.page() - 1, pagination.taille());
        LocalDateTime apartir = criteres.aPartirDu().atStartOfDay();
        org.springframework.data.domain.Page<RendezVousAttenduVue> page = criteres.installations()
                .map(installations -> depot.attendusDans(locataire.valeur(), apartir, installations, demande))
                .orElseGet(() -> depot.attendus(locataire.valeur(), apartir, demande))
                .map(RendezVousPersistanceMappeur::attendu);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }
}
