package ca.vinaitsolution.pci.exposition.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Valeurs du catalogue des types d'exposition désigné ; aucune s'il n'est pas désigné (ADR 0005). */
public class ValeursExpositionGestionnaire {

    private final ValeursCatalogue catalogues;

    public ValeursExpositionGestionnaire(ValeursCatalogue catalogues) {
        this.catalogues = catalogues;
    }

    public List<ValeurCatalogueVue> valeurs(LocataireId locataire, Optional<CatalogueRef> catalogue) {
        return catalogue.map(designe -> catalogues.valeurs(locataire, designe.valeur().toString())).orElse(List.of());
    }

    public Set<UUID> enVigueur(LocataireId locataire, Optional<CatalogueRef> catalogue) {
        return valeurs(locataire, catalogue).stream().filter(ValeurCatalogueVue::estEnVigueur).map(ValeurCatalogueVue::id)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean existe(LocataireId locataire, UUID catalogue) {
        return catalogues.catalogue(locataire, catalogue.toString()).isPresent();
    }
}
