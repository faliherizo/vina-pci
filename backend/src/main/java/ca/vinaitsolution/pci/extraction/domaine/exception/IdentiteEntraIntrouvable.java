package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Entra ID ne connaît pas cette identité, ou le serveur n'est pas relié à Entra ID (ST-77) : aucun compte n'est consigné. */
public class IdentiteEntraIntrouvable extends RegleMetierViolee {

    public static final String CODE = "extraction.identite-entra-introuvable";

    public IdentiteEntraIntrouvable() {
        super(CODE);
    }
}
