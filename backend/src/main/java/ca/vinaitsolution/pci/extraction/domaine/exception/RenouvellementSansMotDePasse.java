package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/** Un compte ENTRA n'a pas de mot de passe à renouveler (ST-77, CA-5) : son secret relève d'Entra ID ; il se révoque seulement. */
public class RenouvellementSansMotDePasse extends RegleMetierViolee {

    public static final String CODE = "extraction.compte-odbc-sans-mot-de-passe";

    public RenouvellementSansMotDePasse() {
        super(CODE);
    }
}
