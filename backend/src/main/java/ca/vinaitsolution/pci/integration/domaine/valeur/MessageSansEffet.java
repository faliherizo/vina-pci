package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;

/**
 * Message reconnu dont la plateforme n'a pas l'usage (ST-51 : {@code SIU^S26}, absence de l'usager) : il est accusé et journalisé
 * « sans effet », jamais mis en exception, et son contenu n'est pas analysé au-delà de l'en-tête.
 */
public record MessageSansEffet(String evenement, String controle) implements MessageHl7 {

    public MessageSansEffet {
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(controle, "controle");
    }
}
