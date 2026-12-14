package ca.vinaitsolution.pci.extraction.infrastructure.odbc.adaptateur;

import ca.vinaitsolution.pci.extraction.application.port.GenerateurCompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.NomCompteOdbc;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * Nom de 64 bits et mot de passe de 256 bits d'aléa cryptographique (ST-74). Le mot de passe est en Base64 URL sans remplissage :
 * ASCII seulement, sans caractère qu'une chaîne de connexion ODBC devrait échapper.
 */
public class GenerateurCompteOdbcAdaptateur implements GenerateurCompteOdbc {

    static final int OCTETS_NOM = 8;
    static final int OCTETS_MOT_DE_PASSE = 32;

    private final SecureRandom aleatoire = new SecureRandom();

    @Override
    public NomCompteOdbc nom() {
        return new NomCompteOdbc("odbc_" + HexFormat.of().formatHex(octets(OCTETS_NOM)));
    }

    @Override
    public MotDePasseOdbc motDePasse() {
        return new MotDePasseOdbc(Base64.getUrlEncoder().withoutPadding().encodeToString(octets(OCTETS_MOT_DE_PASSE)));
    }

    private byte[] octets(int nombre) {
        byte[] octets = new byte[nombre];
        aleatoire.nextBytes(octets);
        return octets;
    }
}
