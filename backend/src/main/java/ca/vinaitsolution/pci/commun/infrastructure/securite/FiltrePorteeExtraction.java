package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.ContexteJournal;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

/**
 * Une session ouverte par une clé d'extraction (ST-45, ADR 0049) ne lit que les flux d'extraction : toute autre route est refusée (403),
 * quelles que soient les permissions de la personne. Chaque lecture servie (statut inférieur à 400, donc autorisée) est consignée au SIEM (B.9.1, B.10.14) avec la clé utilisée.
 */
public class FiltrePorteeExtraction extends OncePerRequestFilter {

    static final String CHAMP_CLE = "pci.extraction.cle";
    /** Route lue (B.9.1 : identifier ce qui est lu) ; jamais de paramètre de requête, qui pourrait porter une donnée. */
    static final String CHAMP_ROUTE = "pci.extraction.route";
    /** Une lecture n'est consignée réussie qu'après l'autorisation et la réponse : un 4xx ou 5xx n'a rien divulgué. */
    static final int PREMIER_ECHEC = 400;

    private final TraitementRefusAcces refus;
    private final JournalSiem siem;

    public FiltrePorteeExtraction(TraitementRefusAcces refus, JournalSiem siem) {
        this.refus = refus;
        this.siem = siem;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain chaine)
            throws ServletException, IOException {
        Optional<Jwt> cle = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance).map(authentification -> ((JwtAuthenticationToken) authentification).getToken())
                .filter(PorteeExtraction::estExtraction);
        if (cle.isEmpty()) {
            chaine.doFilter(requete, reponse);
            return;
        }
        String chemin = requete.getRequestURI().substring(requete.getContextPath().length());
        if (!PorteeExtraction.admet(requete.getMethod(), chemin)) {
            refus.handle(requete, reponse, new AccessDeniedException("Route fermée à une clé d'extraction"));
            return;
        }
        chaine.doFilter(requete, reponse);
        if (reponse.getStatus() < PREMIER_ECHEC) {
            siem.consigner(FaitSiem.reussi(CategorieSiem.DONNEES, "extraction-lue")
                    .avec(CHAMP_CLE, cle.get().getClaimAsString(RevendicationsJeton.CLE_EXTRACTION))
                    .avec(CHAMP_ROUTE, chemin)
                    .avec(FaitSiem.LOCATAIRE, ContexteJournal.valeur(ContexteJournal.LOCATAIRE).orElse(null))
                    .avec(FaitSiem.ACTEUR, ContexteJournal.valeur(ContexteJournal.UTILISATEUR).orElse(null)));
        }
    }
}
