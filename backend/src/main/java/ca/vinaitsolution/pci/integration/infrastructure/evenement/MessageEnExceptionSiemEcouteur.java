package ca.vinaitsolution.pci.integration.infrastructure.evenement;

import ca.vinaitsolution.pci.integration.domaine.evenement.MessageEnException;
import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Annonce au SIEM chaque message d'interface passé en exception (connecteur seulement, jamais le contenu). Après la validation
 * de la transaction du fait : un fait annulé n'est pas annoncé, et une panne du journal ne peut annuler le fait ; hors
 * transaction, il est annoncé aussitôt (ST-40, ADR 0042).
 */
@Component
public class MessageEnExceptionSiemEcouteur {

    private final JournalSiem siem;

    public MessageEnExceptionSiemEcouteur(JournalSiem siem) {
        this.siem = siem;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void annoncer(MessageEnException fait) {
        siem.consigner(FaitSiem.echoue(CategorieSiem.PROCESSUS, "message-integration-en-exception")
                .avec(FaitSiem.LOCATAIRE, fait.locataire().valeur().toString())
                .avec("labels.connecteur", fait.connecteur().toString()));
    }
}
