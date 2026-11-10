package ca.vinaitsolution.pci.support;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/** Jetons HS256 signés avec le secret du profil de test : la chaîne de sécurité réelle est exercée (pas de jeton simulé). */
public final class Jetons {

    static final String SECRET = "secret-de-test-pci-non-confidentiel-de-32-octets";

    private Jetons() {
    }

    public static String porteur(UUID locataire, String... permissions) {
        return "Bearer " + signer(new JWTClaimsSet.Builder().subject("utilisateur-test")
                .claim("locataire", locataire.toString()).claim("permissions", List.of(permissions)));
    }

    public static String porteurSansLocataire(String... permissions) {
        return "Bearer " + signer(new JWTClaimsSet.Builder().subject("utilisateur-test")
                .claim("permissions", List.of(permissions)));
    }

    private static String signer(JWTClaimsSet.Builder revendications) {
        Instant maintenant = Instant.now();
        JWTClaimsSet jeton = revendications.issueTime(Date.from(maintenant))
                .expirationTime(Date.from(maintenant.plus(Duration.ofMinutes(5)))).build();
        SignedJWT signe = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), jeton);
        try {
            signe.sign(new MACSigner(SECRET.getBytes(StandardCharsets.UTF_8)));
        } catch (JOSEException exception) {
            throw new IllegalStateException(exception);
        }
        return signe.serialize();
    }
}
