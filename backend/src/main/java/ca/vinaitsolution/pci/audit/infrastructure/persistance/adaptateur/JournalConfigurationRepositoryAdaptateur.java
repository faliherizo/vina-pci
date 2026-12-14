package ca.vinaitsolution.pci.audit.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.audit.domaine.entite.EntreeJournalConfiguration;
import ca.vinaitsolution.pci.audit.domaine.port.JournalConfigurationRepository;
import ca.vinaitsolution.pci.audit.domaine.valeur.TeteChaine;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.JournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.EntreeJournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.depot.TeteJournalConfigurationDepot;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.jpa.TeteJournalConfigurationJpa;
import ca.vinaitsolution.pci.audit.infrastructure.persistance.mappeur.AuditPersistanceMappeur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaCriteriaInsertValues;
import org.hibernate.query.criteria.JpaRoot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Journal de configuration sur Spring Data JPA (ADR 0009) : tête verrouillée `FOR UPDATE`, entrée insérée, tête avancée, dans
 * la transaction de la commande journalisée (propagation `MANDATORY` : jamais d'écriture hors de cette transaction).
 */
@Repository
public class JournalConfigurationRepositoryAdaptateur implements JournalConfigurationRepository {

    private final TeteJournalConfigurationDepot tetes;
    private final EntreeJournalConfigurationDepot entrees;
    private final PorteeLocataire portee;
    private final AuditPersistanceMappeur mappeur;
    private final EntityManager entites;

    public JournalConfigurationRepositoryAdaptateur(JournalConfigurationDepot depots, PorteeLocataire portee, AuditPersistanceMappeur mappeur,
                                                    EntityManager entites) {
        this.tetes = depots.tetes();
        this.entrees = depots.entrees();
        this.portee = portee;
        this.mappeur = mappeur;
        this.entites = entites;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public TeteChaine verrouillerTete(LocataireId locataire) {
        portee.appliquer(locataire);
        initialiser(locataire.valeur());
        return tetes.verrouiller(locataire.valeur()).map(tete -> new TeteChaine(tete.rang(), tete.empreinte())).orElseThrow();
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int derniereVersion(LocataireId locataire, String famille, String objet) {
        portee.appliquer(locataire);
        return entrees.derniereVersion(locataire.valeur(), famille, objet);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void ajouter(EntreeJournalConfiguration entree) {
        portee.appliquer(entree.locataire());
        entrees.save(mappeur.versJpa(entree));
        tetes.verrouiller(entree.locataire().valeur()).orElseThrow().avancer(entree.rang(), entree.chainage().empreinte());
    }

    /**
     * Crée la tête vide du tenant si elle n'existe pas : deux premières écritures concurrentes n'en insèrent qu'une. La clause de
     * conflit de Hibernate est traduite par le dialecte du moteur (ADR 0039, ST-70 c), sans SQL natif.
     */
    private void initialiser(UUID locataire) {
        HibernateCriteriaBuilder cb = entites.unwrap(Session.class).getCriteriaBuilder();
        JpaCriteriaInsertValues<TeteJournalConfigurationJpa> insertion = cb.createCriteriaInsertValues(TeteJournalConfigurationJpa.class);
        JpaRoot<TeteJournalConfigurationJpa> tete = insertion.getTarget();
        insertion.setInsertionTargetPaths(tete.get("locataireId"), tete.get("rang"), tete.get("empreinte"));
        insertion.values(cb.values(cb.value(locataire), cb.value(0L), cb.value(TeteChaine.INITIALE.empreinte())));
        insertion.onConflict().onConflictDoNothing();
        entites.unwrap(Session.class).createMutationQuery(insertion).executeUpdate();
    }
}
