package ca.vinaitsolution.pci.mortalite.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;

import java.util.List;
import java.util.Optional;

/** Lecture des décès actifs (ST-22, CQRS) : projection, jamais l'agrégat. */
public interface RegistreDeces {

    /** Le décès actif du premier des dossiers donnés qui en a un, dans leur ordre (vue consolidée, ST-38 b). */
    Optional<DecesVue> decesActif(LocataireId locataire, List<PatientRef> dossiers);

    /** Décès actifs de la période, les plus récents d'abord, au plus {@code borne}. */
    List<DecesVue> periode(LocataireId locataire, PeriodeDecesVue periode, int borne);
}
