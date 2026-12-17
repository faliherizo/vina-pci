package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import jakarta.persistence.OptimisticLockException;
import org.hibernate.StaleStateException;
import org.springframework.dao.OptimisticLockingFailureException;

/**
 * Écriture refusée parce que la ligne a changé depuis sa lecture (ADR 0069) : la version lue n'est plus celle de la base, quelle que
 * soit la couche qui enveloppe l'erreur (Hibernate, JPA ou Spring). Rien n'a été écrit : la transaction est annulée entière.
 */
public final class VersionPerimee {

    private VersionPerimee() {
    }

    public static boolean estEnCause(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (cause instanceof OptimisticLockException || cause instanceof StaleStateException
                    || cause instanceof OptimisticLockingFailureException) {
                return true;
            }
        }
        return false;
    }
}
