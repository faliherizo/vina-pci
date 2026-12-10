package ca.vinaitsolution.pci.soutien.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.util.Objects;

/** Origine immuable d'un billet : tenant, demandeur (sujet stable, jamais son nom), contenu, création. */
public record Signalement(LocataireId locataire, Acteur demandeur, ContenuBillet contenu, Instant creeLe) {

    public Signalement {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(demandeur, "demandeur");
        Objects.requireNonNull(contenu, "contenu");
        Objects.requireNonNull(creeLe, "creeLe");
    }
}
