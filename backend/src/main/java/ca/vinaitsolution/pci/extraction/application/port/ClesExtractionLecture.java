package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.application.vue.CleExtractionVue;

/** Clés d'une personne, de la plus récente à la plus ancienne. */
public interface ClesExtractionLecture {

    Page<CleExtractionVue> duProprietaire(LocataireId locataire, Acteur proprietaire, Pagination pagination);
}
