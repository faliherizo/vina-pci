package ca.vinaitsolution.pci.retention.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;
import ca.vinaitsolution.pci.retention.domaine.port.DureesRetentionRepository;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.depot.DureesRetentionDepot;
import ca.vinaitsolution.pci.retention.infrastructure.persistance.jpa.DureesRetentionJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Politique sur Spring Data JPA (ADR 0009) : ligne créée sans conflit puis remplacée. Une catégorie retirée du code, ou une durée
 * sortie de ses bornes, est ignorée à la lecture : elle n'est alors jamais purgée (en cas de doute, on conserve).
 */
@Repository
public class DureesRetentionRepositoryAdaptateur implements DureesRetentionRepository {

    private static final TypeReference<Map<String, Integer>> DUREES = new TypeReference<>() {
    };

    private final DureesRetentionDepot depot;
    private final EntityManager entites;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public DureesRetentionRepositoryAdaptateur(DureesRetentionDepot depot, EntityManager entites, PorteeLocataire portee, JsonMapper json) {
        this.depot = depot;
        this.entites = entites;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public DureesRetention charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> new DureesRetention(locataire, json.readValue(jpa.durees(), DUREES).entrySet()
                .stream().filter(entree -> CategorieRetention.parNom(entree.getKey()).filter(c -> c.admet(entree.getValue())).isPresent())
                .collect(Collectors.toMap(entree -> CategorieRetention.valueOf(entree.getKey()), Map.Entry::getValue))))
                .orElseGet(() -> DureesRetention.aucune(locataire));
    }

    @Override
    @Transactional
    public void enregistrer(DureesRetention politique) {
        portee.appliquer(politique.locataire());
        depot.initialiser(politique.locataire().valeur());
        Map<String, Integer> durees = new TreeMap<>();
        politique.durees().forEach((categorie, jours) -> durees.put(categorie.name(), jours));
        entites.merge(new DureesRetentionJpa(politique.locataire().valeur(), json.writeValueAsString(durees)));
    }
}
