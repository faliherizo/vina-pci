package ca.vinaitsolution.pci.evenement.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot.EvenementDepot;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.jpa.EvenementJpa;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.UUID;

/** Événements sur Spring Data JPA (ADR 0009) : ajout et lecture paginée d'un patient, tenant appliqué (RLS). */
@Repository
public class EvenementRepositoryAdaptateur implements EvenementRepository, EvenementLecture {

    private static final TypeReference<Map<String, String>> VALEURS = new TypeReference<>() {
    };

    private final EvenementDepot depot;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public EvenementRepositoryAdaptateur(EvenementDepot depot, PorteeLocataire portee, JsonMapper json) {
        this.depot = depot;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional
    public void ajouter(EvenementPatient evenement) {
        portee.appliquer(evenement.locataire());
        EvenementPatient.Contexte contexte = evenement.contexte();
        depot.save(new EvenementJpa(evenement.id().valeur(), evenement.locataire().valeur(), new EvenementJpa.Contexte(contexte.patient().valeur(),
                contexte.formulaire().id(), contexte.formulaire().version(), contexte.installation().valeur(), contexte.moment()),
                new EvenementJpa.Saisie(json.writeValueAsString(evenement.valeurs()), evenement.declaration().acteur().sujet(),
                        evenement.declaration().le())));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EvenementVue> duPatient(LocataireId locataire, String patientId, Pagination pagination) {
        portee.appliquer(locataire);
        org.springframework.data.domain.Page<EvenementJpa> page = depot.duPatient(locataire.valeur(), UUID.fromString(patientId),
                PageRequest.of(pagination.page() - 1, pagination.taille()));
        return new Page<>(page.getContent().stream().map(this::vue).toList(), pagination.page(), pagination.taille(), page.getTotalElements());
    }

    private EvenementVue vue(EvenementJpa jpa) {
        EvenementJpa.Contexte contexte = jpa.contexte();
        return new EvenementVue(jpa.id(), contexte.formulaireId(), contexte.version(), contexte.installationId(), contexte.moment(),
                json.readValue(jpa.valeurs(), VALEURS), new EvenementVue.Declaration(jpa.declarePar(), jpa.declareLe()));
    }
}
