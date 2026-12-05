package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.extraction.application.port.ClesExtractionLecture;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.depot.CleExtractionDepot;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.jpa.CleExtractionJpa;
import ca.vinaitsolution.pci.extraction.infrastructure.persistance.mappeur.CleExtractionPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Clés d'une personne (ST-45), paginées, dans la portée du tenant (RLS). */
@Repository
public class ClesExtractionLectureAdaptateur implements ClesExtractionLecture {

    private final CleExtractionDepot depot;
    private final PorteeLocataire portee;

    public ClesExtractionLectureAdaptateur(CleExtractionDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CleExtractionVue> duProprietaire(LocataireId locataire, Acteur proprietaire, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<CleExtractionJpa> lues = depot.duProprietaire(locataire.valeur(), proprietaire.sujet(),
                PageRequest.of(pagination.page() - 1, pagination.taille()));
        return new Page<>(lues.getContent().stream().map(CleExtractionPersistanceMappeur::vue).toList(), pagination.page(),
                pagination.taille(), lues.getTotalElements());
    }
}
