package ca.vinaitsolution.pci.identite.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Seul un utilisateur désactivé peut être réactivé. */
public class UtilisateurDejaActif extends RegleMetierViolee {

    public static final String CODE = "identite.utilisateur.deja-actif";

    public UtilisateurDejaActif() {
        super(CODE);
    }
}
