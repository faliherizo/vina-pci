package ca.vinaitsolution.pci.audit.infrastructure.persistance.sql;

public final class ConsultationSensibleSql {

    public static final String INSERTION = "INSERT INTO audit.consultation_sensible (locataire_id, id, acteur, nature, "
            + "patient_id, element_id, motif, horodatage) VALUES (:locataire, :id, :acteur, :nature, :patient, "
            + ":element, :motif, :horodatage)";

    private ConsultationSensibleSql() {
    }
}
