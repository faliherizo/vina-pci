package ca.vinaitsolution.pci.extraction.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RessourceIntrouvable;

/** Aucun compte ODBC actif de ce nom dans le tenant : révoqué, inconnu ou d'un autre tenant (qui n'en apprend pas l'existence). */
public class CompteOdbcIntrouvable extends RessourceIntrouvable {

    public static final String CODE = "extraction.compte-odbc-introuvable";

    public CompteOdbcIntrouvable() {
        super(CODE);
    }
}
