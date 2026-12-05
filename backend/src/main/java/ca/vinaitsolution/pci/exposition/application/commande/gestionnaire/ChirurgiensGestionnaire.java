package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.DesignationsCatalogues;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Chirurgiens du tenant (ST-37, ADR 0046) : valeurs du catalogue que le tenant désigne pour le rôle {@value #ROLE} dans son référentiel
 * (ST-13 bis). Le code de la valeur désigne le chirurgien ; son nom est le libellé de référence de la valeur, jamais une saisie libre.
 * Sans catalogue désigné, aucun chirurgien n'est proposé ni accepté.
 */
public class ChirurgiensGestionnaire {

    public static final String ROLE = "exposition.chirurgien";
    /** Un nom de personne ne se traduit pas : on retient le libellé de la langue de référence, toujours exigé par le référentiel. */
    static final String LANGUE_REFERENCE = "fr-CA";

    private final DesignationsCatalogues designations;
    private final ValeursCatalogue catalogues;

    public ChirurgiensGestionnaire(DesignationsCatalogues designations, ValeursCatalogue catalogues) {
        this.designations = designations;
        this.catalogues = catalogues;
    }

    public Optional<UUID> catalogue(LocataireId locataire) {
        return designations.designe(locataire, ROLE);
    }

    /** Toutes les valeurs du catalogue désigné, retirées comprises (l'historique reste nommé) ; aucune sans catalogue. */
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire) {
        return catalogue(locataire).map(designe -> catalogues.valeurs(locataire, designe.toString())).orElse(List.of());
    }

    /** Code de la valeur si elle est en vigueur dans le catalogue désigné ; vide sinon (inconnue, retirée, suspendue, sans catalogue). */
    public Optional<String> codeEnVigueur(LocataireId locataire, UUID valeur) {
        return valeurs(locataire).stream().filter(candidate -> candidate.id().equals(valeur) && candidate.estEnVigueur())
                .map(ValeurCatalogueVue::code).findFirst();
    }

    /** Nom de chaque code pour une lecture : catalogue lu une seule fois ; vide pour un code absent du catalogue. */
    public Function<String, Optional<String>> noms(LocataireId locataire) {
        Map<String, String> parCode = valeurs(locataire).stream().collect(Collectors.toUnmodifiableMap(ValeurCatalogueVue::code,
                valeur -> valeur.libelles().getOrDefault(LANGUE_REFERENCE, valeur.code())));
        return code -> Optional.ofNullable(parCode.get(code));
    }
}
