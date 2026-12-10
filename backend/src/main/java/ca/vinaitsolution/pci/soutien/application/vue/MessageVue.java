package ca.vinaitsolution.pci.soutien.application.vue;

import java.time.Instant;

/** Message du fil d'un billet : auteur ({@code DEMANDEUR}, {@code EDITEUR}), texte, envoi. */
public record MessageVue(String auteur, String texte, Instant envoyeLe) {

    @Override
    public String toString() {
        return "MessageVue[" + auteur + ", " + envoyeLe + "]";
    }
}
