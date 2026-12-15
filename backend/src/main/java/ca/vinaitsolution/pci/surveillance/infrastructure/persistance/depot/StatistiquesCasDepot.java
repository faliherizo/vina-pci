package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.surveillance.application.vue.FiltreStatistiquesVue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

/**
 * Agrégats des cas (ST-08 ; ST-70 d) en HQL portable : fragments constants assemblés selon la présence des filtres, toute valeur en
 * paramètre nommé. Les cas sans décision ne comptent parmi les états retenus que si l'état initial du workflow en fait partie : le
 * fragment choisi le dit, aucun booléen n'est passé en paramètre (SQL Server n'accepte pas un paramètre comme prédicat).
 */
@Component
public class StatistiquesCasDepot {

    public static final String PAR_JOUR = "select c.debut, count(c)";
    public static final String GROUPER_JOUR = " group by c.debut order by c.debut";
    public static final String PAR_INSTALLATION = "select c.installationId, count(c)";
    public static final String GROUPER_INSTALLATION = " and c.installationId is not null group by c.installationId";
    public static final String PAR_SEJOUR = "select c.sejourId, count(c)";
    public static final String GROUPER_SEJOUR = " group by c.sejourId";
    public static final String PAR_SEJOUR_ET_JOUR = "select c.sejourId, c.debut, count(c)";
    public static final String GROUPER_SEJOUR_ET_JOUR = " group by c.sejourId, c.debut";
    public static final String LISTE = "select c.id, c.patientId, c.installationId, c.debut, c.etatId";
    public static final String RESULTATS = "select c.id, c.resultatId";
    public static final String ORDONNER_LISTE = " order by c.debut, c.id";

    private static final String FILTRE = " from CasJpa c where c.locataireId = :locataire and c.programmeId = :programme"
            + " and c.debut between :debut and :fin";
    private static final String INSTALLATIONS = " and c.installationId in :installations";
    private static final String ETATS = " and c.etatId in :etats";
    private static final String ETATS_OU_SANS_DECISION = " and (c.etatId in :etats or c.etatId is null)";

    private final EntityManager entites;

    public StatistiquesCasDepot(EntityManager entites) {
        this.entites = entites;
    }

    /** Cas retenus : tenant, filtre, états (vide : tous) et prise en compte des cas sans décision. */
    public record Selection(UUID locataire, FiltreStatistiquesVue filtre, Set<UUID> etats, boolean inclureSansDecision) {
    }

    public long compter(Selection selection) {
        return parametrer(entites.createQuery("select count(c)" + filtre(selection), Long.class), selection).getSingleResult();
    }

    /** Projection {@code champs} des cas retenus, suivie de {@code regroupement} (regroupement, tri). */
    public TypedQuery<Object[]> lignes(String champs, String regroupement, Selection selection) {
        return parametrer(entites.createQuery(champs + filtre(selection) + regroupement, Object[].class), selection);
    }

    private static String filtre(Selection selection) {
        String installations = selection.filtre().installations().isPresent() ? INSTALLATIONS : "";
        if (selection.etats().isEmpty()) {
            return FILTRE + installations;
        }
        return FILTRE + installations + (selection.inclureSansDecision() ? ETATS_OU_SANS_DECISION : ETATS);
    }

    private static <T> TypedQuery<T> parametrer(TypedQuery<T> requete, Selection selection) {
        FiltreStatistiquesVue filtre = selection.filtre();
        requete.setParameter("locataire", selection.locataire()).setParameter("programme", filtre.programme())
                .setParameter("debut", filtre.debut()).setParameter("fin", filtre.fin());
        filtre.installations().ifPresent(installations -> requete.setParameter("installations", installations));
        if (!selection.etats().isEmpty()) {
            requete.setParameter("etats", selection.etats());
        }
        return requete;
    }
}
