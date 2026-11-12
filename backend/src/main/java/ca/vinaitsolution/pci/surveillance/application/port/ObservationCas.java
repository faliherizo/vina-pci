package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Port publié aux autres modules (ST-06) : cas observés par une éclosion et cas récents d'un programme (signal). */
public interface ObservationCas {

    /** Borne des cas récents : au-delà, les plus anciens de la fenêtre sont ignorés (ADR de ST-06). */
    int BORNE_RECENTS = 2000;

    /** Cas du tenant parmi ces identifiants ; un identifiant inconnu est simplement absent. */
    List<CasObserveVue> observes(LocataireId locataire, Set<UUID> cas);

    /** Cas de ces programmes dont la date de début est au plus tôt {@code depuis}, les plus récents d'abord, bornés. */
    List<CasObserveVue> recents(LocataireId locataire, Set<UUID> programmes, LocalDate depuis);
}
