package ca.vinaitsolution.pci.evenement.infrastructure.persistance.depot;

import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Rapport des événements (ST-19 ; ST-70 d) en HQL portable : événements d'un formulaire à une installation, dans la période. Le
 * document JSON {@code valeurs} est rendu tel quel ; la valeur du champ y est lue par l'adaptateur. Les fonctions JSON de HQL
 * (aperçu technique d'Hibernate 7, désactivé par défaut) ne sont pas employées : une fonction livrée ne repose pas sur une API
 * instable.
 */
@Component
public class RapportEvenementsDepot {

    private static final String FILTRE = " from EvenementJpa e where e.locataireId = :locataire and e.formulaireId = :formulaire"
            + " and e.installationId = :installation and e.moment >= :debut and e.moment < :fin";

    private final EntityManager entites;

    public RapportEvenementsDepot(EntityManager entites) {
        this.entites = entites;
    }

    /** Documents des événements retenus, lus en flux (période d'un an au plus) ; à fermer par l'appelant. */
    public Stream<String> documents(UUID locataire, CriteresRapportEvenements criteres) {
        return parametrer(entites.createQuery("select e.valeurs" + FILTRE, String.class), locataire, criteres).getResultStream();
    }

    public long denombrement(UUID locataire, CriteresRapportEvenements criteres) {
        return parametrer(entites.createQuery("select count(e)" + FILTRE, Long.class), locataire, criteres).getSingleResult();
    }

    /** Page du détail, du plus récent au plus ancien : identifiant, patient, installation, moment, document des valeurs. */
    public List<Object[]> detail(UUID locataire, CriteresRapportEvenements criteres) {
        String hql = "select e.id, e.patientId, e.installationId, e.moment, e.valeurs" + FILTRE + " order by e.moment desc, e.id";
        return parametrer(entites.createQuery(hql, Object[].class), locataire, criteres)
                .setFirstResult(criteres.pagination().decalage()).setMaxResults(criteres.pagination().taille()).getResultList();
    }

    private static <T> TypedQuery<T> parametrer(TypedQuery<T> requete, UUID locataire, CriteresRapportEvenements criteres) {
        return requete.setParameter("locataire", locataire).setParameter("formulaire", criteres.formulaire())
                .setParameter("installation", criteres.installation()).setParameter("debut", criteres.debut().atStartOfDay())
                .setParameter("fin", criteres.fin().plusDays(1).atStartOfDay());
    }
}
