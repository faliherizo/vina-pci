package ca.vinaitsolution.pci.referentiel.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.List;

/**
 * Port publié aux autres modules : les valeurs d'un catalogue du tenant, désigné par son code (ex. {@code type-installation}),
 * leur vigueur évaluée au jour de l'horloge. Vide si le tenant n'a pas (encore) ce catalogue.
 */
public interface ValeursCatalogue {

    @ReferentielBorne
    List<ValeurCatalogueVue> valeurs(LocataireId locataire, String codeCatalogue);
}
