package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Version d'une définition : brouillon tant qu'elle n'est pas publiée ; publiée, elle est immuable (règles 2 et 7). */
public record Version(int numero, Criteres criteres, Acteur auteur, Optional<Publication> publication) {

    /** Publication : date d'effet et approbateur, distinct de l'auteur. */
    public record Publication(LocalDate effetDu, Acteur approbateur) {

        public Publication {
            Objects.requireNonNull(effetDu, "effetDu");
            Objects.requireNonNull(approbateur, "approbateur");
        }
    }

    public Version {
        Objects.requireNonNull(criteres, "criteres");
        Objects.requireNonNull(auteur, "auteur");
        Objects.requireNonNull(publication, "publication");
        if (numero < 1) {
            throw new IllegalArgumentException("Numéro de version à partir de 1");
        }
    }

    public boolean estPubliee() {
        return publication.isPresent();
    }

    /** En vigueur à ce jour : publiée avec une date d'effet atteinte. */
    public boolean estEnVigueurLe(LocalDate jour) {
        return publication.filter(publiee -> !publiee.effetDu().isAfter(jour)).isPresent();
    }
}
