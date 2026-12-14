package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Patients-jours et ventilation des séjours (ST-03 bis, ST-16 b ; ST-70 d) en HQL portable : agrégats calculés par la base, aucun
 * séjour chargé en mémoire. Jour d'admission compté, jour de sortie non compté, {@code apres} exclu ; la différence de deux dates
 * en jours ({@code by day}) et {@code least}/{@code greatest} sont traduits par Hibernate pour chaque moteur. Les colonnes d'un axe
 * viennent d'une liste blanche de fragments constants ; les valeurs restent des paramètres nommés.
 */
@Component
public class PatientsJoursDepot {

    /** Au plus 1 000 identifiants par requête : SQL Server refuse plus de 2 100 paramètres. */
    static final int LOT = 1000;

    private static final String JOURS = "coalesce(sum(greatest(0, (least(coalesce(cast(s.sortiLe as LocalDate), :apres), :apres)"
            + " - greatest(cast(s.admisLe as LocalDate), :debut)) by day)), 0)";
    private static final String PERIODE = " from SejourJpa s where s.locataireId = :locataire and s.installationId = :installation"
            + " and s.admisLe < :apresInstant and (s.sortiLe is null or s.sortiLe >= :lendemainInstant)";
    private static final String SANS_NOM = "cast(null as String)";
    private static final Map<AxeSejourVue, String> COLONNES = Map.of(
            AxeSejourVue.SPECIALITE, "s.clinique.specialiteSysteme, s.clinique.specialiteCode, " + SANS_NOM,
            AxeSejourVue.MEDECIN, "s.clinique.medecinSysteme, s.clinique.medecinCode, s.clinique.medecinNom",
            AxeSejourVue.AGE, "'AGE', cast(s.ageAdmission as String), " + SANS_NOM);
    private static final Map<AxeSejourVue, String> AGREGEES = Map.of(
            AxeSejourVue.SPECIALITE, COLONNES.get(AxeSejourVue.SPECIALITE),
            AxeSejourVue.MEDECIN, "s.clinique.medecinSysteme, s.clinique.medecinCode, max(s.clinique.medecinNom)",
            AxeSejourVue.AGE, COLONNES.get(AxeSejourVue.AGE));
    private static final Map<AxeSejourVue, String> PRESENTS = Map.of(
            AxeSejourVue.SPECIALITE, " and s.clinique.specialiteCode is not null",
            AxeSejourVue.MEDECIN, " and s.clinique.medecinCode is not null", AxeSejourVue.AGE, " and s.ageAdmission is not null");
    private static final Map<AxeSejourVue, String> REGROUPEMENTS = Map.of(
            AxeSejourVue.SPECIALITE, " group by s.clinique.specialiteSysteme, s.clinique.specialiteCode",
            AxeSejourVue.MEDECIN, " group by s.clinique.medecinSysteme, s.clinique.medecinCode", AxeSejourVue.AGE, " group by s.ageAdmission");

    private final EntityManager entites;

    public PatientsJoursDepot(EntityManager entites) {
        this.entites = entites;
    }

    /** Installation et jours de la période : du {@code debut} compris à {@code apres} exclu. */
    public record Fenetre(UUID installation, LocalDate debut, LocalDate apres) {
    }

    /** Valeur d'un axe pour un séjour ; le nom n'existe que pour le médecin. */
    public record ValeurAxe(String systeme, String code, String nom) {
    }

    /** Patients-jours d'une valeur de l'axe. */
    public record PresenceAxe(ValeurAxe valeur, long jours) {
    }

    /** Valeur de l'axe d'un séjour demandé. */
    public record ValeurSejour(UUID sejour, ValeurAxe valeur) {
    }

    public long total(UUID locataire, Fenetre fenetre) {
        return borner(entites.createQuery("select " + JOURS + PERIODE, Long.class), locataire, fenetre).getSingleResult();
    }

    public List<PresenceAxe> parAxe(UUID locataire, AxeSejourVue axe, Fenetre fenetre) {
        String hql = "select " + AGREGEES.get(axe) + ", " + JOURS + PERIODE + PRESENTS.get(axe) + REGROUPEMENTS.get(axe);
        return borner(entites.createQuery(hql, Object[].class), locataire, fenetre).getResultList().stream()
                .map(ligne -> new PresenceAxe(valeur(ligne, 0), ((Number) ligne[3]).longValue())).toList();
    }

    /** Valeurs de l'axe des séjours demandés (une ligne par séjour qui en porte une), lus par lots de {@value #LOT}. */
    public List<ValeurSejour> valeurs(UUID locataire, AxeSejourVue axe, Collection<UUID> sejours) {
        String hql = "select s.id, " + COLONNES.get(axe) + " from SejourJpa s where s.locataireId = :locataire and s.id in :sejours"
                + PRESENTS.get(axe);
        List<UUID> demandes = List.copyOf(sejours);
        return IntStream.iterate(0, depart -> depart < demandes.size(), depart -> depart + LOT)
                .mapToObj(depart -> demandes.subList(depart, Math.min(depart + LOT, demandes.size())))
                .flatMap(lot -> entites.createQuery(hql, Object[].class).setParameter("locataire", locataire)
                        .setParameter("sejours", lot).getResultList().stream())
                .map(ligne -> new ValeurSejour((UUID) ligne[0], valeur(ligne, 1))).toList();
    }

    private static <T> TypedQuery<T> borner(TypedQuery<T> requete, UUID locataire, Fenetre fenetre) {
        return requete.setParameter("locataire", locataire).setParameter("installation", fenetre.installation())
                .setParameter("debut", fenetre.debut()).setParameter("apres", fenetre.apres())
                .setParameter("apresInstant", fenetre.apres().atStartOfDay())
                .setParameter("lendemainInstant", fenetre.debut().plusDays(1).atStartOfDay());
    }

    private static ValeurAxe valeur(Object[] ligne, int depuis) {
        return new ValeurAxe((String) ligne[depuis], (String) ligne[depuis + 1], (String) ligne[depuis + 2]);
    }
}
