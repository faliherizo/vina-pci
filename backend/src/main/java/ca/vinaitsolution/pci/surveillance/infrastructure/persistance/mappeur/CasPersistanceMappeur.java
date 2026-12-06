package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DecisionCasVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.CasJpa;
import ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa.DecisionCasJpa;

import java.util.Optional;

/** Agrégat Cas ⇄ entité JPA ; vues du registre et de l'historique (ST-02). */
public final class CasPersistanceMappeur {

    private CasPersistanceMappeur() {
    }

    public static Cas cas(CasJpa jpa) {
        return new Cas(new Cas.Identite(new CasId(jpa.id()), new LocataireId(jpa.locataireId()), new PatientRef(jpa.patientId())),
                new Cas.Signalement(origine(jpa), jpa.signaleLe()),
                new ConstatCas(new ValeurRef(jpa.programmeId()), Optional.ofNullable(jpa.installationId()).map(InstallationRef::new),
                        jpa.debut(), AcquisitionCas.valueOf(jpa.acquisition()), Optional.ofNullable(jpa.sejourId()).map(SejourRef::new)),
                new Cas.Suivi(Optional.ofNullable(jpa.etatId()).map(ValeurRef::new), jpa.version()));
    }

    public static CasVue vue(CasJpa jpa) {
        return new CasVue(jpa.id(), jpa.patientId(),
                new CasVue.Constat(jpa.programmeId(), Optional.ofNullable(jpa.installationId()), jpa.debut(), jpa.acquisition()),
                new CasVue.Origine(Optional.ofNullable(jpa.declarePar()).isPresent() ? Optional.empty()
                        : Optional.of(new CasVue.Detection(jpa.definitionId(), jpa.numeroVersion(), jpa.resultatId())),
                        Optional.ofNullable(jpa.declarePar()), Optional.ofNullable(jpa.reprisDe()), jpa.signaleLe()),
                new CasVue.Suivi(Optional.ofNullable(jpa.etatId()), jpa.version()));
    }

    public static DecisionCasVue decision(DecisionCasJpa jpa) {
        return new DecisionCasVue(jpa.id(), new DecisionCasVue.Transition(jpa.etatDepart(), jpa.etatArrivee()), jpa.motifId(),
                jpa.auteur(), jpa.decideLe(), Optional.ofNullable(jpa.numeroVersion()));
    }

    /** Origine relue : un système repris désigne une reprise (ST-49), un auteur seul une déclaration, sinon une détection. */
    private static OrigineCas origine(CasJpa jpa) {
        if (jpa.reprisDe() != null) {
            return new OrigineCas.Reprise(new Acteur(jpa.declarePar()), jpa.reprisDe());
        }
        return Optional.ofNullable(jpa.declarePar()).<OrigineCas>map(auteur -> new OrigineCas.Declaration(new Acteur(auteur)))
                .orElseGet(() -> new OrigineCas.Detection(new Evaluation.Application(new DefinitionId(jpa.definitionId()),
                        jpa.numeroVersion(), new ResultatRef(jpa.resultatId()))));
    }
}
