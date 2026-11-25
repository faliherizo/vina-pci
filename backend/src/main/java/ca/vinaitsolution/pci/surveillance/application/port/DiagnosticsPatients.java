package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasPatientVue;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Port publié aux autres modules (ST-22, ADR 0034) : cas d'un ensemble de patients débutés dans une période (bornes incluses), quel
 * que soit leur état, triés par patient puis du plus récent au plus ancien ; projection de lecture, jamais un chargement d'agrégats.
 */
public interface DiagnosticsPatients {

    /** Au plus {@code borne} cas ; un ensemble de patients vide ne rend aucun cas. */
    List<CasPatientVue> cas(LocataireId locataire, Set<UUID> patients, Periode periode, int borne);

    /** Période de début des cas, bornes incluses. */
    record Periode(LocalDate debut, LocalDate fin) {
    }
}
