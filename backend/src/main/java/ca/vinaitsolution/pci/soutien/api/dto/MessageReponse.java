package ca.vinaitsolution.pci.soutien.api.dto;

import java.time.Instant;

/** Message du fil : auteur {@code DEMANDEUR} ou {@code EDITEUR}. */
public record MessageReponse(String auteur, String texte, Instant envoyeLe) {

    @Override
    public String toString() {
        return "MessageReponse[" + auteur + "]";
    }
}
