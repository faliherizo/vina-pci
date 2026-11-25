package ca.vinaitsolution.pci.evenement.infrastructure.transaction.adaptateur;

import ca.vinaitsolution.pci.evenement.application.port.UniteDeTravailEvenement;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Supplier;

/** Transaction Spring : les adaptateurs et les écouteurs synchrones s'y joignent ; toute exception non vérifiée annule l'ensemble. */
@Component
public class UniteDeTravailEvenementAdaptateur implements UniteDeTravailEvenement {

    private final TransactionTemplate transaction;

    public UniteDeTravailEvenementAdaptateur(TransactionTemplate transaction) {
        this.transaction = transaction;
    }

    @Override
    public <T> T executer(Supplier<T> traitement) {
        return transaction.execute(statut -> traitement.get());
    }
}
