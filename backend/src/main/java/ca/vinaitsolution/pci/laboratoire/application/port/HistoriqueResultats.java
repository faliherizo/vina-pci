package ca.vinaitsolution.pci.laboratoire.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;

import java.time.LocalDateTime;
import java.util.List;

/** Port publié aux autres modules (ST-03, simulation) : résultats déjà reçus, dans leur version courante. */
public interface HistoriqueResultats {

    /** Résultats dont la version courante a été prélevée dans {@code [debut, fin[}, au plus {@code limite}. */
    List<ResultatHistoriqueVue> prelevesEntre(LocataireId locataire, LocalDateTime debut, LocalDateTime fin, int limite);
}
