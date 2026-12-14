package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.ReadmissionEnregistrement;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Réadmissions (ST-18, H-1 et H-2 ; ST-33 ; ST-70 d) en HQL portable. Séjours index : séjours de l'installation sortis dans la
 * période. Réadmission : admission ultérieure du même patient dans tout le tenant, strictement après la sortie et au plus
 * {@code delai} jours plus tard, comparée en secondes ({@code by second}, traduit par Hibernate pour chaque moteur). Seule la première
 * est retenue : aucune autre admission admissible ne la précède (sous-requête {@code not exists}, à la place d'une jointure
 * latérale propre à PostgreSQL). Deux admissions au même instant se départagent par l'identifiant, dont l'ordre suit le moteur.
 * Variante hors programmées (ST-33) : une admission dont la clé {@code systeme|code} figure parmi les types programmés est passée ;
 * une admission sans type est toujours retenue. Fragments constants, valeurs en paramètres nommés.
 */
@Component
public class ReadmissionsDepot {

    /** Séparateur de la clé {@code systeme|code} d'un type d'admission ; un code HL7 ne contient pas de barre verticale. */
    public static final String SEPARATEUR_TYPE = "|";

    private static final String INDEX = " s.locataireId = :locataire and s.installationId = :installation and s.sortiLe >= :debut"
            + " and s.sortiLe < :fin";
    private static final String NON_PROGRAMMEE = " and (%1$s.clinique.typeAdmissionCode is null or concat(concat("
            + "%1$s.clinique.typeAdmissionSysteme, '" + SEPARATEUR_TYPE + "'), %1$s.clinique.typeAdmissionCode) not in :programmees)";
    private static final String ADMISSIBLE = " %1$s.locataireId = :locataire and %1$s.patientId = s.patientId and %1$s.id <> s.id"
            + " and %1$s.admisLe > s.sortiLe and ((%1$s.admisLe - s.sortiLe) by second) <= :delaiSecondes";
    private static final long SECONDES_PAR_JOUR = 86_400L;

    private final EntityManager entites;

    public ReadmissionsDepot(EntityManager entites) {
        this.entites = entites;
    }

    /** Critère d'une mesure : installation, sorties de {@code debut} compris à {@code fin} exclu, délai et types programmés exclus. */
    public record Mesure(UUID installation, LocalDateTime debut, LocalDateTime fin, int delaiJours, List<String> programmees) {
    }

    public long sejoursIndex(UUID locataire, Mesure mesure) {
        TypedQuery<Long> requete = entites.createQuery("select count(s) from SejourJpa s where" + INDEX, Long.class);
        return requete.setParameter("locataire", locataire).setParameter("installation", mesure.installation())
                .setParameter("debut", mesure.debut()).setParameter("fin", mesure.fin()).getSingleResult();
    }

    public long readmissions(UUID locataire, Mesure mesure) {
        String hql = "select count(s) from SejourJpa s where" + INDEX + " and exists (select 1 from SejourJpa r where"
                + admissible("r", mesure) + ")";
        return parametrer(entites.createQuery(hql, Long.class), locataire, mesure).getSingleResult();
    }

    /** Première réadmission de chaque séjour index, de la sortie la plus récente à la plus ancienne, par page. */
    public List<ReadmissionEnregistrement> detail(UUID locataire, Mesure mesure, int decalage, int taille) {
        String hql = "select new " + ReadmissionEnregistrement.class.getName() + "(s.id, s.numeroVisite, s.sortiLe, s.patientId, r.id,"
                + " r.installationId, r.admisLe) from SejourJpa s, SejourJpa r where" + INDEX + " and" + admissible("r", mesure)
                + " and not exists (select 1 from SejourJpa p where" + admissible("p", mesure)
                + " and (p.admisLe < r.admisLe or (p.admisLe = r.admisLe and p.id < r.id))) order by s.sortiLe desc, s.id";
        return parametrer(entites.createQuery(hql, ReadmissionEnregistrement.class), locataire, mesure).setFirstResult(decalage)
                .setMaxResults(taille).getResultList();
    }

    private static String admissible(String alias, Mesure mesure) {
        return ADMISSIBLE.formatted(alias) + (mesure.programmees().isEmpty() ? "" : NON_PROGRAMMEE.formatted(alias));
    }

    private static <T> TypedQuery<T> parametrer(TypedQuery<T> requete, UUID locataire, Mesure mesure) {
        requete.setParameter("locataire", locataire).setParameter("installation", mesure.installation())
                .setParameter("debut", mesure.debut()).setParameter("fin", mesure.fin())
                .setParameter("delaiSecondes", mesure.delaiJours() * SECONDES_PAR_JOUR);
        if (!mesure.programmees().isEmpty()) {
            requete.setParameter("programmees", mesure.programmees());
        }
        return requete;
    }
}
