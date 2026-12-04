package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.JeuReferenceVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Traduit les codes du jeu de référence dans les catalogues que le tenant a désignés (ST-31, R-2) : programmes (paramètres de
 * surveillance), organismes et spécimens (laboratoire), types d'exposition. Seules les valeurs en vigueur sont retenues.
 */
public class TraductionJeuReferenceGestionnaire {

    private final ValeursCatalogue catalogues;
    private final CataloguesLaboratoire laboratoire;
    private final RepertoireExpositions expositions;
    private final ParametresSurveillanceRepository parametres;

    public TraductionJeuReferenceGestionnaire(ValeursCatalogue catalogues, CataloguesLaboratoire laboratoire,
                                              RepertoireExpositions expositions, ParametresSurveillanceRepository parametres) {
        this.catalogues = catalogues;
        this.laboratoire = laboratoire;
        this.expositions = expositions;
        this.parametres = parametres;
    }

    /** Valeurs en vigueur des catalogues désignés du tenant, par code : lues une fois pour tout le jeu. */
    public CataloguesTenant charger(LocataireId locataire) {
        return new CataloguesTenant(
                codes(locataire, parametres.charger(locataire).programmes().map(catalogue -> catalogue.valeur().toString())),
                Map.of(TypeCritere.ORGANISME, codes(locataire, laboratoire.catalogueOrganismes(locataire)),
                        TypeCritere.SPECIMEN, codes(locataire, laboratoire.catalogueSpecimens(locataire)),
                        TypeCritere.EXPOSITION, codes(locataire, expositions.catalogueTypes(locataire)),
                        TypeCritere.DELAI_ADMISSION, Map.of()));
    }

    private Map<String, UUID> codes(LocataireId locataire, Optional<String> catalogue) {
        return catalogue.map(id -> catalogues.valeurs(locataire, id)).orElse(List.of()).stream()
                .filter(ValeurCatalogueVue::estEnVigueur)
                .collect(Collectors.toUnmodifiableMap(ValeurCatalogueVue::code, ValeurCatalogueVue::id, (premier, second) -> premier));
    }

    /** Catalogues désignés du tenant : programmes, et valeurs admises par type de critère. */
    public record CataloguesTenant(Map<String, UUID> programmes, Map<TypeCritere, Map<String, UUID>> parType) {

        public CataloguesTenant {
            programmes = Map.copyOf(programmes);
            parType = Map.copyOf(parType);
        }

        /** Définition traduite ; chaque code introuvable est listé « programme:X », « ORGANISME:X », « type:X ». */
        public DefinitionTraduite traduire(JeuReferenceVue.Definition definition) {
            List<String> manquants = new ArrayList<>();
            Optional<UUID> programme = Optional.ofNullable(programmes.get(definition.programme()));
            if (programme.isEmpty()) {
                manquants.add("programme:" + definition.programme());
            }
            List<CritereSaisiVue> criteres = definition.criteres().stream()
                    .map(critere -> traduire(critere, manquants)).toList();
            return new DefinitionTraduite(definition, programme, criteres, manquants);
        }

        private CritereSaisiVue traduire(JeuReferenceVue.Critere critere, List<String> manquants) {
            Map<String, UUID> admises = TypeCritere.parNom(critere.type()).map(parType::get).orElseGet(() -> {
                manquants.add("type:" + critere.type());
                return Map.of();
            });
            critere.codes().stream().filter(code -> !admises.containsKey(code))
                    .forEach(code -> manquants.add(critere.type() + ":" + code));
            List<UUID> valeurs = critere.codes().stream().filter(admises::containsKey).map(admises::get).toList();
            return new CritereSaisiVue(critere.type(), valeurs, critere.heures(), critere.heuresRetrait());
        }
    }

    /** Définition de référence et sa traduction dans le tenant ; complète si aucun code ne manque. */
    public record DefinitionTraduite(JeuReferenceVue.Definition source, Optional<UUID> programme, List<CritereSaisiVue> criteres,
                                     List<String> manquants) {

        public DefinitionTraduite {
            criteres = List.copyOf(criteres);
            manquants = List.copyOf(manquants);
        }

        public boolean estComplete() {
            return manquants.isEmpty();
        }
    }
}
