package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucune clé de cet identifiant dans le tenant, ou clé d'une autre personne (qui n'en apprend pas l'existence). */
public class CleExtractionIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "extraction.cle-introuvable";

    public CleExtractionIntrouvable() {
        super(CODE);
    }
}
