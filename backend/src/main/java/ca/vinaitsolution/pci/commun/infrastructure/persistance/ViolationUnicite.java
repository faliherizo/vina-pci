package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.springframework.dao.DuplicateKeyException;

import java.sql.SQLException;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Violation d'unicité, quelle que soit la couche qui l'enveloppe (ADR 0009) : {@link DuplicateKeyException} de Spring JDBC,
 * ou {@link SQLException} sous l'exception d'Hibernate : état {@value #UNICITE} (PostgreSQL), ou erreur 2627 (contrainte d'unicité) ou
 * 2601 (index unique) de SQL Server, qui ne distingue pas l'unicité dans son état SQL générique {@code 23000} (ADR 0039, ST-70 c).
 */
public final class ViolationUnicite {

    static final String UNICITE = "23505";
    static final Set<Integer> UNICITE_SQL_SERVER = Set.of(2627, 2601);

    private ViolationUnicite() {
    }

    public static boolean estEnCause(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (cause instanceof DuplicateKeyException
                    || cause instanceof SQLException sql && estUnicite(sql)) {
                return true;
            }
        }
        return false;
    }

    private static boolean estUnicite(SQLException erreur) {
        return UNICITE.equals(erreur.getSQLState()) || UNICITE_SQL_SERVER.contains(erreur.getErrorCode());
    }

    /** L'exception métier si l'erreur est une violation d'unicité, sinon l'erreur d'origine, intacte. */
    public static RuntimeException traduire(RuntimeException erreur, Supplier<? extends RuntimeException> metier) {
        return estEnCause(erreur) ? metier.get() : erreur;
    }
}
