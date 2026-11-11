package ca.vinaitsolution.pci.integration.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Plusieurs patients du tenant portent l'identifiant transmis : jamais de fusion silencieuse. */
public class IdentiteAmbigue extends RegleMetierViolee {

    public static final String CODE = "patient.identite.ambigue";

    public IdentiteAmbigue() {
        super(CODE);
    }
}
