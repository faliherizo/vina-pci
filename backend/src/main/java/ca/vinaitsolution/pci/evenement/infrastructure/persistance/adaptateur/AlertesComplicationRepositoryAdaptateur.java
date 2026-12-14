package ca.vinaitsolution.pci.evenement.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.LigneDuTenant;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot.AlertesComplicationDepot;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa.AlertesComplicationJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/** Désignation sur Spring Data JPA (ADR 0009) : ligne créée sans conflit puis remplacée, identifiants triés pour un JSON stable. */
@Repository
public class AlertesComplicationRepositoryAdaptateur implements AlertesComplicationRepository {

    private static final TypeReference<List<UUID>> IDENTIFIANTS = new TypeReference<>() {
    };

    private final AlertesComplicationDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public AlertesComplicationRepositoryAdaptateur(AlertesComplicationDepot depot, EntityManager entites, PorteeLocataire portee,
                                                   JsonMapper json) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public AlertesComplication charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> new AlertesComplication(locataire, json.readValue(jpa.formulaires(),
                IDENTIFIANTS).stream().map(FormulaireId::new).collect(Collectors.toSet()))).orElseGet(() -> AlertesComplication.aucune(locataire));
    }

    @Override
    @Transactional
    public void enregistrer(AlertesComplication alertes) {
        portee.appliquer(alertes.locataire());
        LigneDuTenant.creerSiAbsente(entites, AlertesComplicationJpa.class, alertes.locataire().valeur());
        List<UUID> formulaires = alertes.formulaires().stream().map(FormulaireId::valeur).sorted().toList();
        entites.merge(new AlertesComplicationJpa(alertes.locataire().valeur(), json.writeValueAsString(formulaires)));
    }
}
