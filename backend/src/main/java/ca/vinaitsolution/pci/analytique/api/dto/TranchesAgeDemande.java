package ca.vinaitsolution.pci.analytique.api.dto;

import java.util.List;

/** Bornes inférieures des tranches d'âge, en années révolues, strictement croissantes (ST-36 b) ; absentes : liste vide, refusée. */
public record TranchesAgeDemande(List<Integer> bornes) {
}
