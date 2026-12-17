package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Versions des lignes lues pendant une tentative de commande ou de requête (ADR 0069) : la première version lue d'une ligne est
 * celle sur laquelle le geste a fondé sa décision ; une écriture de la même tentative la remplace par la version qu'elle a produite.
 * Propre à une seule tentative, donc à un seul fil.
 */
public final class VersionsLues {

    private final Map<Ligne, Object> versions = new HashMap<>();

    void noterLecture(Ligne ligne, Object version) {
        versions.putIfAbsent(ligne, version);
    }

    void noterEcriture(Ligne ligne, Object version) {
        versions.put(ligne, version);
    }

    Optional<Object> lue(Ligne ligne) {
        return Optional.ofNullable(versions.get(ligne));
    }

    /** Une ligne : entité racine et identifiant. */
    record Ligne(String entite, Object id) {
    }
}
