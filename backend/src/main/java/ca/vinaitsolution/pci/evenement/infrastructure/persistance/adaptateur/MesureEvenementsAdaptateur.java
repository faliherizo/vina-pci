package ca.vinaitsolution.pci.evenement.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot.RapportEvenementsDepot;
import ca.vinaitsolution.pci.evenement.infrastructure.persistance.mappeur.RapportEvenementsMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Rapport des événements (ST-19 ; HQL portable, ST-70 d), dans la portée du tenant. La valeur du champ est lue en Java dans le
 * document JSON de chaque événement, puis comptée : la répartition et son ordre (du plus fréquent au moins fréquent, valeur ensuite,
 * valeur absente en dernier) sont les mêmes sur chaque moteur.
 */
@Repository
public class MesureEvenementsAdaptateur implements MesureEvenements {

    private static final TypeReference<Map<String, String>> VALEURS = new TypeReference<>() {
    };
    private static final Comparator<Optional<String>> ABSENTE_EN_DERNIER =
            Comparator.comparing(valeur -> valeur.orElse(null), Comparator.nullsLast(Comparator.naturalOrder()));
    private static final Comparator<CompteValeurVue> ORDRE =
            Comparator.comparingLong(CompteValeurVue::nombre).reversed().thenComparing(CompteValeurVue::valeur, ABSENTE_EN_DERNIER);

    private final RapportEvenementsDepot depot;
    private final PorteeLocataire portee;
    private final JsonMapper json;

    public MesureEvenementsAdaptateur(RapportEvenementsDepot depot, PorteeLocataire portee, JsonMapper json) {
        this.depot = depot;
        this.portee = portee;
        this.json = json;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompteValeurVue> repartition(LocataireId locataire, CriteresRapportEvenements criteres) {
        portee.appliquer(locataire);
        try (Stream<String> documents = depot.documents(locataire.valeur(), criteres)) {
            Map<Optional<String>, Long> comptes = documents.map(document -> valeur(document, criteres.champ()))
                    .collect(Collectors.groupingBy(Function.identity(), Collectors.counting()));
            return comptes.entrySet().stream().map(compte -> new CompteValeurVue(compte.getKey(), compte.getValue())).sorted(ORDRE)
                    .limit(VALEURS_MAXIMALES).toList();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EvenementRapporteVue> detail(LocataireId locataire, CriteresRapportEvenements criteres) {
        portee.appliquer(locataire);
        long total = depot.denombrement(locataire.valeur(), criteres);
        List<EvenementRapporteVue> elements = depot.detail(locataire.valeur(), criteres).stream()
                .map(ligne -> RapportEvenementsMappeur.evenement(ligne, valeur((String) ligne[4], criteres.champ()))).toList();
        return new Page<>(elements, criteres.pagination().page(), criteres.pagination().taille(), total);
    }

    private Optional<String> valeur(String document, String champ) {
        return Optional.ofNullable(json.readValue(document, VALEURS).get(champ));
    }
}
