package ca.vinaitsolution.pci.identiteoidc.infrastructure.keycloak.adaptateur;

import ca.vinaitsolution.pci.identiteoidc.domaine.exception.DefiAntiRobotInvalideException;
import ca.vinaitsolution.pci.identiteoidc.domaine.port.RegistreDefi;
import ca.vinaitsolution.pci.identiteoidc.domaine.valeur.DefiAntiRobot;

import org.keycloak.sessions.AuthenticationSessionModel;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

/**
 * Défi conservé dans les notes de la session d'authentification Keycloak : côté serveur, propre à l'onglet de connexion,
 * détruit avec elle. Le nombre secret n'y figure pas.
 */
public final class RegistreDefiNotesSession implements RegistreDefi {

    public static final String NOTE_SEL = "pci.defi-anti-robot.sel";
    public static final String NOTE_EMPREINTE = "pci.defi-anti-robot.empreinte";
    public static final String NOTE_BORNE = "pci.defi-anti-robot.borne";
    public static final String NOTE_ECHEANCE = "pci.defi-anti-robot.echeance";

    private final AuthenticationSessionModel session;

    public RegistreDefiNotesSession(AuthenticationSessionModel session) {
        this.session = Objects.requireNonNull(session, "session");
    }

    @Override
    public void conserver(DefiAntiRobot defi) {
        session.setAuthNote(NOTE_SEL, defi.sel());
        session.setAuthNote(NOTE_EMPREINTE, defi.empreinte());
        session.setAuthNote(NOTE_BORNE, Integer.toString(defi.borne()));
        session.setAuthNote(NOTE_ECHEANCE, Long.toString(defi.echeance().toEpochMilli()));
    }

    @Override
    public Optional<DefiAntiRobot> retirer() {
        String sel = session.getAuthNote(NOTE_SEL);
        String empreinte = session.getAuthNote(NOTE_EMPREINTE);
        String borne = session.getAuthNote(NOTE_BORNE);
        String echeance = session.getAuthNote(NOTE_ECHEANCE);
        session.removeAuthNote(NOTE_SEL);
        session.removeAuthNote(NOTE_EMPREINTE);
        session.removeAuthNote(NOTE_BORNE);
        session.removeAuthNote(NOTE_ECHEANCE);
        if (sel == null || empreinte == null || borne == null || echeance == null) {
            return Optional.empty();
        }
        return lire(sel, empreinte, borne, echeance);
    }

    /** Une note altérée vaut une absence de défi : la soumission sera refusée et un nouveau défi présenté. */
    private static Optional<DefiAntiRobot> lire(String sel, String empreinte, String borne, String echeance) {
        try {
            return Optional.of(new DefiAntiRobot(sel, empreinte, Integer.parseInt(borne), Instant.ofEpochMilli(Long.parseLong(echeance))));
        } catch (NumberFormatException | DefiAntiRobotInvalideException e) {
            return Optional.empty();
        }
    }
}
