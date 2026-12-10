package ca.vinaitsolution.pci.soutien.infrastructure.securite;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Borne le corps d'un signalement avant toute lecture (ST-68, OWASP API4 — consommation de ressources) : la capture y voyage en
 * base64, et le corps entier serait sinon désérialisé avant que le domaine ne refuse une capture trop lourde. Le relais nginx
 * applique la même borne ; ce filtre la garantit aussi quand l'API est jointe sans lui. Un corps sans longueur annoncée (envoi
 * fragmenté) est refusé en 411 : sa taille ne se vérifie qu'en le lisant.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class LimiteCorpsSignalementFiltre extends OncePerRequestFilter {

    /** Capture de 3 Mio en base64 (4 Mio), plus le texte du signalement, avec marge. */
    static final long TAILLE_MAXIMALE = 5L * 1024 * 1024;

    private static final String SIGNALEMENT = "/api/v1/soutien/billets";

    @Override
    protected boolean shouldNotFilter(HttpServletRequest requete) {
        return !"POST".equals(requete.getMethod()) || !SIGNALEMENT.equals(requete.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine)
            throws ServletException, IOException {
        long taille = requete.getContentLengthLong();
        if (taille < 0) {
            reponse.sendError(HttpServletResponse.SC_LENGTH_REQUIRED);
            return;
        }
        if (taille > TAILLE_MAXIMALE) {
            reponse.sendError(HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE);
            return;
        }
        chaine.doFilter(requete, reponse);
    }
}
