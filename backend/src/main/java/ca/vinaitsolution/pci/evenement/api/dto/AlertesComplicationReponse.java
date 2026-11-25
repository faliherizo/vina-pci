package ca.vinaitsolution.pci.evenement.api.dto;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Formulaires publiés du tenant et leur désignation pour l'alerte de complication (ST-23). */
public record AlertesComplicationReponse(List<FormulaireReponse> formulaires) {

    /** Formulaire publié : code, libellés par langue, désigné ou non. */
    public record FormulaireReponse(UUID id, String code, Map<String, String> libelles, boolean designe) {
    }
}
