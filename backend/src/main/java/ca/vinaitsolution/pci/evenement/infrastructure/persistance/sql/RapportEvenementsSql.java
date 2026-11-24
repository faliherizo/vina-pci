package ca.vinaitsolution.pci.evenement.infrastructure.persistance.sql;

/**
 * Rapport des événements (ST-19) : événements d'un formulaire à une installation, dans la période ; répartition par la valeur d'un champ
 * du JSONB {@code valeurs} (nom du champ passé en paramètre, jamais concaténé). RLS du tenant appliquée par l'adaptateur.
 */
public final class RapportEvenementsSql {

    private static final String BASE = " FROM evenement.evenement e WHERE e.locataire_id = :locataire AND e.formulaire_id = :formulaire "
            + "AND e.installation_id = :installation AND e.moment >= :debut AND e.moment < :fin";
    public static final String REPARTITION = "SELECT e.valeurs ->> :champ AS valeur, count(*) AS nombre" + BASE
            + " GROUP BY 1 ORDER BY 2 DESC, 1 NULLS LAST LIMIT :maximum";
    public static final String DENOMBREMENT = "SELECT count(*)" + BASE;
    public static final String DETAIL = "SELECT e.id, e.patient_id, e.installation_id, e.moment, e.valeurs ->> :champ AS valeur" + BASE
            + " ORDER BY e.moment DESC, e.id LIMIT :limite OFFSET :decalage";

    private RapportEvenementsSql() {
    }
}
