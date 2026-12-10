package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Portée de la console plateforme (ADR 0011) : rend visible tout le registre des tenants. Seules les autres tables dont la
 * politique RLS l'admet explicitement y répondent : les billets envoyés au soutien de l'éditeur (ADR 0060) ; toutes les autres
 * l'ignorent. Portée transaction. Réservée au module {@code locataire} et aux adaptateurs de persistance du module
 * {@code soutien} (règle ArchUnit).
 */
@Component
public class PorteePlateforme {

    private final ContexteSession session;

    public PorteePlateforme(ContexteSession session) {
        this.session = session;
    }

    public void appliquer() {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("La portée plateforme exige une transaction");
        }
        session.declarer(VariableSession.PORTEE, "plateforme");
    }
}
