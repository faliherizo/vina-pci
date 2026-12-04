package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.ContexteJournal;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Refus de sécurité (401, 403) : annoncé au SIEM (ST-40, R-4), puis rendu par {@code TraitementErreursController} au format RFC 9457.
 * L'entrée ne porte que la méthode et le statut : le chemin peut contenir un identifiant, il n'est pas journalisé.
 */
public final class TraitementRefusAcces implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JournalSiem siem;
    private final HandlerExceptionResolver resolveur;

    public TraitementRefusAcces(JournalSiem siem, HandlerExceptionResolver resolveur) {
        this.siem = siem;
        this.resolveur = resolveur;
    }

    @Override
    public void commence(HttpServletRequest requete, HttpServletResponse reponse, AuthenticationException exception) {
        consigner(FaitSiem.echoue(CategorieSiem.AUTHENTIFICATION, "authentification-refusee"), requete, HttpStatus.UNAUTHORIZED);
        resolveur.resolveException(requete, reponse, null, exception);
    }

    @Override
    public void handle(HttpServletRequest requete, HttpServletResponse reponse, AccessDeniedException exception) {
        consigner(FaitSiem.echoue(CategorieSiem.ACCES, "acces-refuse"), requete, HttpStatus.FORBIDDEN);
        resolveur.resolveException(requete, reponse, null, exception);
    }

    private void consigner(FaitSiem fait, HttpServletRequest requete, HttpStatus statut) {
        siem.consigner(fait.avec("http.request.method", requete.getMethod())
                .avec("http.response.status_code", String.valueOf(statut.value()))
                .avec(FaitSiem.LOCATAIRE, ContexteJournal.valeur(ContexteJournal.LOCATAIRE).orElse(null))
                .avec(FaitSiem.ACTEUR, ContexteJournal.valeur(ContexteJournal.UTILISATEUR).orElse(null)));
    }
}
