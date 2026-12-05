package ca.vinaitsolution.pci.alerte.application.port;

import java.util.List;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.Set;

public interface AlerteLecture {

    /** Alertes en attente d'accusé ({@code estEnAttente}) ou toutes, des installations visibles (vide : tout le tenant). */
    record FiltreAlertes(Optional<Set<InstallationRef>> visibles, boolean estEnAttente) {
    }

    /** Alertes, les plus récentes d'abord. */
    Page<AlerteVue> alertes(LocataireId locataire, FiltreAlertes filtre, Pagination pagination);

    /** Portages des dossiers donnés (vue consolidée, ST-38 b), les plus récents d'abord. */
    Page<PortageVue> portages(LocataireId locataire, List<PatientRef> dossiers, Pagination pagination);
}
