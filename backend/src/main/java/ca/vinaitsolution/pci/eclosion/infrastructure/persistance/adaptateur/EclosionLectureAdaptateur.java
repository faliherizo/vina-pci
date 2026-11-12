package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.eclosion.application.port.EclosionLecture;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.depot.EclosionDepot;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa.EclosionJpa;
import ca.vinaitsolution.pci.eclosion.infrastructure.persistance.mappeur.EclosionPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
public class EclosionLectureAdaptateur implements EclosionLecture {

    private final EclosionDepot depot;
    private final PorteeLocataire portee;

    public EclosionLectureAdaptateur(EclosionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EclosionVue> eclosions(LocataireId locataire, FiltreEclosions filtre, Pagination pagination) {
        portee.appliquer(locataire);
        if (filtre.visibles().filter(Set::isEmpty).isPresent()) {
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        }
        org.springframework.data.domain.Page<EclosionVue> page = page(locataire.valeur(), filtre,
                PageRequest.of(pagination.page() - 1, pagination.taille())).map(EclosionPersistanceMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    private org.springframework.data.domain.Page<EclosionJpa> page(UUID locataire, FiltreEclosions filtre, PageRequest demande) {
        if (filtre.visibles().isEmpty()) {
            return filtre.estOuverte() ? depot.findByLocataireIdAndFinIsNullOrderByDebutDescIdAsc(locataire, demande)
                    : depot.findByLocataireIdOrderByDebutDescIdAsc(locataire, demande);
        }
        return depot.visibles(locataire, filtre.visibles().get().stream().map(InstallationRef::valeur).toList(), filtre.estOuverte(),
                demande);
    }
}
