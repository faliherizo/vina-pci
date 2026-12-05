package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.analytique.infrastructure.securite.ReglesAccesAnalytique;
import ca.vinaitsolution.pci.extraction.domaine.valeur.JetonCleExtraction;
import ca.vinaitsolution.pci.extraction.domaine.valeur.PermissionExtraction;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-45 (ADR 0049) : une clé n'ouvre que la lecture des flux. Les constantes de {@code commun} répètent celles des modules analytique
 * et extraction (le socle ne dépend d'aucun module) : ce test garde les copies égales.
 */
class PorteeExtractionTest {

    @Test
    void doitAdmettreLaLectureDUnFlux() {
        // Act
        boolean estAdmise = PorteeExtraction.admet("GET", "/api/v1/analytique/flux/cas");

        // Assert
        assertThat(estAdmise).isTrue();
    }

    @Test
    void doitRefuserToutAutreVerbeSurUnFlux() {
        // Act
        boolean estAdmise = PorteeExtraction.admet("POST", "/api/v1/analytique/flux/cas");

        // Assert
        assertThat(estAdmise).isFalse();
    }

    @Test
    void doitRefuserUneRouteHorsDesFlux() {
        // Act
        boolean estAdmise = PorteeExtraction.admet("GET", "/api/v1/analytique/indicateurs");

        // Assert
        assertThat(estAdmise).isFalse();
    }

    @Test
    void doitReconnaitreUneCleAvantToutDecodage() {
        // Act
        boolean estCle = PorteeExtraction.estCle("pci_ext_quelconque");

        // Assert
        assertThat(estCle).isTrue();
    }

    @Test
    void doitNePasPrendreUnJetonSignePourUneCle() {
        // Act
        boolean estCle = PorteeExtraction.estCle("eyJhbGciOiJIUzI1NiJ9.e30.signature");

        // Assert
        assertThat(estCle).isFalse();
    }

    @Test
    void doitReconnaitreUneSessionOuverteParUneCle() {
        // Arrange
        Jwt session = Jwt.withTokenValue("cle").header("typ", "extraction").claim("portee", "extraction")
                .issuedAt(Instant.EPOCH).expiresAt(Instant.EPOCH.plusSeconds(60)).build();

        // Act
        boolean estExtraction = PorteeExtraction.estExtraction(session);

        // Assert
        assertThat(estExtraction).isTrue();
    }

    @Test
    void doitGarderLaRacineDesFluxEgaleACelleDeLAnalytique() {
        // Act
        String racine = PorteeExtraction.RACINE_FLUX;

        // Assert
        assertThat(racine).isEqualTo(ReglesAccesAnalytique.FLUX + "/");
    }

    @Test
    void doitGarderLePrefixeEtLaPermissionEgauxACeuxDuModuleExtraction() {
        // Act
        String prefixe = PorteeExtraction.PREFIXE_CLE;

        // Assert
        assertThat(prefixe).isEqualTo(JetonCleExtraction.PREFIXE);
        assertThat(PorteeExtraction.PERMISSION_CLE).isEqualTo(PermissionExtraction.UTILISER.code());
    }
}
