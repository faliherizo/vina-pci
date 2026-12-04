package ca.vinaitsolution.pci.parcours.infrastructure.persistance.sql;

/**
 * Réadmissions (ST-18, H-1 et H-2) : séjours index de l'installation sortis dans la période ; pour chacun, la première admission
 * ultérieure du même patient dans tout le tenant, strictement après la sortie et au plus :delai jours plus tard. Variante
 * {@code HORS_PROGRAMMEES} (ST-33) : une admission dont le type (système, code) figure dans :programmees est passée ; une admission sans
 * type est toujours retenue. La clé {@code systeme|code} est sans ambiguïté, un code HL7 ne pouvant contenir de barre verticale ;
 * {@code CONCAT} à deux arguments est commun à PostgreSQL, SQL Server et Oracle. Requêtes paramétrées, RLS du tenant appliquée par
 * l'adaptateur.
 */
public final class ReadmissionsSql {

    private static final String INDEX = "SELECT s.id, s.patient_id, s.numero_visite, s.sorti_le FROM parcours.sejour s WHERE s.locataire_id = :locataire "
            + "AND s.installation_id = :installation AND s.sorti_le >= :debut AND s.sorti_le < :fin";
    private static final String NON_PROGRAMMEE = " AND (re.type_admission_code IS NULL "
            + "OR CONCAT(CONCAT(re.type_admission_systeme, '|'), re.type_admission_code) NOT IN (:programmees))";
    private static final String APPARIEMENT = appariement("");
    private static final String APPARIEMENT_HORS_PROGRAMMEES = appariement(NON_PROGRAMMEE);
    private static final String ORDRE_DETAIL = " ORDER BY idx.sorti_le DESC, idx.id LIMIT :limite OFFSET :decalage";
    public static final String DENOMBREMENT_INDEX = "SELECT count(*) FROM (" + INDEX + ") index_sorti";
    public static final String DENOMBREMENT_READMISSIONS = "SELECT count(*) FROM (" + APPARIEMENT + ") apparie";
    public static final String DETAIL = APPARIEMENT + ORDRE_DETAIL;
    public static final String DENOMBREMENT_READMISSIONS_HORS_PROGRAMMEES = "SELECT count(*) FROM (" + APPARIEMENT_HORS_PROGRAMMEES + ") apparie";
    public static final String DETAIL_HORS_PROGRAMMEES = APPARIEMENT_HORS_PROGRAMMEES + ORDRE_DETAIL;
    /** Clé d'un type d'admission programmé, telle que comparée par {@code NON_PROGRAMMEE}. */
    public static final String SEPARATEUR_TYPE = "|";

    private ReadmissionsSql() {
    }

    private static String appariement(String filtre) {
        return "WITH idx AS (" + INDEX + ") SELECT idx.id AS sejour_index, idx.numero_visite, idx.sorti_le, "
                + "idx.patient_id, r.id AS sejour_readmission, r.installation_id, r.admis_le FROM idx JOIN LATERAL (SELECT re.id, re.installation_id, "
                + "re.admis_le FROM parcours.sejour re WHERE re.locataire_id = :locataire AND re.patient_id = idx.patient_id AND re.id <> idx.id "
                + "AND re.admis_le > idx.sorti_le AND re.admis_le <= idx.sorti_le + make_interval(days => :delai)" + filtre
                + " ORDER BY re.admis_le, re.id LIMIT 1) r ON true";
    }
}
