package ca.vinaitsolution.pci.extraction.application.port;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

/** Nom et mot de passe imprévisibles d'un compte ODBC (injectés : tests déterministes). */
public interface GenerateurCompteOdbc {

    NomCompteOdbc nom();

    MotDePasseOdbc motDePasse();
}
