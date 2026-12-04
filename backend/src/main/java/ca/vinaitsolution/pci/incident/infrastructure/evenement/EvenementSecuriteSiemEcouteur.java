package ca.vinaitsolution.pci.incident.infrastructure.evenement;

import ca.vinaitsolution.pci.incident.domaine.evenement.EvenementSecuriteSignale;
import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Annonce au SIEM chaque événement de sécurité détecté. Après la validation de la transaction du fait : un fait annulé n'est pas
 * annoncé, et une panne du journal ne peut annuler le fait ; hors transaction, il est annoncé aussitôt (ST-40, ADR 0042).
 */
@Component
public class EvenementSecuriteSiemEcouteur {

    private final JournalSiem siem;

    public EvenementSecuriteSiemEcouteur(JournalSiem siem) {
        this.siem = siem;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void annoncer(EvenementSecuriteSignale fait) {
        siem.consigner(FaitSiem.reussi(CategorieSiem.INTRUSION, "evenement-securite-signale")
                .avec(FaitSiem.LOCATAIRE, fait.locataire().valeur().toString())
                .avec("event.id", fait.evenement().toString()));
    }
}
