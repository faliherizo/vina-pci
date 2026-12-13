package ca.vinaitsolution.pci.identiteoidc.integration;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Code TOTP (RFC 6238 : HMAC-SHA1, 6 chiffres, pas de 30 s), calculé comme une application d'authentification à partir du secret que
 * Keycloak publie dans le formulaire d'enrôlement (clé = octets du secret). Réservé aux essais.
 */
final class Totp {

    private static final int PAS_SECONDES = 30;
    private static final int MODULO = 1_000_000;

    private Totp() {
    }

    static String code(String secret, Instant moment) {
        return String.format("%06d", valeur(secret, moment.getEpochSecond() / PAS_SECONDES));
    }

    /** Code à coup sûr refusé : ni celui du pas courant ni ceux des pas voisins tolérés. */
    static String faux(String secret, Instant moment) {
        long pas = moment.getEpochSecond() / PAS_SECONDES;
        int candidat = (valeur(secret, pas) + MODULO / 2) % MODULO;
        while (candidat == valeur(secret, pas - 1) || candidat == valeur(secret, pas + 1)) {
            candidat = (candidat + 1) % MODULO;
        }
        return String.format("%06d", candidat);
    }

    private static int valeur(String secret, long pas) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] empreinte = mac.doFinal(ByteBuffer.allocate(Long.BYTES).putLong(pas).array());
            int decalage = empreinte[empreinte.length - 1] & 0x0f;
            int binaire = ((empreinte[decalage] & 0x7f) << 24) | ((empreinte[decalage + 1] & 0xff) << 16)
                | ((empreinte[decalage + 2] & 0xff) << 8) | (empreinte[decalage + 3] & 0xff);
            return binaire % MODULO;
        } catch (GeneralSecurityException erreur) {
            throw new IllegalStateException("HMAC-SHA1 indisponible", erreur);
        }
    }
}
