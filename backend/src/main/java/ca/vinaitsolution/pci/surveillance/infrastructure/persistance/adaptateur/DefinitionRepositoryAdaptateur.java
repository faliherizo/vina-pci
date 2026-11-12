package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.ViolationUnicite;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CodeDefinitionDejaUtilise;
import ca.vinaitsolution.pci.surveillance.domaine.port.DefinitionRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.DefinitionDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.SurveillancePersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Spring Data JPA / Hibernate (ADR 0009) dans la portée du tenant. */
@Repository
public class DefinitionRepositoryAdaptateur implements DefinitionRepository {

    private final DefinitionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final SurveillancePersistanceMappeur mappeur;

    public DefinitionRepositoryAdaptateur(DefinitionDepot depot, EntityManager entites, PorteeLocataire portee,
                                          SurveillancePersistanceMappeur mappeur) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.mappeur = mappeur;
    }

    @Override
    @Transactional
    public void ajouter(Definition definition) {
        portee.appliquer(definition.locataire());
        try {
            entites.persist(mappeur.versJpa(definition));
            entites.flush();
        } catch (RuntimeException erreur) {
            throw ViolationUnicite.traduire(erreur, CodeDefinitionDejaUtilise::new);
        }
    }

    @Override
    @Transactional
    public void mettreAJour(Definition definition) {
        portee.appliquer(definition.locataire());
        entites.merge(mappeur.versJpa(definition));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Definition> charger(LocataireId locataire, DefinitionId id) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndId(locataire.valeur(), id.valeur()).map(mappeur::definition);
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<Definition> publiees(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findFirst200ByLocataireIdAndEstPublieeTrueOrderByCode(locataire.valeur()).stream().map(mappeur::definition)
                .toList();
    }
}
