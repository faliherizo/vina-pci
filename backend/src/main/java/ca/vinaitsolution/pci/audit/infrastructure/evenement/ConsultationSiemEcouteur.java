package ca.vinaitsolution.pci.audit.infrastructure.evenement;

import ca.vinaitsolution.pci.audit.domaine.evenement.ConsultationConsignee;
import ca.vinaitsolution.pci.commun.infrastructure.journal.CategorieSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.FaitSiem;
import ca.vinaitsolution.pci.commun.infrastructure.journal.JournalSiem;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.Locale;

/**
 * Annonce au SIEM chaque consultation sensible consignée (démasquage, export nominatif, transmission externe), sans le patient
 * consulté. Après la validation de la transaction du fait : un fait annulé n'est pas annoncé, et une panne du journal ne peut
 * annuler le fait ; hors transaction, il est annoncé aussitôt (ST-40, ADR 0042).
 */
@Component
public class ConsultationSiemEcouteur {

    private final JournalSiem siem;

    public ConsultationSiemEcouteur(JournalSiem siem) {
        this.siem = siem;
    }

    @TransactionalEventListener(fallbackExecution = true)
    public void annoncer(ConsultationConsignee fait) {
        siem.consigner(FaitSiem.reussi(CategorieSiem.DONNEES, action(fait.nature()))
                .avec(FaitSiem.LOCATAIRE, fait.locataire().valeur().toString())
                .avec(FaitSiem.ACTEUR, fait.acteur()));
    }

    /** DEMASQUAGE_IDENTIFIANT → « demasquage-identifiant » : code stable, en minuscules et tirets comme les autres actions. */
    static String action(String nature) {
        return nature.toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
