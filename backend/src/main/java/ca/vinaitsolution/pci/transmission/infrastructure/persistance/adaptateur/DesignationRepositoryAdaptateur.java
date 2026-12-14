package ca.vinaitsolution.pci.transmission.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.infrastructure.persistance.depot.DesignationDepot;
import ca.vinaitsolution.pci.transmission.infrastructure.persistance.jpa.DesignationJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Déclencheur sur Spring Data JPA (ADR 0009) : ligne créée sans conflit puis remplacée ; tenant appliqué (RLS). */
@Repository
public class DesignationRepositoryAdaptateur implements DesignationRepository {

    private static final TypeReference<List<UUID>> PROGRAMMES = new TypeReference<>() {
    };

    private final DesignationDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public DesignationRepositoryAdaptateur(DesignationDepot depot, EntityManager entites, PorteeLocataire portee, JsonMapper json) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public Designation charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> new Designation(locataire, Optional.ofNullable(jpa.etatDeclencheur()),
                Set.copyOf(json.readValue(jpa.programmes(), PROGRAMMES)), jpa.portagesAdmission(), jpa.declarationsManuelles()))
                .orElseGet(() -> Designation.aucune(locataire));
    }

    @Override
    @Transactional
    public void enregistrer(Designation designation) {
        portee.appliquer(designation.locataire());
        LigneDuTenant.creerSiAbsente(entites, DesignationJpa.class, designation.locataire().valeur());
        entites.merge(new DesignationJpa(designation.locataire().valeur(), designation.etatDeclencheur().orElse(null),
                json.writeValueAsString(designation.programmes().stream().sorted().collect(Collectors.toList())),
                new DesignationJpa.Modes(designation.portagesVersAdmission(), designation.declarationsManuelles())));
    }
}
