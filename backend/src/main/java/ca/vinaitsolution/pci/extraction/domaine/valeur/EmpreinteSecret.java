package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Empreinte du secret (SHA-256 hexadécimal), seule conservée : une fuite de la table n'ouvre aucun accès. Le secret, aléatoire et long,
 * rend un sel inutile ; la comparaison se fait à temps constant.
 */
public record EmpreinteSecret(String valeur) {

    private static final Pattern FORME = Pattern.compile("[0-9a-f]{64}");

    public EmpreinteSecret {
        Objects.requireNonNull(valeur, "valeur");
        if (!FORME.matcher(valeur).matches()) {
            throw new IllegalArgumentException("Empreinte invalide");
        }
    }

    public boolean correspond(EmpreinteSecret presentee) {
        return MessageDigest.isEqual(valeur.getBytes(StandardCharsets.US_ASCII), presentee.valeur().getBytes(StandardCharsets.US_ASCII));
    }
}
