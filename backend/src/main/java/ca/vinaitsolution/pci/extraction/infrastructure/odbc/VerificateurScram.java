package ca.vinaitsolution.pci.extraction.infrastructure.odbc;

import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Vérificateur SCRAM-SHA-256 d'un mot de passe (RFC 5802, RFC 7677), au format que PostgreSQL conserve dans {@code pg_authid} :
 * {@code SCRAM-SHA-256$<itérations>:<sel>$<StoredKey>:<ServerKey>}. Transmis à la base à la place du mot de passe, il évite que
 * celui-ci n'y arrive en clair, même dans un journal d'instructions (ST-74, ADR 0064). Le mot de passe, généré par la plateforme, est
 * en ASCII : la normalisation SASLprep est alors l'identité.
 */
public final class VerificateurScram {

    public static final String PBKDF2 = "PBKDF2WithHmacSHA256";
    static final int ITERATIONS = 4096;
    private static final String HMAC = "HmacSHA256";

    private final String derivation;

    /** @param derivation fonction de dérivation de la clé ({@link #PBKDF2} en production) */
    public VerificateurScram(String derivation) {
        this.derivation = derivation;
    }

    public String calculer(String motDePasse, byte[] sel) {
        try {
            byte[] sale = SecretKeyFactory.getInstance(derivation)
                    .generateSecret(new PBEKeySpec(motDePasse.toCharArray(), sel, ITERATIONS, 256)).getEncoded();
            byte[] cleStockee = MessageDigest.getInstance("SHA-256").digest(hmac(sale, "Client Key"));
            byte[] cleServeur = hmac(sale, "Server Key");
            Base64.Encoder base64 = Base64.getEncoder();
            return "SCRAM-SHA-256$" + ITERATIONS + ":" + base64.encodeToString(sel) + "$" + base64.encodeToString(cleStockee) + ":"
                    + base64.encodeToString(cleServeur);
        } catch (GeneralSecurityException absent) {
            throw new IllegalStateException("SCRAM-SHA-256 indisponible : " + derivation, absent);
        }
    }

    private static byte[] hmac(byte[] cle, String message) throws GeneralSecurityException {
        Mac mac = Mac.getInstance(HMAC);
        mac.init(new SecretKeySpec(cle, HMAC));
        return mac.doFinal(message.getBytes(StandardCharsets.US_ASCII));
    }
}
