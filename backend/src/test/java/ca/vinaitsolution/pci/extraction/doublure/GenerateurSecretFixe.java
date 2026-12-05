package ca.vinaitsolution.pci.extraction.doublure;

import ca.vinaitsolution.pci.extraction.application.port.GenerateurSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.EmpreinteSecret;
import ca.vinaitsolution.pci.extraction.domaine.valeur.SecretCle;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Secret toujours identique, empreinte SHA-256 réelle : clés reproductibles dans les tests. */
public final class GenerateurSecretFixe implements GenerateurSecret {

    @Override
    public SecretCle nouveau() {
        return ExtractionFabrique.SECRET;
    }

    @Override
    public EmpreinteSecret empreinte(SecretCle secret) {
        try {
            return new EmpreinteSecret(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(secret.valeur().getBytes(StandardCharsets.US_ASCII))));
        } catch (NoSuchAlgorithmException absent) {
            throw new IllegalStateException(absent);
        }
    }
}
