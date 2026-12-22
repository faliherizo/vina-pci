package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Session ouverte par une clé d'extraction (ST-45, ADR 0049) : seules les lectures de flux passent, chacune consignée au SIEM
 * avec sa clé et sa route (B.9.1) dès qu'elle a abouti ; les autres sessions ne sont pas concernées.
 */
class FiltrePorteeExtractionTest {

    private static final String FLUX = "/api/v1/analytique/flux/cas";

    private final TraitementRefusAcces refus = mock(TraitementRefusAcces.class);
    private final JournalSiem siem = mock(JournalSiem.class);
    private final FiltrePorteeExtraction filtre = new FiltrePorteeExtraction(refus, siem);
    private final List<String> servies = new ArrayList<>();

    @AfterEach
    void oublierLaSession() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doitLaisserPasserUneRequeteSansAuthentification() throws Exception {
        // Arrange
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", "/api/v1/patients");

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), chaine(200));

        // Assert
        assertThat(servies).containsExactly("/api/v1/patients");
        verify(siem, never()).consigner(any());
    }

    @Test
    void doitLaisserPasserUneSessionOrdinaireSurToutesLesRoutes() throws Exception {
        // Arrange
        authentifier(Map.of(RevendicationsJeton.PORTEE, RevendicationsJeton.PORTEE_PLATEFORME));
        MockHttpServletRequest requete = new MockHttpServletRequest("POST", "/api/v1/patients");

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), chaine(200));

        // Assert
        assertThat(servies).containsExactly("/api/v1/patients");
        verify(refus, never()).handle(any(), any(), any());
    }

    @Test
    void doitRefuserAUneCleToutAutreRouteQueLesFlux() throws Exception {
        // Arrange
        authentifier(Map.of(RevendicationsJeton.PORTEE, RevendicationsJeton.PORTEE_EXTRACTION, RevendicationsJeton.CLE_EXTRACTION, "cle-1"));
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", "/api/v1/patients");
        MockHttpServletResponse reponse = new MockHttpServletResponse();

        // Act
        filtre.doFilter(requete, reponse, chaine(200));

        // Assert
        assertThat(servies).isEmpty();
        verify(refus).handle(eq(requete), eq(reponse), any(AccessDeniedException.class));
        verify(siem, never()).consigner(any());
    }

    @Test
    void doitConsignerLaLectureServieAvecSaCleEtSaRouteSansLeContexte() throws Exception {
        // Arrange
        authentifier(Map.of(RevendicationsJeton.PORTEE, RevendicationsJeton.PORTEE_EXTRACTION, RevendicationsJeton.CLE_EXTRACTION, "cle-1"));
        MockHttpServletRequest requete = new MockHttpServletRequest("GET", "/pci" + FLUX);
        requete.setContextPath("/pci");
        ArgumentCaptor<FaitSiem> fait = ArgumentCaptor.forClass(FaitSiem.class);

        // Act
        filtre.doFilter(requete, new MockHttpServletResponse(), chaine(200));

        // Assert
        assertThat(servies).containsExactly("/pci" + FLUX);
        verify(siem).consigner(fait.capture());
        assertThat(fait.getValue()).isEqualTo(FaitSiem.reussi(CategorieSiem.DONNEES, "extraction-lue")
                .avec(FiltrePorteeExtraction.CHAMP_CLE, "cle-1").avec(FiltrePorteeExtraction.CHAMP_ROUTE, FLUX));
    }

    @ParameterizedTest
    @CsvSource({"399, 1", "400, 0", "500, 0"})
    void doitNeConsignerQueLesLecturesAbouties(int statut, int consignations) throws Exception {
        // Arrange
        authentifier(Map.of(RevendicationsJeton.PORTEE, RevendicationsJeton.PORTEE_EXTRACTION, RevendicationsJeton.CLE_EXTRACTION, "cle-1"));

        // Act
        filtre.doFilter(new MockHttpServletRequest("GET", FLUX), new MockHttpServletResponse(), chaine(statut));

        // Assert
        verify(siem, times(consignations)).consigner(any());
    }

    private FilterChain chaine(int statut) {
        return (requete, reponse) -> {
            servies.add(((HttpServletRequest) requete).getRequestURI());
            ((HttpServletResponse) reponse).setStatus(statut);
        };
    }

    private static void authentifier(Map<String, Object> revendications) {
        Jwt jeton = Jwt.withTokenValue("jeton").header("alg", "HS256").claims(champs -> champs.putAll(revendications))
                .issuedAt(Instant.parse("2026-12-01T00:00:00Z")).expiresAt(Instant.parse("2026-12-01T01:00:00Z")).build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jeton));
    }
}
