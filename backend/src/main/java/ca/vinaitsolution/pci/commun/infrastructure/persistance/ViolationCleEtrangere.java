package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.hibernate.exception.ConstraintViolationException;

import java.sql.SQLException;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * Violation de clé étrangère, quelle que soit la couche qui l'enveloppe et quel que soit le moteur (ADR 0039) : classement
 * d'Hibernate, état SQL {@value #ETAT_POSTGRESQL} (PostgreSQL), codes 547 (SQL Server, état générique 23000) et 2291 / 2292
 * (Oracle), lus directement pour ne pas dépendre du classement du dialecte.
 */
public final class ViolationCleEtrangere {

    static final String ETAT_POSTGRESQL = "23503";
    static final Set<Integer> CODES_SQL_SERVER_ORACLE = Set.of(547, 2291, 2292);

    private ViolationCleEtrangere() {
    }

    public static boolean estEnCause(Throwable erreur) {
        return Stream.iterate(erreur, Objects::nonNull, Throwable::getCause).anyMatch(ViolationCleEtrangere::designe);
    }

    /** L'exception métier si l'erreur est une violation de clé étrangère, sinon l'erreur d'origine, intacte. */
    public static RuntimeException traduire(RuntimeException erreur, Supplier<? extends RuntimeException> metier) {
        return estEnCause(erreur) ? metier.get() : erreur;
    }

    private static boolean designe(Throwable cause) {
        return cause instanceof ConstraintViolationException violation
                && violation.getKind() == ConstraintViolationException.ConstraintKind.FOREIGN_KEY
                || cause instanceof SQLException sql
                && (ETAT_POSTGRESQL.equals(sql.getSQLState()) || CODES_SQL_SERVER_ORACLE.contains(sql.getErrorCode()));
    }
}
