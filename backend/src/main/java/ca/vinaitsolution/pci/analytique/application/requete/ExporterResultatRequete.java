package ca.vinaitsolution.pci.analytique.application.requete;

import java.util.Optional;

/** Export d'un résultat d'indicateur (agrégé, aucun renseignement personnel) dans le format demandé. */
public record ExporterResultatRequete(CalculerIndicateurRequete calcul, Optional<String> format) {
}
