package ca.vinaitsolution.pci.alerte.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.alerte.application.commande.AccuserAlerteCommande;
import ca.vinaitsolution.pci.alerte.application.commande.DeclarerPortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.DesignerParametresAlerteCommande;
import ca.vinaitsolution.pci.alerte.application.commande.EmettreAlertesCommande;
import ca.vinaitsolution.pci.alerte.application.commande.LeverPortageCommande;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.AccuserAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DeclarerPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.DesignerParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.EmettreAlertesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.LeverPortageGestionnaire;
import ca.vinaitsolution.pci.alerte.application.commande.gestionnaire.ValeursAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.port.AlerteLecture;
import ca.vinaitsolution.pci.alerte.application.requete.LireParametresAlerteRequete;
import ca.vinaitsolution.pci.alerte.application.requete.ListerAlertesRequete;
import ca.vinaitsolution.pci.alerte.application.requete.ListerPortagesRequete;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.LireParametresAlerteGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerAlertesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.requete.gestionnaire.ListerPortagesGestionnaire;
import ca.vinaitsolution.pci.alerte.application.vue.AlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.MouvementVue;
import ca.vinaitsolution.pci.alerte.application.vue.ParametresAlerteVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.alerte.domaine.evenement.PortageSignale;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.evenement.AlerteEmise;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteDejaAccusee;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageDejaLeve;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageIntrouvable;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import java.util.ArrayList;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

/** Portages, émission et accusé des alertes (ST-05 : CA-1 à CA-3, CA-5, CA-6 ; règles 1 à 7). */
class CommandesAlerteTest {

    private static final Instant MAINTENANT = Instant.parse("2026-11-02T14:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-02");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final LocalDateTime ADMISSION = LocalDateTime.parse("2026-11-02T08:30");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final AlerteMemoire memoire = new AlerteMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final ValeursAlerteGestionnaire valeurs = new ValeursAlerteGestionnaire(catalogues);
    private final UUID casDuPatient = UUID.randomUUID();
    private final List<EvenementDomaine> signales = new ArrayList<>();
    private final DeclarerPortageGestionnaire declaration = new DeclarerPortageGestionnaire(memoire, memoire,
            new DeclarerPortageGestionnaire.Voisins(voisins, (tenant, cas, patient) -> cas.equals(casDuPatient.toString()), valeurs),
            new DeclarerPortageGestionnaire.Services(UUID::randomUUID, horloge(), signales::add));
    private final LeverPortageGestionnaire levee = new LeverPortageGestionnaire(memoire, memoire, valeurs,
            new LeverPortageGestionnaire.Services(horloge(), signales::add));
    private final List<EvenementDomaine> emises = new ArrayList<>();
    private final EmettreAlertesGestionnaire emission = new EmettreAlertesGestionnaire(memoire, memoire,
            new EmettreAlertesGestionnaire.Services(UUID::randomUUID, horloge()), emises::add);
    private final AccuserAlerteGestionnaire accuse = new AccuserAlerteGestionnaire(memoire, voisins, horloge());
    private final UUID hull = UUID.randomUUID();
    private final UUID epc = UUID.randomUUID();
    private final UUID ancien = UUID.randomUUID();
    private final UUID negativation = UUID.randomUUID();
    private UUID agents;
    private UUID motifsFin;
    private UUID patient;

    @BeforeEach
    void configurer() {
        patient = voisins.patient();
        agents = catalogues.catalogue("agent-bmr");
        catalogues.valeur(agents, epc, true);
        catalogues.valeur(agents, ancien, false);
        motifsFin = catalogues.catalogue("motif-fin");
        catalogues.valeur(motifsFin, negativation, true);
        memoire.enregistrer(new ParametresAlerte(locataire, new ParametresAlerte.Designation(Optional.of(new CatalogueRef(agents)),
                Optional.of(new CatalogueRef(motifsFin)))));
    }

    @Test
    void doitDeclarerUnPortageCitantUnCasDuPatient() {
        // Act
        PortageId id = declarer(LocalDate.parse("2026-10-01"));

        // Assert
        assertThat(memoire.portages()).singleElement().satisfies(portage -> {
            assertThat(portage.id()).isEqualTo(id);
            assertThat(portage.declaration().cas()).isPresent();
            assertThat(portage.declaration().signature().auteur()).isEqualTo(CONSEILLERE);
        });
        assertThat(signales).singleElement().isInstanceOfSatisfying(PortageSignale.class, signal -> {
            assertThat(signal.portage()).isEqualTo(id.valeur());
            assertThat(signal.mouvement()).isEqualTo(PortageSignale.Mouvement.DEBUT);
            assertThat(signal.date()).isEqualTo(LocalDate.parse("2026-10-01"));
        });
    }

    @Test
    void doitRefuserUnPatientInconnu() {
        // Arrange
        DeclarerPortageCommande commande = new DeclarerPortageCommande(locataire, UUID.randomUUID(), saisie(AUJOURDHUI), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> declaration.traiter(commande));
    }

    @Test
    void doitRendreToutesLesErreursDUneSaisieVide() {
        // Arrange
        DeclarerPortageCommande commande = new DeclarerPortageCommande(locataire, patient,
                new SaisiePortageVue(Optional.empty(), Optional.empty(), Optional.empty()), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("agentId", "alerte.portage.agent-requis"),
                new ErreurChamp("debut", "alerte.portage.debut-requis"));
    }

    @Test
    void doitRefuserUnAgentRetireUnDebutFuturEtUnCasDUnAutrePatient() {
        // Arrange
        DeclarerPortageCommande commande = new DeclarerPortageCommande(locataire, patient, new SaisiePortageVue(Optional.of(ancien),
                Optional.of(AUJOURDHUI.plusDays(1)), Optional.of(UUID.randomUUID())), CONSEILLERE);

        // Act
        List<ErreurChamp> erreurs = erreurs(() -> declaration.traiter(commande));

        // Assert
        assertThat(erreurs).containsExactly(new ErreurChamp("agentId", "alerte.portage.agent-inconnu"),
                new ErreurChamp("debut", "alerte.portage.debut-futur"), new ErreurChamp("casId", "alerte.portage.cas-inconnu"));
    }

    @Test
    void doitLeverUnPortageAvecUnMotifEnVigueur() {
        // Arrange
        PortageId id = declarer(LocalDate.parse("2026-10-01"));

        // Act
        levee.traiter(lever(id, Optional.of(LocalDate.parse("2026-10-20")), Optional.of(negativation)));

        // Assert
        assertThat(memoire.portages()).singleElement().satisfies(portage ->
                assertThat(portage.levee()).get().satisfies(fin -> assertThat(fin.fin()).isEqualTo(LocalDate.parse("2026-10-20"))));
        assertThat(signales).last().isInstanceOfSatisfying(PortageSignale.class, signal -> {
            assertThat(signal.mouvement()).isEqualTo(PortageSignale.Mouvement.FIN);
            assertThat(signal.date()).isEqualTo(LocalDate.parse("2026-10-20"));
            assertThat(signal.survenuLe()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void doitExigerLaFinEtUnMotifEnVigueur() {
        // Arrange
        PortageId id = declarer(LocalDate.parse("2026-10-01"));
        LeverPortageCommande vide = lever(id, Optional.empty(), Optional.empty());
        LeverPortageCommande inconnu = lever(id, Optional.of(AUJOURDHUI), Optional.of(UUID.randomUUID()));

        // Act
        List<List<ErreurChamp>> erreurs = List.of(erreurs(() -> levee.traiter(vide)), erreurs(() -> levee.traiter(inconnu)));

        // Assert
        assertThat(erreurs).containsExactly(List.of(new ErreurChamp("fin", "alerte.portage.fin-requise"),
                new ErreurChamp("motifFinId", "alerte.portage.motif-requis")),
                List.of(new ErreurChamp("motifFinId", "alerte.portage.motif-inconnu")));
    }

    @Test
    void doitRefuserDeLeverDeuxFois() {
        // Arrange
        PortageId id = declarer(LocalDate.parse("2026-10-01"));
        levee.traiter(lever(id, Optional.of(AUJOURDHUI), Optional.of(negativation)));
        LeverPortageCommande seconde = lever(id, Optional.of(AUJOURDHUI), Optional.of(negativation));

        // Act & Assert
        assertThatExceptionOfType(PortageDejaLeve.class).isThrownBy(() -> levee.traiter(seconde));
    }

    @Test
    void doitCacherLePortageDUnAutrePatient() {
        // Arrange
        PortageId id = declarer(LocalDate.parse("2026-10-01"));
        LeverPortageCommande autrePatient = new LeverPortageCommande(locataire, new LeverPortageCommande.Cible(UUID.randomUUID(),
                id.valeur()), Optional.of(AUJOURDHUI), Optional.of(negativation), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(PortageIntrouvable.class).isThrownBy(() -> levee.traiter(autrePatient));
    }

    @Test
    void doitEmettreUneAlerteParPortageActifUneSeuleFoisParMouvement() {
        // Arrange
        declarer(LocalDate.parse("2026-10-01"));
        PortageId leve = declarer(LocalDate.parse("2026-10-02"));
        levee.traiter(lever(leve, Optional.of(LocalDate.parse("2026-10-20")), Optional.of(negativation)));
        EmettreAlertesCommande commande = admission();
        emission.traiter(commande);

        // Act
        emission.traiter(commande);

        // Assert
        assertThat(memoire.alertes()).singleElement().satisfies(alerte -> {
            assertThat(alerte.mouvement().installation()).isEqualTo(new InstallationRef(hull));
            assertThat(alerte.emiseLe()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void doitPublierLAlerteEmiseSansRenseignementSurLePatient() {
        // Arrange
        declarer(LocalDate.parse("2026-10-01"));
        EmettreAlertesCommande commande = admission();

        // Act
        emission.traiter(commande);

        // Assert
        assertThat(emises).filteredOn(AlerteEmise.class::isInstance)
                .containsExactly(new AlerteEmise(locataire, memoire.alertes().getFirst().id().valeur()));
    }

    @Test
    void doitNEmettreAucuneAlerteSansPortageActif() {
        // Arrange
        PortageId id = declarer(LocalDate.parse("2026-10-01"));
        levee.traiter(lever(id, Optional.of(LocalDate.parse("2026-10-20")), Optional.of(negativation)));

        // Act
        emission.traiter(admission());

        // Assert
        assertThat(memoire.alertes()).isEmpty();
    }

    @Test
    void doitAccuserUneAlerteDeSaPortee() {
        // Arrange
        declarer(LocalDate.parse("2026-10-01"));
        emission.traiter(admission());
        UUID alerte = memoire.alertes().getFirst().id().valeur();
        voisins.limiterA(Set.of(hull));

        // Act
        accuse.traiter(new AccuserAlerteCommande(locataire, alerte, CONSEILLERE));

        // Assert
        assertThat(memoire.alertes()).singleElement().satisfies(trouvee ->
                assertThat(trouvee.accuse()).get().satisfies(signature -> assertThat(signature.le()).isEqualTo(MAINTENANT)));
    }

    @Test
    void doitCacherUneAlerteHorsPortee() {
        // Arrange
        declarer(LocalDate.parse("2026-10-01"));
        emission.traiter(admission());
        AccuserAlerteCommande commande = new AccuserAlerteCommande(locataire, memoire.alertes().getFirst().id().valeur(), CONSEILLERE);
        voisins.limiterA(Set.of(UUID.randomUUID()));

        // Act & Assert
        assertThatExceptionOfType(AlerteIntrouvable.class).isThrownBy(() -> accuse.traiter(commande));
    }

    @Test
    void doitRefuserUnSecondAccuse() {
        // Arrange
        declarer(LocalDate.parse("2026-10-01"));
        emission.traiter(admission());
        AccuserAlerteCommande commande = new AccuserAlerteCommande(locataire, memoire.alertes().getFirst().id().valeur(), CONSEILLERE);
        accuse.traiter(commande);

        // Act & Assert
        assertThatExceptionOfType(AlerteDejaAccusee.class).isThrownBy(() -> accuse.traiter(commande));
    }

    @Test
    void doitDesignerLesCataloguesDuTenantSeulement() {
        // Arrange
        DesignerParametresAlerteGestionnaire designation = new DesignerParametresAlerteGestionnaire(memoire, valeurs);
        DesignerParametresAlerteCommande inconnus = new DesignerParametresAlerteCommande(locataire, Optional.of(UUID.randomUUID()),
                Optional.of(UUID.randomUUID()));

        // Act
        designation.traiter(new DesignerParametresAlerteCommande(locataire, Optional.of(agents), Optional.empty()));

        // Assert
        assertThat(memoire.charger(locataire).designation()).isEqualTo(new ParametresAlerte.Designation(
                Optional.of(new CatalogueRef(agents)), Optional.empty()));
        assertThat(erreurs(() -> designation.traiter(inconnus))).extracting(ErreurChamp::champ)
                .containsExactly("catalogueAgentsId", "catalogueMotifsFinId");
    }

    @Test
    void doitLireLesValeursDesCataloguesDesignes() {
        // Arrange
        LireParametresAlerteGestionnaire lecture = new LireParametresAlerteGestionnaire(memoire, catalogues, valeurs);

        // Act
        ParametresAlerteVue vue = lecture.traiter(new LireParametresAlerteRequete(locataire));

        // Assert
        assertThat(vue.catalogueAgentsId()).contains(agents);
        assertThat(vue.valeurs().agents()).extracting(valeur -> valeur.id()).containsExactly(epc, ancien);
        assertThat(vue.valeurs().motifsFin()).hasSize(1);
        assertThat(lecture.traiter(new LireParametresAlerteRequete(new LocataireId(UUID.randomUUID()))).valeurs().agents()).isEmpty();
    }

    private static final UUID ABSORBE = UUID.randomUUID();

    @Test
    void doitTransmettreLaPorteeEtLesDossiersReunisALaLecture() {
        // Arrange
        AtomicReference<Object> transmis = new AtomicReference<>();
        AlerteLecture lecture = new AlerteLecture() {
            @Override
            public Page<AlerteVue> alertes(LocataireId tenant, FiltreAlertes filtre, Pagination pagination) {
                transmis.set(filtre);
                return new Page<>(List.of(), 1, 20, 0);
            }

            @Override
            public Page<PortageVue> portages(LocataireId tenant, List<PatientRef> cible, Pagination pagination) {
                transmis.set(cible);
                return new Page<>(List.of(), 1, 20, 0);
            }
        };
        voisins.limiterA(Set.of(hull));

        // Act
        new ListerAlertesGestionnaire(lecture, voisins).traiter(new ListerAlertesRequete(locataire, true, new Pagination(1, 20)));

        // Assert
        assertThat(transmis.get()).isEqualTo(new AlerteLecture.FiltreAlertes(Optional.of(Set.of(new InstallationRef(hull))), true));
        new ListerPortagesGestionnaire(lecture, voisins, new EquivalencesPatientsFixes().fusionner(locataire, patient.toString(),
                ABSORBE.toString())).traiter(new ListerPortagesRequete(locataire, patient, new Pagination(1, 20)));
        assertThat(transmis.get()).isEqualTo(List.of(new PatientRef(patient), new PatientRef(ABSORBE)));
    }

    @Test
    void doitRefuserLesPortagesDUnPatientInconnuDuTenant() {
        // Arrange
        ListerPortagesGestionnaire liste = new ListerPortagesGestionnaire(lectureVide(), voisins, new EquivalencesPatientsFixes());
        ListerPortagesRequete requete = new ListerPortagesRequete(locataire, UUID.randomUUID(), new Pagination(1, 20));

        // Act & Assert
        assertThatExceptionOfType(PatientInconnu.class).isThrownBy(() -> liste.traiter(requete));
    }

    /** Lecture sans données : le refus du patient inconnu survient avant toute lecture. */
    private static AlerteLecture lectureVide() {
        return new AlerteLecture() {
            @Override
            public Page<AlerteVue> alertes(LocataireId tenant, FiltreAlertes filtre, Pagination pagination) {
                return new Page<>(List.of(), 1, 20, 0);
            }

            @Override
            public Page<PortageVue> portages(LocataireId tenant, List<PatientRef> dossiers, Pagination pagination) {
                return new Page<>(List.of(), 1, 20, 0);
            }
        };
    }

    private PortageId declarer(LocalDate debut) {
        return declaration.traiter(new DeclarerPortageCommande(locataire, patient, saisie(debut), CONSEILLERE));
    }

    private SaisiePortageVue saisie(LocalDate debut) {
        return new SaisiePortageVue(Optional.of(epc), Optional.of(debut), Optional.of(casDuPatient));
    }

    private LeverPortageCommande lever(PortageId id, Optional<LocalDate> fin, Optional<UUID> motif) {
        return new LeverPortageCommande(locataire, new LeverPortageCommande.Cible(patient, id.valeur()), fin, motif, CONSEILLERE);
    }

    private EmettreAlertesCommande admission() {
        return new EmettreAlertesCommande(locataire, new MouvementVue(patient, UUID.randomUUID(), hull, "ADMISSION", ADMISSION));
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
