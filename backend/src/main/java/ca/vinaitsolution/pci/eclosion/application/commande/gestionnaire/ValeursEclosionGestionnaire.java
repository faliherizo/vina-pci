package ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Valeurs d'un catalogue désigné par le tenant ; aucune s'il n'est pas désigné (ADR 0005). */
public class ValeursEclosionGestionnaire {

    private final ValeursCatalogue catalogues;

    public ValeursEclosionGestionnaire(ValeursCatalogue catalogues) {
        this.catalogues = catalogues;
    }

    /** Valeurs du catalogue désigné, retirées comprises (référentiel borné). */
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
