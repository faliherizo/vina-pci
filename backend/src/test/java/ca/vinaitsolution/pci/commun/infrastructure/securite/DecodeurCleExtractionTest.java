package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.application.vue.CleExtractionVerifieeVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** ST-45 (ADR 0049) : une clé vérifiée devient une session de portée extraction ; refusée, elle est un 401 ; un jeton signé suit son décodeur. */
class DecodeurCleExtractionTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final UUID CLE = UUID.randomUUID();
    private static final Instant EMISE = Instant.parse("2026-12-01T14:00:00Z");
    private static final Instant ECHEANCE = Instant.parse("2026-12-31T14:00:00Z");
    private static final Jwt SIGNE = Jwt.withTokenValue("signe").header("alg", "HS256").subject("oidc")
            .issuedAt(EMISE).expiresAt(ECHEANCE).build();

    private final DecodeurCleExtraction decodeur = new DecodeurCleExtraction(jeton -> SIGNE,
            cle -> "pci_ext_admise".equals(cle)
                    ? Optional.of(new CleExtractionVerifieeVue(LOCATAIRE, "analyste-1", CLE, EMISE, ECHEANCE)) : Optional.empty());

    @Test
    void doitOuvrirUneSessionDePorteeExtractionAuNomDeLaProprietaire() {
        // Act
        Jwt session = decodeur.decode("pci_ext_admise");

        // Assert
        assertThat(session.getSubject()).isEqualTo("analyste-1");
        assertThat(session.getClaimAsString("locataire")).isEqualTo(LOCATAIRE.valeur().toString());
        assertThat(session.getClaimAsString("portee")).isEqualTo("extraction");
        assertThat(session.getClaimAsString("pci_cle_extraction")).isEqualTo(CLE.toString());
        assertThat(session.getExpiresAt()).isEqualTo(ECHEANCE);
        assertThat(session.getClaimAsString("iss")).isEqualTo(DecodeurCleExtraction.EMETTEUR);
    }

    @Test
    void doitRefuserUneCleNonAdmise() {
        // Act & Assert
        assertThatThrownBy(() -> decodeur.decode("pci_ext_refusee")).isInstanceOf(BadJwtException.class);
    }

    @Test
    void doitConfierUnJetonSigneAuDecodeurDelegue() {
        // Act
        Jwt session = decodeur.decode("eyJhbGciOiJIUzI1NiJ9.e30.signature");

        // Assert
        assertThat(session).isSameAs(SIGNE);
    }
}
