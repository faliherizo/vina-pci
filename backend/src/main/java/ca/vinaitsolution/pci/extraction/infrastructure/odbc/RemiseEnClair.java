package ca.vinaitsolution.pci.extraction.infrastructure.odbc;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;

/**
 * SQL Server : un utilisateur contenu ne s'y crée qu'avec son mot de passe ({@code CREATE USER ... WITH PASSWORD}), le moteur
 * n'acceptant pas de hachage importé pour un utilisateur de base. Le mot de passe est donc remis une seule fois, sur la connexion
 * chiffrée de l'API ({@code encrypt=true}), à une procédure qui le valide ; SQL Server n'en conserve que le hachage. Mode réservé à
 * la démonstration et aux installations sans Entra ID ; en production, le compte est une identité Entra sans secret géré par la
 * plateforme (ADR 0064).
 */
public final class RemiseEnClair implements RemiseMotDePasseOdbc {

    @Override
    public String remettre(MotDePasseOdbc motDePasse) {
        return motDePasse.valeur();
    }
}
