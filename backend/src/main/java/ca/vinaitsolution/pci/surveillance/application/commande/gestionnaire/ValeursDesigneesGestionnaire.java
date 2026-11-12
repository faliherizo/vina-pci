package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Valeurs en vigueur d'un catalogue désigné par le tenant ; aucune si le catalogue n'est pas désigné (ADR 0005). */
public class ValeursDesigneesGestionnaire {

    private final ValeursCatalogue catalogues;

    public ValeursDesigneesGestionnaire(ValeursCatalogue catalogues) {
        this.catalogues = catalogues;
    }

    public Set<UUID> enVigueur(LocataireId locataire, Optional<CatalogueRef> catalogue) {
        return catalogue.map(designe -> catalogues.valeurs(locataire, designe.valeur().toString()).stream()
                        .filter(ValeurCatalogueVue::estEnVigueur).map(ValeurCatalogueVue::id).collect(Collectors.toUnmodifiableSet()))
                .orElse(Set.of());
    }

    /** Le catalogue de cet identifiant appartient-il au tenant ? */
    public boolean existe(LocataireId locataire, UUID catalogue) {
        return catalogues.catalogue(locataire, catalogue.toString()).isPresent();
    }
}
