package ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.parcours.application.critere.ChampTriSejour;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresSejours;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.enregistrement.SejourListeEnregistrement;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Liste des séjours d'une installation (ST-16 a, règle 6 ; ST-70 d) en HQL, portable : la durée en jours vient de la différence de
 * deux instants convertie en secondes ({@code by second}), qu'Hibernate traduit pour chaque moteur ; {@code nulls last} est émulé
 * là où le moteur ne le connaît pas. Les filtres facultatifs sont des fragments constants ajoutés seulement s'ils sont demandés
 * (un « :x IS NULL OR … » prive PostgreSQL d'index) ; les valeurs restent des paramètres nommés, le tri une liste blanche.
 */
@Component
public class SejoursInstallationDepot {

    /** Durée en jours entiers : sortie, ou {@code :maintenant} pour un séjour en cours, moins l'admission. */
    static final String DUREE = "(((coalesce(s.sortiLe, :maintenant) - s.admisLe) by second) / 86400)";
    private static final String BASE = " from SejourJpa s where s.locataireId = :locataire and s.installationId = :installation"
            + " and s.admisLe >= :debut and s.admisLe < :fin";
    private static final Map<ChampTriSejour, String> TRIS = Map.of(ChampTriSejour.ADMISSION, "s.admisLe", ChampTriSejour.DUREE, DUREE,
            ChampTriSejour.SPECIALITE, "s.clinique.specialiteCode", ChampTriSejour.MEDECIN, "s.clinique.medecinNom",
            ChampTriSejour.AGE, "s.ageAdmission");

    private final EntityManager entites;

    public SejoursInstallationDepot(EntityManager entites) {
        this.entites = entites;
    }

    /** Critère de la recherche traduit en fragments HQL constants et en paramètres nommés. */
    public record Requete(String filtres, Map<String, Object> parametres) {
    }

    public static Requete requete(UUID locataire, CriteresSejours criteres) {
        Map<String, Object> parametres = new HashMap<>();
        parametres.put("locataire", locataire);
        parametres.put("installation", criteres.installation());
        parametres.put("debut", criteres.periode().debut().atStartOfDay());
        parametres.put("fin", criteres.periode().fin().plusDays(1).atStartOfDay());
        List<String> filtres = new ArrayList<>();
        CriteresSejours.Filtres demandes = criteres.filtres();
        ajouter(filtres, parametres, " and s.clinique.specialiteCode = :specialite", Map.entry("specialite", demandes.specialite()));
        ajouter(filtres, parametres, " and s.clinique.medecinCode = :medecin", Map.entry("medecin", demandes.medecin()));
        ajouter(filtres, parametres, " and " + DUREE + " >= :dureeMinimale", Map.entry("dureeMinimale", demandes.dureeMinimale()));
        ajouter(filtres, parametres, " and " + DUREE + " <= :dureeMaximale", Map.entry("dureeMaximale", demandes.dureeMaximale()));
        CriteresSejours.Profil profil = demandes.profil();
        ajouter(filtres, parametres, " and s.sexeCode = :sexe", Map.entry("sexe", profil.sexe()));
        ajouter(filtres, parametres, " and s.ageAdmission >= :ageMinimal", Map.entry("ageMinimal", profil.ageMinimal()));
        ajouter(filtres, parametres, " and s.ageAdmission <= :ageMaximal", Map.entry("ageMaximal", profil.ageMaximal()));
        return new Requete(String.join("", filtres), parametres);
    }

    private static void ajouter(List<String> filtres, Map<String, Object> parametres, String fragment,
                                Map.Entry<String, ? extends Optional<?>> valeur) {
        valeur.getValue().ifPresent(present -> {
            filtres.add(fragment);
            parametres.put(valeur.getKey(), present);
        });
    }

    /** {@code :maintenant} n'est lié que si un filtre de durée le demande : HQL refuse un paramètre absent de la requête. */
    public long denombrer(Requete requete, LocalDateTime maintenant) {
        Map<String, Object> parametres = new HashMap<>(requete.parametres());
        if (requete.filtres().contains(":maintenant")) {
            parametres.put("maintenant", maintenant);
        }
        return parametrer(entites.createQuery("select count(s)" + BASE + requete.filtres(), Long.class), parametres).getSingleResult();
    }

    /** Page triée sur liste blanche ; l'identifiant départage les égalités pour une pagination stable. */
    public List<SejourListeEnregistrement> page(Requete requete, CriteresSejours.Tri tri, Pagination pagination, LocalDateTime maintenant) {
        Map<String, Object> parametres = new HashMap<>(requete.parametres());
        parametres.put("maintenant", maintenant);
        String sens = tri.estDescendant() ? " desc nulls last" : " asc nulls last";
        String hql = "select new " + SejourListeEnregistrement.class.getName() + "(s, " + DUREE + ")" + BASE + requete.filtres()
                + " order by " + TRIS.get(tri.champ()) + sens + ", s.id";
        return parametrer(entites.createQuery(hql, SejourListeEnregistrement.class), parametres)
                .setFirstResult(pagination.decalage()).setMaxResults(pagination.taille()).getResultList();
    }

    private static <T> TypedQuery<T> parametrer(TypedQuery<T> requete, Map<String, Object> parametres) {
        parametres.forEach(requete::setParameter);
        return requete;
    }
}
