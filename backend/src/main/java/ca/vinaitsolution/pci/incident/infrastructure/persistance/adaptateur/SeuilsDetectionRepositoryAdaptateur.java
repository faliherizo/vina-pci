package ca.vinaitsolution.pci.incident.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.incident.domaine.port.SeuilsDetectionRepository;
import ca.vinaitsolution.pci.incident.domaine.valeur.SeuilsDetection;
import ca.vinaitsolution.pci.incident.infrastructure.persistance.depot.SeuilsDetectionDepot;
import ca.vinaitsolution.pci.incident.infrastructure.persistance.jpa.SeuilsDetectionJpa;
import jakarta.persistence.EntityManager;
import org.hibernate.Session;
import org.hibernate.query.criteria.HibernateCriteriaBuilder;
import org.hibernate.query.criteria.JpaConflictClause;
import org.hibernate.query.criteria.JpaCriteriaInsertValues;
import org.hibernate.query.criteria.JpaRoot;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;

/** Seuils de détection sur Spring Data JPA (ADR 0009), tenant appliqué (RLS). */
@Repository
public class SeuilsDetectionRepositoryAdaptateur implements SeuilsDetectionRepository {

    private final SeuilsDetectionDepot depot;
    private final PorteeLocataire portee;
    private final EntityManager entites;

    public SeuilsDetectionRepositoryAdaptateur(SeuilsDetectionDepot depot, PorteeLocataire portee, EntityManager entites) {
        this.depot = depot;
        this.portee = portee;
        this.entites = entites;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SeuilsDetection> charger(LocataireId locataire) {
        portee.appliquer(locataire);
        return depot.findById(locataire.valeur()).map(jpa -> new SeuilsDetection(jpa.seuil(), Duration.ofMinutes(jpa.fenetreMinutes())));
    }

    @Override
    @Transactional
    public void enregistrer(LocataireId locataire, SeuilsDetection seuils) {
        portee.appliquer(locataire);
        Session session = entites.unwrap(Session.class);
        session.createMutationQuery(remplacement(session.getCriteriaBuilder(), locataire, seuils)).executeUpdate();
    }

    /**
     * Crée ou remplace les seuils du tenant en une instruction, pour que deux définitions concurrentes ne se heurtent pas : clause
     * de conflit de Hibernate, traduite par le dialecte de chaque moteur ({@code MERGE} sur SQL Server) (ST-70 d, ADR 0039).
     */
    private static JpaCriteriaInsertValues<SeuilsDetectionJpa> remplacement(HibernateCriteriaBuilder cb, LocataireId locataire,
                                                                          SeuilsDetection seuils) {
        JpaCriteriaInsertValues<SeuilsDetectionJpa> insertion = cb.createCriteriaInsertValues(SeuilsDetectionJpa.class);
        JpaRoot<SeuilsDetectionJpa> cible = insertion.getTarget();
        insertion.setInsertionTargetPaths(cible.get("locataireId"), cible.get("seuil"), cible.get("fenetreMinutes"));
        insertion.values(cb.values(cb.value(locataire.valeur()), cb.value(seuils.seuil()), cb.value((int) seuils.fenetre().toMinutes())));
        JpaConflictClause<SeuilsDetectionJpa> conflit = insertion.onConflict().conflictOnConstraintAttributes("locataireId");
        JpaRoot<SeuilsDetectionJpa> proposee = conflit.getExcludedRoot();
        conflit.onConflictDoUpdate()
                .set(cible.<Integer>get("seuil"), proposee.<Integer>get("seuil"))
                .set(cible.<Integer>get("fenetreMinutes"), proposee.<Integer>get("fenetreMinutes"));
        return insertion;
    }
}
