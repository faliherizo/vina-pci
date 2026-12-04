package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;

/** Bornes inférieures des tranches d'âge du tenant (ST-36 b) ; vide : aucune tranche définie. */
public record TranchesAgeReponse(List<Integer> bornes) {
}
