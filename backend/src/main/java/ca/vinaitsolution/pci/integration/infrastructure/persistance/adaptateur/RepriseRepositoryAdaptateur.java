package ca.vinaitsolution.pci.integration.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.integration.application.mappeur.RepriseMappeur;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.entite.Reprise;
import ca.vinaitsolution.pci.integration.domaine.port.RepriseRepository;
import ca.vinaitsolution.pci.integration.domaine.valeur.NatureReprise;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;
import ca.vinaitsolution.pci.integration.domaine.valeur.VolumesReprise;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.depot.RejetRepriseDepot;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.depot.RepriseDepot;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa.RejetRepriseJpa;
import ca.vinaitsolution.pci.integration.infrastructure.persistance.jpa.RepriseJpa;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Rapports des reprises sur Spring Data JPA (ADR 0009), dans la portée du tenant (ST-47). */
@Repository
public class RepriseRepositoryAdaptateur implements RepriseRepository, RepriseLecture {

    private final RepriseDepot reprises;
    private final RejetRepriseDepot rejets;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public RepriseRepositoryAdaptateur(RepriseDepot reprises, RejetRepriseDepot rejets, EntityManager entites, PorteeLocataire portee) {
        this.reprises = reprises;
        this.rejets = rejets;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Reprise reprise) {
        portee.appliquer(reprise.locataire());
        UUID locataire = reprise.locataire().valeur();
        UUID id = reprise.id().valeur();
        VolumesReprise volumes = reprise.bilan().volumes();
        entites.persist(new RepriseJpa(new RepriseJpa.Cle(locataire, id), reprise.nature().name(),
                new RepriseJpa.Chargement(reprise.chargement().le(), reprise.chargement().par().sujet(),
                        new RepriseJpa.Portee(reprise.portee().depuis(), reprise.portee().agentsTries())),
                new RepriseJpa.Volumes(volumes.reprises(), volumes.horsProfondeur(), volumes.doublons(), volumes.rejetees())));
        reprise.bilan().rejets().forEach(rejet -> entites.persist(new RejetRepriseJpa(new RejetRepriseJpa.Cle(locataire, id, rejet.ligne()),
                rejet.cause())));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<RepriseVue> reprises(LocataireId locataire, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<RepriseJpa> page = reprises.findByLocataireIdOrderByChargeLeDescIdAsc(
                locataire.valeur(), PageRequest.of(pagination.page() - 1, pagination.taille()));
        return new Page<>(page.getContent().stream().map(RepriseRepositoryAdaptateur::vue).toList(), pagination.page(), pagination.taille(),
                page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Page<LigneRejeteeVue>> rejets(LocataireId locataire, RepriseId reprise, Pagination pagination) {
        portee.appliquer(locataire);
        if (!reprises.existsByLocataireIdAndId(locataire.valeur(), reprise.valeur())) {
            return Optional.empty();
        }
        org.springframework.data.domain.Page<RejetRepriseJpa> page = rejets.findByLocataireIdAndRepriseIdOrderByLigneAsc(
                locataire.valeur(), reprise.valeur(), PageRequest.of(pagination.page() - 1, pagination.taille()));
        return Optional.of(new Page<>(page.getContent().stream().map(rejet -> new LigneRejeteeVue(rejet.ligne(), rejet.cause())).toList(),
                pagination.page(), pagination.taille(), page.getTotalElements()));
    }

    private static RepriseVue vue(RepriseJpa jpa) {
        RepriseJpa.Volumes volumes = jpa.volumes();
        RepriseJpa.Portee portee = jpa.portee();
        return RepriseMappeur.vue(new RepriseMappeur.Identite(jpa.id(), NatureReprise.valueOf(jpa.nature()), jpa.chargeLe()),
                new RepriseVue.Portee(Optional.ofNullable(portee.depuis()), portee.agents()), new VolumesReprise(volumes.reprises(), volumes.horsProfondeur(), volumes.doublons(), volumes.rejetees()));
    }
}
