package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.surveillance.application.port.RepertoireCas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.port.CasRepository;
import ca.vinaitsolution.pci.surveillance.domaine.port.EvaluationRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.depot.CasDepot;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DecisionCasJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.EvaluationJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur.CasPersistanceMappeur;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

/** Cas, décisions et évaluations (Spring Data JPA, ADR 0009) ; décisions et évaluations en ajout seul ; port publié des cas. */
@Repository
public class JournalSurveillanceAdaptateur implements CasRepository, EvaluationRepository, RepertoireCas {

    private final CasDepot cas;
    private final EntityManager entites;
    private final PorteeLocataire portee;

    public JournalSurveillanceAdaptateur(CasDepot cas, EntityManager entites, PorteeLocataire portee) {
        this.cas = cas;
        this.entites = entites;
        this.portee = portee;
    }

    @Override
    @Transactional
    public void ajouter(Cas nouveau) {
        portee.appliquer(nouveau.locataire());
        entites.persist(new CasJpa(nouveau));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, DefinitionId definition, ResultatRef resultat) {
        portee.appliquer(locataire);
        return cas.existsByLocataireIdAndDefinitionIdAndResultatId(locataire.valeur(), definition.valeur(), resultat.valeur());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existe(LocataireId locataire, PatientRef patient, ValeurRef programme, LocalDate debut) {
        portee.appliquer(locataire);
        return cas.existsByLocataireIdAndPatientIdAndProgrammeIdAndDebut(locataire.valeur(), patient.valeur(), programme.valeur(), debut);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Cas> charger(LocataireId locataire, CasId id) {
        portee.appliquer(locataire);
        return cas.findByLocataireIdAndId(locataire.valeur(), id.valeur()).map(CasPersistanceMappeur::cas);
    }

    /** Ligne verrouillée, puis version comparée : une seule de deux écritures concurrentes passe (CA-4). */
    @Override
    @Transactional
    public void mettreAJour(Cas modifie, Optional<DecisionCas> decision) {
        portee.appliquer(modifie.locataire());
        CasJpa stocke = cas.findForUpdateByLocataireIdAndId(modifie.locataire().valeur(), modifie.id().valeur())
                .orElseThrow(CasIntrouvable::new);
        if (stocke.version() + 1 != modifie.suivi().version()) {
            throw new VersionCasPerimee();
        }
        stocke.appliquer(modifie);
        decision.ifPresent(prise -> entites.persist(new DecisionCasJpa(modifie.locataire(), prise)));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean concerne(LocataireId locataire, String casId, String patientId) {
        portee.appliquer(locataire);
        return cas.existsByLocataireIdAndIdAndPatientId(locataire.valeur(), UUID.fromString(casId), UUID.fromString(patientId));
    }

    @Override
    @Transactional
    public void ajouter(LocataireId locataire, Evaluation evaluation) {
        portee.appliquer(locataire);
        entites.persist(new EvaluationJpa(locataire, evaluation));
    }
}
