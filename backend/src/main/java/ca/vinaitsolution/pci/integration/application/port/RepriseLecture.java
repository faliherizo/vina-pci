package ca.vinaitsolution.pci.integration.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.application.vue.RepriseVue;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;

import java.util.Optional;

/** Rapports des reprises du tenant, du plus récent au plus ancien, et lignes rejetées de l'un d'eux par numéro (ST-47). */
public interface RepriseLecture {

    Page<RepriseVue> reprises(LocataireId locataire, Pagination pagination);

    /** Lignes rejetées de cette reprise ; vide si elle n'existe pas dans le tenant. */
    Optional<Page<LigneRejeteeVue>> rejets(LocataireId locataire, RepriseId reprise, Pagination pagination);
}
