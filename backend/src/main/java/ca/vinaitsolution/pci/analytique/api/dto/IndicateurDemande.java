package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.Map;

/** Création d'un indicateur. Ni tenant, ni auteur, ni version acceptés du client. */
public record IndicateurDemande(String code, Map<String, String> libelles, FormuleDemande formule) {
}
