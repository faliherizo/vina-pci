package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.TypeCritere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Construit les critères saisis (ST-03, règle 6, CA-4) : type connu du code, valeurs du catalogue que le laboratoire a désigné
 * pour ce type (organismes, spécimens), ou que le tenant a désigné pour ses expositions (ST-03 bis) ; jamais un type ni une
 * valeur arbitraire.
 */
public class FabriqueCriteresGestionnaire {

    static final String TYPE_INCONNU = "surveillance.critere.type-inconnu";

    private final CataloguesLaboratoire laboratoire;
    private final ValeursCatalogue catalogues;
    private final RepertoireExpositions expositions;

    public FabriqueCriteresGestionnaire(CataloguesLaboratoire laboratoire, ValeursCatalogue catalogues,
                                        RepertoireExpositions expositions) {
        this.laboratoire = laboratoire;
        this.catalogues = catalogues;
        this.expositions = expositions;
    }

    public Criteres criteres(LocataireId locataire, List<CritereSaisiVue> saisis) {
        return new Criteres(saisis.stream().map(saisi -> critere(locataire, saisi)).toList());
    }

    private Critere critere(LocataireId locataire, CritereSaisiVue saisi) {
        TypeCritere type = TypeCritere.parNom(saisi.type())
                .orElseThrow(() -> ValidationEchouee.surLeChamp("criteres", TYPE_INCONNU));
        return switch (type) {
            case ORGANISME -> new Critere.Organisme(valeurs(locataire, laboratoire.catalogueOrganismes(locataire), saisi));
            case SPECIMEN -> new Critere.Specimen(valeurs(locataire, laboratoire.catalogueSpecimens(locataire), saisi));
            case DELAI_ADMISSION -> new Critere.DelaiAdmission(saisi.heures()
                    .orElseThrow(() -> ValidationEchouee.surLeChamp("criteres", Critere.DELAI_INVALIDE)));
            case EXPOSITION -> new Critere.Exposition(valeurs(locataire, expositions.catalogueTypes(locataire), saisi),
                    saisi.heures().orElseThrow(() -> ValidationEchouee.surLeChamp("criteres", Critere.DELAI_INVALIDE)),
                    saisi.heuresRetrait().orElseThrow(() -> ValidationEchouee.surLeChamp("criteres", Critere.DELAI_INVALIDE)));
        };
    }

    /** Valeurs saisies, toutes en vigueur dans le catalogue désigné ; sinon refus sur {@code criteres}. */
    private Set<ValeurRef> valeurs(LocataireId locataire, Optional<String> catalogue, CritereSaisiVue saisi) {
        Set<UUID> admises = catalogue.map(id -> catalogues.valeurs(locataire, id)).orElse(List.of()).stream()
                .filter(ValeurCatalogueVue::estEnVigueur).map(ValeurCatalogueVue::id).collect(Collectors.toSet());
        if (!admises.containsAll(saisi.valeurs())) {
            throw ValidationEchouee.surLeChamp("criteres", Critere.VALEURS_INVALIDES);
        }
        return saisi.valeurs().stream().map(ValeurRef::new).collect(Collectors.toSet());
    }
}
