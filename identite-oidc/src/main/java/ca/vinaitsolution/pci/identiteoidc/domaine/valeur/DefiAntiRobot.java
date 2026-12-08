package ca.vinaitsolution.pci.identiteoidc.domaine.valeur;

import ca.vinaitsolution.pci.identiteoidc.domaine.exception.DefiAntiRobotInvalideException;

import java.time.Instant;
import java.util.Objects;

/**
 * Défi anti-robot par preuve de travail : trouver le nombre entier {@code n}, compris entre 0 et {@code borne}, tel que
 * l'empreinte SHA-256 de {@code sel + n} (texte UTF-8, nombre en décimal) vaille {@code empreinte}.
 * Le nombre secret n'est jamais conservé : le serveur vérifie une réponse en recalculant l'empreinte.
 *
 * @param sel       sel aléatoire, en hexadécimal minuscule
 * @param empreinte empreinte SHA-256 attendue, en hexadécimal minuscule
 * @param borne     plus grand nombre possible (difficulté)
 * @param echeance  instant au-delà duquel le défi n'est plus accepté
 */
public record DefiAntiRobot(String sel, String empreinte, int borne, Instant echeance) {

    public DefiAntiRobot {
        Objects.requireNonNull(sel, "sel");
        Objects.requireNonNull(empreinte, "empreinte");
        Objects.requireNonNull(echeance, "echeance");
        if (sel.isBlank() || empreinte.isBlank()) {
            throw new DefiAntiRobotInvalideException("defi.incomplet", "Défi anti-robot incomplet");
        }
        if (borne < 1) {
            throw new DefiAntiRobotInvalideException("defi.borne.invalide", "Borne du défi anti-robot hors limites");
        }
    }

    /** Vrai si le défi est échu à cet instant (l'échéance elle-même est encore valable). */
    public boolean estEchuA(Instant instant) {
        return instant.isAfter(echeance);
    }
}
