package ca.vinaitsolution.pci.alerte.api.dto;

import java.time.LocalDate;

/** Origine d'un portage repris du système maison (ST-54) : notes complémentaires, date et résultat du prélèvement d'origine. */
public record OriginePortageReponse(String notes, LocalDate prelevementLe, String resultat) {

    @Override
    public String toString() {
        return "OriginePortageReponse[***]";
    }
}
