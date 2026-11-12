package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.domaine.entite.CasCandidat;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasCandidatDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasCandidatJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.EvaluationJpa;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Cas candidats et évaluations, en ajout seul (Spring Data JPA, ADR 0009). */
@Repository
public class JournalSurveillanceAdaptateur implements CasRepository, EvaluationRepository {

    private final CasCandidatDepot cas;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public JournalSurveillanceAdaptateur(CasCandidatDepot cas, EntityManager entites, PorteeLocataire portee) {
        this.cas = cas;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(CasCandidat candidat) {
        portee.appliquer(candidat.locataire());
        entites.persist(new CasCandidatJpa(candidat));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat) {
        portee.appliquer(locataire);
        return cas.existsByLocataireIdAndDefinitionIdAndResultatId(locataire.valeur(), definition.valeur(), resultat.valeur());
    }

    @Override
    @Transactional
    public void ajouter(LocataireId locataire, Evaluation evaluation) {
        portee.appliquer(locataire);
        entites.persist(new EvaluationJpa(locataire, evaluation));
    }
}
