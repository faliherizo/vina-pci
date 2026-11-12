package ca.vinaitsolution.pci.analytique.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;
import ca.vinaitsolution.pci.surveillance.application.port.StatistiquesCas;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/** Valeurs proposées aux formules (ADR 0005) : catalogues désignés par la surveillance et par le module exposition. */
public class ValeursAnalytiqueGestionnaire {

    private final ValeursCatalogue catalogues;
    private final StatistiquesCas statistiques;
    private final RepertoireExpositions expositions;

    public ValeursAnalytiqueGestionnaire(ValeursCatalogue catalogues, StatistiquesCas statistiques, RepertoireExpositions expositions) {
        this.catalogues = catalogues;
        this.statistiques = statistiques;
        this.expositions = expositions;
    }

    public List<ValeurCatalogueVue> programmes(LocataireId locataire) {
        return valeurs(locataire, statistiques.catalogueProgrammes(locataire));
    }

    public List<ValeurCatalogueVue> etats(LocataireId locataire) {
        return valeurs(locataire, statistiques.catalogueEtats(locataire));
    }

    public List<ValeurCatalogueVue> typesExposition(LocataireId locataire) {
        return valeurs(locataire, expositions.catalogueTypes(locataire));
    }

    public static Set<UUID> enVigueur(List<ValeurCatalogueVue> valeurs) {
        return valeurs.stream().filter(ValeurCatalogueVue::estEnVigueur).map(ValeurCatalogueVue::id).collect(Collectors.toUnmodifiableSet());
    }

    private List<ValeurCatalogueVue> valeurs(LocataireId locataire, Optional<String> catalogue) {
        return catalogue.map(id -> catalogues.valeurs(locataire, id)).orElse(List.of());
    }
}
