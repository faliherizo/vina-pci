package ca.vinaitsolution.pci.extraction.infrastructure.secret.adaptateur;

import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 256 bits d'aléa cryptographique, en Base64 URL sans remplissage (43 caractères admis dans un en-tête {@code Bearer}) ; empreinte par
 * l'algorithme désigné à la construction (SHA-256 en production).
 */
public class GenerateurSecretAdaptateur implements GenerateurSecret {

    public static final String SHA_256 = "SHA-256";
    static final int OCTETS = 32;

    private final SecureRandom aleatoire = new SecureRandom();
    private final String algorithme;

    public GenerateurSecretAdaptateur(String algorithme) {
        this.algorithme = algorithme;
    }

    @Override
    public SecretCle nouveau() {
        byte[] octets = new byte[OCTETS];
        aleatoire.nextBytes(octets);
        return new SecretCle(Base64.getUrlEncoder().withoutPadding().encodeToString(octets));
    }

    @Override
    public EmpreinteSecret empreinte(SecretCle secret) {
        try {
            return new EmpreinteSecret(HexFormat.of().formatHex(MessageDigest.getInstance(algorithme)
                    .digest(secret.valeur().getBytes(StandardCharsets.US_ASCII))));
        } catch (NoSuchAlgorithmException absent) {
            throw new IllegalStateException("algorithme d'empreinte indisponible : " + algorithme, absent);
        }
    }
}
