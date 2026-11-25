package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.sql;

/** Cas d'un ensemble de patients (ST-22) ; toute valeur passe en paramètre nommé. */
public final class DiagnosticsPatientsSql {

    public static final String CAS = "SELECT id, patient_id, programme_id, debut, acquisition FROM surveillance.cas "
            + "WHERE locataire_id = :locataire AND patient_id IN (:patients) AND debut BETWEEN :debut AND :fin "
            + "ORDER BY patient_id, debut DESC, id LIMIT :borne";

    private DiagnosticsPatientsSql() {
    }
}
