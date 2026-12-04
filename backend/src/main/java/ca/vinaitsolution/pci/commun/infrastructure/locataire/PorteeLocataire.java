package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Défense en profondeur (RLS, ADR 0004) : chaque transaction déclare son tenant dans {@code app.locataire_id}, que la politique
 * de chaque table compare à {@code locataire_id}. Portée transaction (voir {@link ContexteSession}) : rien ne fuit vers la
 * requête suivante qui réutilise la connexion. Oublier l'appel échoue fermé (aucune ligne visible).
 */
@Component
public class PorteeLocataire {

    private final ContexteSession session;

    public PorteeLocataire(ContexteSession session) {
        this.session = session;
    }

    public void appliquer(LocataireId locataire) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("La portée du tenant exige une transaction");
        }
        session.declarer(VariableSession.LOCATAIRE, locataire.valeur().toString());
    }
}
