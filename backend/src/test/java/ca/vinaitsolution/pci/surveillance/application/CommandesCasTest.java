package ca.vinaitsolution.pci.surveillance.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.commande.CorrigerCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DeciderCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DeclarerCasCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirReglesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.application.commande.DesignerCataloguesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.application.vue.SaisieCasVue;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.AcquisitionCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ContexteCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ControleSaisieCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.CorrigerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeciderCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DeclarerCasGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DefinirReglesWorkflowGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.DesignerCataloguesWorkflowGestionnaire;
import ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire.ValeursDesigneesGestionnaire;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasNonModifiable;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EtatsNonDesignes;
import ca.vinaitsolution.pci.surveillance.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.surveillance.domaine.exception.TransitionInterdite;
import ca.vinaitsolution.pci.surveillance.domaine.exception.VersionCasPerimee;
import ca.vinaitsolution.pci.surveillance.domaine.exception.WorkflowAbsent;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Evaluation;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ResultatRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.surveillance.domaine.evenement.CasDecide;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Déclaration, correction, décision et workflow des cas (ST-02 : CA-1 à CA-7, règles 1 à 9). */
class CommandesCasTest {

    private static final Instant MAINTENANT = Instant.parse("2026-03-15T14:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-15");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Acteur VALIDATRICE = new Acteur("conseillere-2");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final SurveillanceMemoire memoire = new SurveillanceMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final ValeursDesigneesGestionnaire valeurs = new ValeursDesigneesGestionnaire(catalogues);
    private final ContexteCasGestionnaire contexte = new ContexteCasGestionnaire(memoire, voisins, voisins, voisins);
    private final ControleSaisieCasGestionnaire controle = new ControleSaisieCasGestionnaire(memoire, valeurs, contexte, horloge());
    private final DeclarerCasGestionnaire declaration = new DeclarerCasGestionnaire(contexte, controle,
            new DeclarerCasGestionnaire.Services(UUID::randomUUID, horloge(), new AcquisitionCasGestionnaire(memoire, catalogues)));
    private final CorrigerCasGestionnaire correction = new CorrigerCasGestionnaire(contexte, controle);
    private final List<EvenementDomaine> decisions = new ArrayList<>();
    private final DeciderCasGestionnaire decision = new DeciderCasGestionnaire(contexte, memoire, valeurs,
            new DeciderCasGestionnaire.Services(UUID::randomUUID, horloge(), decisions::add));
    private final DesignerCataloguesWorkflowGestionnaire designation = new DesignerCataloguesWorkflowGestionnaire(memoire, valeurs);
    private final DefinirReglesWorkflowGestionnaire regles = new DefinirReglesWorkflowGestionnaire(memoire, valeurs);
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID fermee = UUID.randomUUID();
    private final UUID programme = UUID.randomUUID();
    private final UUID programmeRetire = UUID.randomUUID();
    private final UUID aValider = UUID.randomUUID();
    private final UUID confirme = UUID.randomUUID();
    private final UUID exclu = UUID.randomUUID();
    private final UUID etatRetire = UUID.randomUUID();
    private final UUID motif = UUID.randomUUID();
    private UUID patient;
    private UUID etats;
    private UUID motifs;

    @BeforeEach
    void configurer() {
        patient = voisins.patient();
        voisins.installation(hull, true);
        voisins.installation(gatineau, true);
        voisins.installation(fermee, false);
        UUID programmes = catalogues.catalogue("programme");
        catalogues.valeur(programmes, programme, true);
        catalogues.valeur(programmes, programmeRetire, false);
        etats = catalogues.catalogue("etat-cas");
        catalogues.valeur(etats, aValider, true);
        catalogues.valeur(etats, confirme, true);
        catalogues.valeur(etats, exclu, true);
        catalogues.valeur(etats, etatRetire, false);
        motifs = catalogues.catalogue("motif-decision");
        catalogues.valeur(motifs, motif, true);
        ParametresSurveillance parametres = ParametresSurveillance.initiaux(locataire);
        parametres.designer(Optional.of(new CatalogueRef(programmes)));
        memoire.enregistrer(parametres);
    }

    @Test
    void doitDeclarerUnCasDansLEtatInitial() {
        // Arrange
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE);

        // Act
        CasId cree = declaration.traiter(commande);

        // Assert
        assertThat(memoire.cas()).singleElement().satisfies(cas -> {
            assertThat(cas.id()).isEqualTo(cree);
            assertThat(cas.identite().patient()).isEqualTo(new PatientRef(patient));
            assertThat(cas.constat()).isEqualTo(new ConstatCas(new ValeurRef(programme), Optional.of(new InstallationRef(hull)),
                    AUJOURDHUI));
            assertThat(cas.signalement().signaleLe()).isEqualTo(MAINTENANT);
            assertThat(cas.suivi()).isEqualTo(Cas.Suivi.INITIAL);
            assertThat(cas.application()).isEmpty();
        });
    }

    @Test
    void doitExigerLePatient() {
        // Arrange
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.empty(), saisie(hull), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs)
                .containsExactly(new ErreurChamp("patientId", "surveillance.cas.patient-requis"));
    }

    @Test
    void doitRefuserUnPatientInconnuDuTenant() {
        // Arrange
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.of(UUID.randomUUID()), saisie(hull),
                CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> declaration.traiter(commande));
    }

    @Test
    void doitRendreToutesLesErreursDUneSaisieVide() {
        // Arrange
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.of(patient),
                new SaisieCasVue(Optional.empty(), Optional.empty(), Optional.empty()), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(
                new ErreurChamp("programmeId", "surveillance.cas.programme-requis"),
                new ErreurChamp("installationId", "surveillance.cas.installation-requise"),
                new ErreurChamp("debut", "surveillance.cas.debut-requis"));
    }

    @Test
    void doitRefuserUnProgrammeRetireUneInstallationFermeeEtUnDebutFutur() {
        // Arrange
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.of(patient), new SaisieCasVue(
                Optional.of(programmeRetire), Optional.of(fermee), Optional.of(AUJOURDHUI.plusDays(1))), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(
                new ErreurChamp("programmeId", "surveillance.cas.programme-inconnu"),
                new ErreurChamp("installationId", "surveillance.cas.installation-inconnue"),
                new ErreurChamp("debut", "surveillance.cas.debut-futur"));
    }

    @Test
    void doitRefuserUneInstallationHorsDeLaPorteeDeDeclaration() {
        // Arrange
        voisins.limiterA(Set.of(gatineau));
        DeclarerCasCommande commande = new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs)
                .containsExactly(new ErreurChamp("installationId", "surveillance.cas.installation-inconnue"));
    }

    @Test
    void doitCorrigerUnCasDeclareSansDecision() {
        // Arrange
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));

        // Act
        correction.traiter(new CorrigerCasCommande(locataire, cas.valeur(), 0, saisie(gatineau)));

        // Assert
        assertThat(memoire.cas()).singleElement().satisfies(corrige -> {
            assertThat(corrige.constat().installation()).contains(new InstallationRef(gatineau));
            assertThat(corrige.suivi().version()).isEqualTo(1);
        });
    }

    @Test
    void doitCorrigerUnCasDUneInstallationDeLaPorteeLimitee() {
        // Arrange
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        voisins.limiterA(Set.of(hull, gatineau));

        // Act
        correction.traiter(new CorrigerCasCommande(locataire, cas.valeur(), 0, saisie(gatineau)));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(corrige -> corrige.constat().installation())
                .isEqualTo(Optional.of(new InstallationRef(gatineau)));
    }

    @Test
    void doitRefuserDeCorrigerUnCasHorsDeLaPortee() {
        // Arrange
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        voisins.limiterA(Set.of(gatineau));
        CorrigerCasCommande commande = new CorrigerCasCommande(locataire, cas.valeur(), 0, saisie(gatineau));

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> correction.traiter(commande));
    }

    @Test
    void doitRefuserDeCorrigerUnCasDejaDecide() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        decision.traiter(decision(cas, 0, confirme));
        CorrigerCasCommande commande = new CorrigerCasCommande(locataire, cas.valeur(), 1, saisie(gatineau));

        // Act & Assert
        assertThatExceptionOfType(CasNonModifiable.class).isThrownBy(() -> correction.traiter(commande));
    }

    @Test
    void doitConfirmerUnCasEtTracerLaDecision() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));

        // Act
        decision.traiter(decision(cas, 0, confirme));

        // Assert
        assertThat(memoire.cas()).singleElement()
                .satisfies(decide -> assertThat(decide.suivi()).isEqualTo(new Cas.Suivi(Optional.of(new ValeurRef(confirme)), 1)));
        assertThat(memoire.decisions()).singleElement().satisfies(trace -> {
            assertThat(trace.transition()).isEqualTo(new Transition(new ValeurRef(aValider), new ValeurRef(confirme)));
            assertThat(trace.motivation().motif()).isEqualTo(new ValeurRef(motif));
            assertThat(trace.motivation().auteur()).isEqualTo(VALIDATRICE);
            assertThat(trace.motivation().decideLe()).isEqualTo(MAINTENANT);
        });
        assertThat(decisions).singleElement().isInstanceOfSatisfying(CasDecide.class, publie -> {
            assertThat(publie.cas()).isEqualTo(cas.valeur());
            assertThat(publie.etat()).isEqualTo(confirme);
            assertThat(publie.constat().installation()).contains(hull);
            assertThat(publie.decideLe()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void doitRefuserUneDecisionSansWorkflowOperationnel() {
        // Arrange
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        DeciderCasCommande commande = decision(cas, 0, confirme);

        // Act & Assert
        assertThatExceptionOfType(WorkflowAbsent.class).isThrownBy(() -> decision.traiter(commande));
    }

    @Test
    void doitExigerUnEtatEtUnMotif() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        DeciderCasCommande commande = new DeciderCasCommande(locataire, cas.valeur(), 0,
                new DeciderCasCommande.Choix(Optional.empty(), Optional.empty()), VALIDATRICE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> decision.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(
                new ErreurChamp("etatId", "surveillance.cas.etat-requis"),
                new ErreurChamp("motifId", "surveillance.cas.motif-requis"));
    }

    @Test
    void doitRefuserUnEtatRetireEtUnMotifInconnu() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        DeciderCasCommande commande = new DeciderCasCommande(locataire, cas.valeur(), 0,
                new DeciderCasCommande.Choix(Optional.of(etatRetire), Optional.of(UUID.randomUUID())), VALIDATRICE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> decision.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(
                new ErreurChamp("etatId", "surveillance.cas.etat-inconnu"),
                new ErreurChamp("motifId", "surveillance.cas.motif-inconnu"));
    }

    @Test
    void doitRefuserUneTransitionNonPrevueParLeWorkflow() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        DeciderCasCommande commande = decision(cas, 0, exclu);

        // Act & Assert
        assertThatExceptionOfType(TransitionInterdite.class).isThrownBy(() -> decision.traiter(commande));
    }

    @Test
    void doitRefuserUneDecisionSurUneVersionPerimee() {
        // Arrange
        configurerWorkflow();
        CasId cas = declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));
        decision.traiter(decision(cas, 0, confirme));
        DeciderCasCommande commande = decision(cas, 0, confirme);

        // Act & Assert
        assertThatExceptionOfType(VersionCasPerimee.class).isThrownBy(() -> decision.traiter(commande));
    }

    @Test
    void doitNeMontrerUnCasSansInstallationQuAUnePorteeSurToutLeTenant() {
        // Arrange
        configurerWorkflow();
        Cas sansInstallation = Cas.detecter(new Cas.Identite(new CasId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new ConstatCas(new ValeurRef(programme), Optional.empty(), AUJOURDHUI),
                new Evaluation.Application(new DefinitionId(UUID.randomUUID()), 1, new ResultatRef(UUID.randomUUID())), MAINTENANT);
        memoire.ajouter(sansInstallation);
        voisins.limiterA(Set.of(hull));
        DeciderCasCommande commande = decision(sansInstallation.id(), 0, confirme);

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> decision.traiter(commande));
    }

    @Test
    void doitDesignerLesCataloguesDuWorkflow() {
        // Arrange
        DesignerCataloguesWorkflowCommande commande = new DesignerCataloguesWorkflowCommande(locataire, Optional.of(etats),
                Optional.of(motifs));

        // Act
        designation.traiter(commande);

        // Assert
        assertThat(memoire.charger(locataire).workflow()).isEqualTo(new WorkflowCas(Optional.of(new CatalogueRef(etats)),
                Optional.of(new CatalogueRef(motifs)), Optional.empty()));
    }

    @Test
    void doitRefuserLesCataloguesDUnAutreTenant() {
        // Arrange
        DesignerCataloguesWorkflowCommande commande = new DesignerCataloguesWorkflowCommande(locataire,
                Optional.of(UUID.randomUUID()), Optional.of(UUID.randomUUID()));

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> designation.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(
                new ErreurChamp("catalogueEtatsId", "surveillance.parametres.catalogue-inconnu"),
                new ErreurChamp("catalogueMotifsId", "surveillance.parametres.catalogue-inconnu"));
    }

    @Test
    void doitDefinirLEtatInitialEtLesTransitions() {
        // Arrange
        designation.traiter(new DesignerCataloguesWorkflowCommande(locataire, Optional.of(etats), Optional.of(motifs)));

        // Act
        regles.traiter(new DefinirReglesWorkflowCommande(locataire, Optional.of(aValider),
                List.of(new DefinirReglesWorkflowCommande.TransitionSaisie(aValider, confirme))));

        // Assert
        assertThat(memoire.charger(locataire).workflow().regles()).get().satisfies(definies -> {
            assertThat(definies.etatInitial()).isEqualTo(new ValeurRef(aValider));
            assertThat(definies.transitions()).containsExactly(new Transition(new ValeurRef(aValider), new ValeurRef(confirme)));
        });
    }

    @Test
    void doitExigerLeCatalogueDesEtatsAvantLesRegles() {
        // Arrange
        DefinirReglesWorkflowCommande commande = new DefinirReglesWorkflowCommande(locataire, Optional.of(aValider), List.of());

        // Act & Assert
        assertThatExceptionOfType(EtatsNonDesignes.class).isThrownBy(() -> regles.traiter(commande));
    }

    @Test
    void doitExigerUnEtatInitialEnVigueur() {
        // Arrange
        designation.traiter(new DesignerCataloguesWorkflowCommande(locataire, Optional.of(etats), Optional.of(motifs)));
        DefinirReglesWorkflowCommande absent = new DefinirReglesWorkflowCommande(locataire, Optional.empty(), List.of());
        DefinirReglesWorkflowCommande retire = new DefinirReglesWorkflowCommande(locataire, Optional.of(etatRetire), List.of());

        // Act
        List<List<ErreurChamp>> erreurs = List.of(erreurs(() -> regles.traiter(absent)), erreurs(() -> regles.traiter(retire)));

        // Assert
        assertThat(erreurs).containsExactly(
                List.of(new ErreurChamp("etatInitialId", "surveillance.workflow.etat-initial-requis")),
                List.of(new ErreurChamp("etatInitialId", "surveillance.workflow.etat-initial-inconnu")));
    }

    @Test
    void doitRefuserUneTransitionHorsDuCatalogueOuIncomplete() {
        // Arrange
        designation.traiter(new DesignerCataloguesWorkflowCommande(locataire, Optional.of(etats), Optional.of(motifs)));
        DefinirReglesWorkflowCommande inconnue = new DefinirReglesWorkflowCommande(locataire, Optional.of(aValider),
                List.of(new DefinirReglesWorkflowCommande.TransitionSaisie(aValider, UUID.randomUUID())));
        DefinirReglesWorkflowCommande incomplete = new DefinirReglesWorkflowCommande(locataire, Optional.of(aValider),
                List.of(new DefinirReglesWorkflowCommande.TransitionSaisie(null, confirme)));

        // Act
        List<List<ErreurChamp>> erreurs = List.of(erreurs(() -> regles.traiter(inconnue)), erreurs(() -> regles.traiter(incomplete)));

        // Assert
        assertThat(erreurs).allSatisfy(liste -> assertThat(liste)
                        .containsExactly(new ErreurChamp("transitions", "surveillance.workflow.transitions-invalides")));
    }

    private void configurerWorkflow() {
        designation.traiter(new DesignerCataloguesWorkflowCommande(locataire, Optional.of(etats), Optional.of(motifs)));
        regles.traiter(new DefinirReglesWorkflowCommande(locataire, Optional.of(aValider), List.of(
                new DefinirReglesWorkflowCommande.TransitionSaisie(aValider, confirme),
                new DefinirReglesWorkflowCommande.TransitionSaisie(confirme, exclu))));
    }

    /** ST-17, règle 4 : un cas déclaré prend l'acquisition du séjour en cours à sa date de début. */
    @Test
    void doitQualifierLAcquisitionDuCasDeclare() {
        // Arrange
        ParametresSurveillance parametres = memoire.charger(locataire);
        parametres.fixerSeuilNosocomial(Optional.of(48));
        memoire.enregistrer(parametres);
        catalogues.sejourDe(patient, hull, AUJOURDHUI.minusDays(3).atStartOfDay());

        // Act
        declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(cas -> cas.constat().acquisition()).isEqualTo(AcquisitionCas.NOSOCOMIALE);
    }

    /** ST-16 b, règle 8 : le cas déclaré conserve le séjour en cours à sa date de début. */
    @Test
    void doitRattacherLeCasDeclareAuSejourEnCours() {
        // Arrange
        UUID sejour = catalogues.sejourDe(patient, hull, AUJOURDHUI.minusDays(3).atStartOfDay());

        // Act
        declaration.traiter(new DeclarerCasCommande(locataire, Optional.of(patient), saisie(hull), CONSEILLERE));

        // Assert
        assertThat(memoire.cas()).singleElement().extracting(cas -> cas.constat().sejour()).isEqualTo(Optional.of(new SejourRef(sejour)));
    }

    private SaisieCasVue saisie(UUID installation) {
        return new SaisieCasVue(Optional.of(programme), Optional.of(installation), Optional.of(AUJOURDHUI));
    }

    private DeciderCasCommande decision(CasId cas, int version, UUID arrivee) {
        return new DeciderCasCommande(locataire, cas.valeur(), version,
                new DeciderCasCommande.Choix(Optional.of(arrivee), Optional.of(motif)), VALIDATRICE);
    }

    private static List<ErreurChamp> erreurs(ThrowingCallable action) {
        return catchThrowableOfType(ValidationEchouee.class, action).erreurs();
    }

    private static Horloge horloge() {
        return new Horloge() {
            @Override
            public Instant maintenant() {
                return MAINTENANT;
            }

            @Override
            public LocalDate aujourdhui() {
                return AUJOURDHUI;
            }
        };
    }
}
