package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Portée de la console plateforme (ADR 0011) : rend visible tout le registre des tenants, et lui seul (la politique RLS des
 * autres tables l'ignore). Portée transaction. Réservée au module {@code locataire} (règle ArchUnit).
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
