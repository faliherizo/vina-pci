package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import java.sql.SQLException;

/**
 * Transaction choisie comme victime d'un interblocage, quelle que soit la couche qui enveloppe l'erreur : état {@value #POSTGRESQL}
 * ({@code deadlock_detected}) de PostgreSQL, erreur {@value #SQL_SERVER} de SQL Server. Le moteur a annulé la transaction entière :
 * la rejouer est sûr (ST-77).
 */
public final class Interblocage {

    static final String POSTGRESQL = "40P01";
    static final int SQL_SERVER = 1205;

    private Interblocage() {
    }

    public static boolean estEnCause(Throwable erreur) {
        for (Throwable cause = erreur; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && (POSTGRESQL.equals(sql.getSQLState()) || sql.getErrorCode() == SQL_SERVER)) {
                return true;
            }
        }
        return false;
    }
}
