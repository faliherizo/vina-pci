package ca.vinaitsolution.pci.extraction.infrastructure.odbc;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;

/**
 * Forme sous laquelle le mot de passe d'un compte ODBC est remis à la base (ST-74, ADR 0064) : elle dépend du moteur
 * ({@code pci.sgbd.moteur}), le choix est une donnée de configuration ({@code ConfigurationExtraction}).
 */
public interface RemiseMotDePasseOdbc {

    String remettre(MotDePasseOdbc motDePasse);
}
