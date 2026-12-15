package ca.vinaitsolution.pci.retention.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.retention.application.port.ArchiveLecture;
import ca.vinaitsolution.pci.retention.application.vue.ContenuArchiveVue;
import ca.vinaitsolution.pci.retention.application.vue.DocumentArchiveVue;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.DocumentArchiveDepot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa.DocumentArchiveJpa;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Archive du tenant en lecture (MT-08 c) : liste paginée sans contenu, contenu d'un document à la demande. */
@Repository
public class ArchiveLectureAdaptateur implements ArchiveLecture {

    private final DocumentArchiveDepot documents;
    private final PorteeLocataire portee;

    public ArchiveLectureAdaptateur(DocumentArchiveDepot documents, PorteeLocataire portee) {
        this.documents = documents;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentArchiveVue> lister(LocataireId locataire, Optional<String> categorie, Pagination pagination) {
        portee.appliquer(locataire);
        String filtre = categorie.orElse(null);
        long total = documents.denombrer(locataire.valeur(), filtre);
        return new Page<>(documents.page(locataire.valeur(), filtre, PageRequest.of(pagination.page() - 1, pagination.taille())),
                pagination.page(), pagination.taille(), total);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ContenuArchiveVue> contenu(LocataireId locataire, String document) {
        portee.appliquer(locataire);
        return documents.findByLocataireIdAndId(locataire.valeur(), UUID.fromString(document)).map(ArchiveLectureAdaptateur::contenu);
    }

    private static ContenuArchiveVue contenu(DocumentArchiveJpa document) {
        return new ContenuArchiveVue(new DocumentArchiveVue(document.id(), document.famille(), document.categorie(), document.sourceId(),
                document.referenceLe(), document.archiveLe()), document.contenu());
    }
}
