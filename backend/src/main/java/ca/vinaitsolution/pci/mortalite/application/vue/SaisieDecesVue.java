package ca.vinaitsolution.pci.mortalite.application.vue;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Saisie brute d'une déclaration de décès ; chaque champ absent ou invalide devient une erreur de champ. */
public record SaisieDecesVue(Optional<UUID> installation, Optional<LocalDate> date, Optional<String> cause, Optional<String> imputabilite) {

    @Override
    public String toString() {
        return "SaisieDecesVue[***]";
    }
}
