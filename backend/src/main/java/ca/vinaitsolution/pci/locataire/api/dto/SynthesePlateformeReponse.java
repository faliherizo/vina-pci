package ca.vinaitsolution.pci.locataire.api.dto;

import java.util.List;

/** Vue d'ensemble de la console (ST-65, CA-1). */
public record SynthesePlateformeReponse(long locataires, long actifs, long suspendus, List<AdoptionModuleReponse> modules) {
}
