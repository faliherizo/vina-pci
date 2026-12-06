package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Definition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DecisionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.OrigineCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Critere;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.FaitsResultat;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Définitions de test : « SARM en hémoculture après 48 h », rédigée par une auteure, approuvée par une autre personne. */
public final class SurveillanceFabrique {

    public static final ValeurRef SARM = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000a1"));
    public static final ValeurRef HEMOCULTURE = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000b1"));
    public static final ValeurRef PROGRAMME = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000d1"));
    public static final Acteur AUTEURE = new Acteur("conseillere-1");
    public static final Acteur APPROBATRICE = new Acteur("conseillere-2");
    public static final Acteur PILOTE = new Acteur("pilote-1");
    public static final LocalDateTime ADMISSION = LocalDateTime.parse("2026-02-20T08:00");
    public static final ValeurRef A_VALIDER = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000e1"));
    public static final ValeurRef CONFIRME = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000e2"));
    public static final ValeurRef EXCLU = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000e3"));
    public static final ValeurRef MOTIF = new ValeurRef(UUID.fromString("00000000-0000-4000-8000-0000000000f1"));
    public static final CatalogueRef ETATS = new CatalogueRef(UUID.fromString("00000000-0000-4000-8000-0000000000c1"));
    public static final CatalogueRef MOTIFS = new CatalogueRef(UUID.fromString("00000000-0000-4000-8000-0000000000c2"));
    public static final Instant SIGNALE_LE = Instant.parse("2026-03-02T13:00:00Z");
    public static final InstallationRef HULL = new InstallationRef(UUID.fromString("00000000-0000-4000-8000-000000000101"));

    private SurveillanceFabrique() {
    }

    public static Criteres sarmEnHemocultureApres48h() {
        return new Criteres(List.of(new Critere.Organisme(Set.of(SARM)), new Critere.Specimen(Set.of(HEMOCULTURE)),
                new Critere.DelaiAdmission(48)));
    }

    public static Definition definition(LocataireId locataire, String code) {
        return Definition.creer(new DefinitionId(UUID.randomUUID()), locataire, new Definition.Identite(new CodeDefinition(code),
                new Libelles(Map.of("fr-CA", "SARM nosocomial")), PROGRAMME));
    }

    /** Définition dont la version 1 est publiée avec effet au jour donné. */
    public static Definition publiee(LocataireId locataire, String code, LocalDate effetDu) {
        Definition definition = definition(locataire, code);
        definition.rediger(sarmEnHemocultureApres48h(), AUTEURE);
        definition.publier(effetDu, APPROBATRICE);
        return definition;
    }

    /** Hémoculture à SARM prélevée tant d'heures après l'admission. */
    public static FaitsResultat faits(long heuresApresAdmission) {
        return new FaitsResultat(new ResultatRef(UUID.randomUUID()), HEMOCULTURE, Set.of(SARM),
                ADMISSION.plusHours(heuresApresAdmission), Optional.of(ADMISSION), List.of());
    }

    /** Workflow « à valider → confirmé | exclu », « exclu → à valider » (données de test, aucun état figé dans le code). */
    public static ReglesWorkflow regles() {
        return new ReglesWorkflow(A_VALIDER, Set.of(new Transition(A_VALIDER, CONFIRME), new Transition(A_VALIDER, EXCLU),
                new Transition(EXCLU, A_VALIDER)));
    }

    public static WorkflowCas workflow() {
        return WorkflowCas.vide().avecCatalogues(Optional.of(ETATS), Optional.of(MOTIFS)).avecRegles(regles());
    }

    public static ConstatCas constat(LocalDate debut) {
        return new ConstatCas(PROGRAMME, Optional.of(HULL), debut);
    }

    /** Cas détecté par cette définition (version 1) dans l'installation de Hull. */
    public static Cas detecte(LocataireId locataire, DefinitionId definition) {
        return Cas.detecter(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                constat(LocalDate.parse("2026-03-01")), new Evaluation.Application(definition, 1, new ResultatRef(UUID.randomUUID())),
                SIGNALE_LE);
    }

    /** Cas déclaré par l'auteure dans l'installation de Hull. */
    public static Cas declare(LocataireId locataire) {
        return Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                constat(LocalDate.parse("2026-03-01")), AUTEURE, SIGNALE_LE);
    }

    /** Cas repris du système source « SPI » par le pilote, confirmé dans ce système (ST-49). */
    public static Cas repris(LocataireId locataire) {
        return Cas.reprendre(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                constat(LocalDate.parse("2025-03-14")), new Cas.Historique(CONFIRME, new OrigineCas.Reprise(PILOTE, "SPI")), SIGNALE_LE);
    }

    /** Cas déclaré dans l'installation de Hull, rattaché à un séjour (ST-16 b, règle 8). */
    public static Cas declareAuSejour(LocataireId locataire, SejourRef sejour) {
        return Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                constat(LocalDate.parse("2026-03-01")).rattache(AcquisitionCas.NOSOCOMIALE, Optional.of(sejour)), AUTEURE, SIGNALE_LE);
    }

    /** Cas déclaré dans l'installation de Hull, d'acquisition déjà qualifiée (ST-17). */
    public static Cas declare(LocataireId locataire, AcquisitionCas acquisition) {
        return Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(UUID.randomUUID())),
                constat(LocalDate.parse("2026-03-01")).rattache(acquisition, Optional.empty()), AUTEURE, SIGNALE_LE);
    }

    /** Demande de passage à l'état donné, motivée par l'approbatrice. */
    public static DecisionCas.Demande demande(ValeurRef arrivee) {
        return new DecisionCas.Demande(new DecisionId(UUID.randomUUID()), arrivee,
                new DecisionCas.Motivation(MOTIF, APPROBATRICE, SIGNALE_LE.plusSeconds(3600)));
    }
}
