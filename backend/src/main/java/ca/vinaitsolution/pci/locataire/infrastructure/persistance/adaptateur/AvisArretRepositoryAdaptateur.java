package ca.vinaitsolution.pci.locataire.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.locataire.application.port.AvisArretLecture;
import ca.vinaitsolution.pci.locataire.application.vue.AvisArretVue;
import ca.vinaitsolution.pci.locataire.domaine.entite.AvisArret;
import ca.vinaitsolution.pci.locataire.domaine.exception.AvisArretIntrouvable;
import ca.vinaitsolution.pci.locataire.domaine.port.AvisArretRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.AvisArretId;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.depot.AvisArretDepot;
import ca.vinaitsolution.pci.locataire.infrastructure.persistance.mappeur.AvisArretMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Avis d'arrêt de la console sur Spring Data JPA (ADR 0009, ADR 0039), en portée plateforme (ADR 0011). */
@Repository
public class AvisArretRepositoryAdaptateur implements AvisArretRepository, AvisArretLecture {

    private static final Sort PLUS_RECENTS = Sort.by(Sort.Order.desc("debut"), Sort.Order.asc("avisArretId"));

    private final AvisArretDepot depot;
    private final EntityManager entites;
    private final PorteePlateforme portee;

    public AvisArretRepositoryAdaptateur(AvisArretDepot depot, EntityManager entites, PorteePlateforme portee) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(AvisArret avis) {
        portee.appliquer();
        entites.persist(AvisArretMappeur.enregistrement(avis));
    }

    @Override
    @Transactional
    public void mettreAJour(AvisArret avis) {
        portee.appliquer();
        depot.findById(avis.id().valeur()).orElseThrow(AvisArretIntrouvable::new).retirer(avis.retireLe().orElse(null));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<AvisArret> charger(AvisArretId id) {
        portee.appliquer();
        return depot.findById(id.valeur()).map(AvisArretMappeur::avis);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AvisArretVue> lister(Pagination pagination) {
        portee.appliquer();
        org.springframework.data.domain.Page<AvisArretVue> page = depot.findAll(
                PageRequest.of(pagination.page() - 1, pagination.taille(), PLUS_RECENTS)).map(AvisArretMappeur::vue);
        return new Page<>(page.getContent(), pagination.page(), pagination.taille(), page.getTotalElements());
    }
}
