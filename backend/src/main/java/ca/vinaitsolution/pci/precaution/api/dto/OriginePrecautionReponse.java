package ca.vinaitsolution.pci.precaution.api.dto;

import java.time.LocalDate;

/** Origine d'une précaution reprise du système maison (ST-54) : notes complémentaires, date et résultat du prélèvement d'origine. */
public record OriginePrecautionReponse(String notes, LocalDate prelevementLe, String resultat) {

    @Override
    public String toString() {
        return "OriginePrecautionReponse[***]";
    }
}
