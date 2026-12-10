package ca.vinaitsolution.pci.soutien.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Le fil d'un billet est borné : au-delà, ouvrir un nouveau billet. */
public class FilComplet extends RegleMetierViolee {

    public static final String CODE = "soutien.fil-complet";

    public FilComplet() {
        super(CODE);
    }
}
