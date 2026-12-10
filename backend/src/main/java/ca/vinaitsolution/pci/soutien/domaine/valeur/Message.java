package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Message du fil d'un billet. */
public record Message(UUID id, Auteur auteur, TexteMessage texte, Instant envoyeLe) {

    public Message {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(auteur, "auteur");
        Objects.requireNonNull(texte, "texte");
        Objects.requireNonNull(envoyeLe, "envoyeLe");
    }
}
