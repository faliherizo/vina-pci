package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.ConflitMetier;

/**
 * Cette identité Entra a déjà un compte ODBC dans la base (ST-77) : une identité ne correspond qu'à un utilisateur de la base, donc à
 * un seul tenant. Le code ne dit pas lequel.
 */
public class IdentiteEntraDejaRattachee extends ConflitMetier {

    public static final String CODE = "extraction.identite-entra-deja-rattachee";

    public IdentiteEntraDejaRattachee() {
        super(CODE);
    }
}
