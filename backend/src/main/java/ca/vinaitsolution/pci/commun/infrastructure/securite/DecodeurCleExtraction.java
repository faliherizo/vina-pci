package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.application.port.VerificationCleExtraction;
import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;
import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;

import java.util.Objects;

/**
 * Clé d'extraction personnelle (ST-45, ADR 0049) : Excel (Power Query) et Power BI ne savent pas obtenir un jeton OIDC ; ils présentent
 * une clé émise par la personne dans la solution. La clé est vérifiée (inconnue, révoquée ou expirée : 401), puis traduite en une session
 * de portée {@value RevendicationsJeton#PORTEE_EXTRACTION} au nom de la personne. Tout autre jeton suit le décodeur délégué.
 */
public class DecodeurCleExtraction implements JwtDecoder {

    static final String EMETTEUR = "urn:pci:extraction";

    private final JwtDecoder delegue;
    private final VerificationCleExtraction verification;

    public DecodeurCleExtraction(JwtDecoder delegue, VerificationCleExtraction verification) {
        this.delegue = Objects.requireNonNull(delegue, "delegue");
        this.verification = Objects.requireNonNull(verification, "verification");
    }

    @Override
    public Jwt decode(String jeton) {
        if (!PorteeExtraction.estCle(jeton)) {
            return delegue.decode(jeton);
        }
        CleExtractionVerifieeVue cle = verification.verifier(jeton)
                .orElseThrow(() -> new BadJwtException("Clé d'extraction refusée"));
        return Jwt.withTokenValue(jeton).header("typ", RevendicationsJeton.PORTEE_EXTRACTION)
                .issuer(EMETTEUR).subject(cle.sujet()).issuedAt(cle.emiseLe()).expiresAt(cle.expireLe())
                .claim(RevendicationsJeton.LOCATAIRE, cle.locataire().valeur().toString())
                .claim(RevendicationsJeton.PORTEE, RevendicationsJeton.PORTEE_EXTRACTION)
                .claim(RevendicationsJeton.CLE_EXTRACTION, cle.cle().toString())
                .build();
    }
}
