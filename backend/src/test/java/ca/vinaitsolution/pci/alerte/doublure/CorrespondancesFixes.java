package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.CatalogueVue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Doublure des correspondances du référentiel (MT-04) : code d'un système source → valeur d'un catalogue. Seul {@code resoudre} sert. */
public final class CorrespondancesFixes implements ValeursCatalogue {

    private final Map<String, UUID> correspondances = new HashMap<>();

    public void correspondance(UUID catalogue, String systeme, String code, UUID valeur) {
        correspondances.put(catalogue + "/" + systeme + "/" + code, valeur);
    }

    @Override
    public List<CatalogueVue> catalogues(LocataireId locataire) {
        return List.of();
    }

    @Override
    public Optional<CatalogueVue> catalogue(LocataireId locataire, String catalogueId) {
        return Optional.empty();
    }

    @Override
    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, String catalogueId) {
        return List.of();
    }

    @Override
    public Optional<ValeurCatalogueVue> resoudre(LocataireId locataire, String catalogueId, String systemeSource, String codeSource) {
        return Optional.ofNullable(correspondances.get(catalogueId + "/" + systemeSource + "/" + codeSource)).map(valeur ->
                new ValeurCatalogueVue(valeur, UUID.fromString(catalogueId), codeSource, Map.of("fr-CA", codeSource), 1,
                        LocalDate.parse("2020-01-01"), Optional.empty(), true, false));
    }
}
