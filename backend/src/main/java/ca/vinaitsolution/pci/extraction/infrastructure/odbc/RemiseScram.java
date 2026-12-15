package ca.vinaitsolution.pci.extraction.infrastructure.odbc;

import ca.vinaitsolution.pci.extraction.domaine.valeur.MotDePasseOdbc;

import java.security.SecureRandom;

/**
 * PostgreSQL : le mot de passe n'arrive à la base qu'en vérificateur SCRAM-SHA-256, de sel neuf à chaque remise ; il n'y figure donc
 * jamais en clair, même dans un journal d'instructions (ADR 0064).
 */
public final class RemiseScram implements RemiseMotDePasseOdbc {

    static final int OCTETS_SEL = 16;

    private final VerificateurScram scram;
    private final SecureRandom aleatoire = new SecureRandom();

    public RemiseScram(VerificateurScram scram) {
        this.scram = scram;
    }

    @Override
    public String remettre(MotDePasseOdbc motDePasse) {
        byte[] sel = new byte[OCTETS_SEL];
        aleatoire.nextBytes(sel);
        return scram.calculer(motDePasse.valeur(), sel);
    }
}
