package ca.vinaitsolution.pci.alerte.application.port;

import ca.vinaitsolution.pci.alerte.application.vue.PortageActifVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.List;

/**
 * Port publié aux autres modules (ST-22, ADR 0034) : statut de porteur d'un patient un jour donné, c'est-à-dire ses portages actifs
 * ce jour (début inclus, levée incluse), triés par début puis identifiant. Un patient n'en porte qu'une poignée.
 */
public interface StatutPorteur {

    /** {@code patient} : identifiant du patient (UUID textuel). */
    List<PortageActifVue> actifsLe(LocataireId locataire, String patient, LocalDate jour);
}
