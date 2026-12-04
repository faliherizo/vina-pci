package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.sql;

/**
 * Agrégats des cas (ST-08). Fragments fixes assemblés par l'adaptateur selon la présence des filtres ; toute valeur passe en
 * paramètre nommé, jamais dans le texte.
 */
public final class StatistiquesCasSql {

    public static final String FILTRE = " FROM surveillance.cas WHERE locataire_id = :locataire AND programme_id = :programme "
            + "AND debut BETWEEN :debut AND :fin";
    public static final String INSTALLATIONS = " AND installation_id IN (:installations)";
    public static final String ETATS = " AND (etat_id IN (:etats) OR (etat_id IS NULL AND :inclureSansDecision))";
    public static final String COMPTER = "SELECT count(*)";
    public static final String PAR_JOUR = "SELECT debut, count(*) AS cas";
    public static final String GROUPER_JOUR = " GROUP BY debut ORDER BY debut";
    public static final String PAR_INSTALLATION = "SELECT installation_id, count(*) AS cas";
    public static final String GROUPER_INSTALLATION = " AND installation_id IS NOT NULL GROUP BY installation_id ORDER BY cas DESC, installation_id";
    public static final String PAR_SEJOUR = "SELECT sejour_id, count(*) AS cas";
    public static final String GROUPER_SEJOUR = " GROUP BY sejour_id ORDER BY sejour_id NULLS FIRST";
    public static final String PAR_SEJOUR_ET_JOUR = "SELECT sejour_id, debut, count(*) AS cas";
    public static final String GROUPER_SEJOUR_ET_JOUR = " GROUP BY sejour_id, debut";
    public static final String LISTE = "SELECT id, patient_id, installation_id, debut, etat_id";
    public static final String RESULTATS = "SELECT id, resultat_id";
    public static final String ORDONNER_LISTE = " ORDER BY debut, id LIMIT :borne";

    private StatistiquesCasSql() {
    }
}
