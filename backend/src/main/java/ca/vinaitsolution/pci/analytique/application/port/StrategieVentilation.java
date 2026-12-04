package ca.vinaitsolution.pci.analytique.application.port;

import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;

import java.util.Optional;

/**
 * Ventilation complète d'un axe autonome (ST-36, OCP) : taux global et lignes ; vide : indicateur inconnu (404). Un nouvel axe s'ajoute
 * par une implémentation et une entrée de la table des stratégies ({@code ConfigurationAnalytique}), sans modifier l'aiguillage.
 */
@FunctionalInterface
public interface StrategieVentilation {

    Optional<ResultatVentileVue> ventiler(CalculerIndicateurVentileRequete requete);
}
