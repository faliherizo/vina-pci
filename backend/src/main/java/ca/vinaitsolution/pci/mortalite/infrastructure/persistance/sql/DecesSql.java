package ca.vinaitsolution.pci.mortalite.infrastructure.persistance.sql;

/** Décès actifs d'une période (ST-22) ; fragments fixes, toute valeur en paramètre nommé. */
public final class DecesSql {

    public static final String PERIODE = "SELECT id, patient_id, installation_id, date_deces, cause, imputabilite, declare_par, declare_le, "
            + "origine_date, origine_cause, date_saisie_remplacee, modifie_par, modifie_le "
            + "FROM mortalite.deces WHERE locataire_id = :locataire AND retire_le IS NULL AND date_deces BETWEEN :debut AND :fin";
    public static final String INSTALLATIONS = " AND installation_id IN (:installations)";
    public static final String ORDONNER = " ORDER BY date_deces DESC, id LIMIT :borne";

    private DecesSql() {
    }
}
