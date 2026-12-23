package ca.vinaitsolution.pci.eclosion.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.commande.AjusterEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.CloturerEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.DefinirReglesSignalCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.DesignerParametresEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.OuvrirEclosionCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.RattacherCasCommande;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.AjusterEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.CloturerEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ContexteEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DefinirReglesSignalGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.DesignerParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.OuvrirEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.RattacherCasGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.commande.gestionnaire.ValeursEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.port.EclosionLecture;
import ca.vinaitsolution.pci.eclosion.application.requete.LireEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.LireParametresEclosionRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerEclosionsRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerSignauxRequete;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.LireParametresEclosionGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerEclosionsGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire.ListerSignauxGestionnaire;
import ca.vinaitsolution.pci.eclosion.application.vue.CataloguesEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionDetailVue;
import ca.vinaitsolution.pci.eclosion.application.vue.ParametresEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.RegleSignalVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieEclosionVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisiePerimetreVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SaisieRattachementVue;
import ca.vinaitsolution.pci.eclosion.application.vue.SignalVue;
import ca.vinaitsolution.pci.eclosion.domaine.entite.Eclosion;
import ca.vinaitsolution.pci.eclosion.domaine.entite.ParametresEclosion;
import ca.vinaitsolution.pci.eclosion.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.exception.ClotureAnterieureDernierCas;
import ca.vinaitsolution.pci.eclosion.domaine.exception.EclosionIntrouvable;
import ca.vinaitsolution.pci.eclosion.domaine.exception.NumeroDejaUtilise;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.EclosionId;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Rattachement;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.Signature;
import ca.vinaitsolution.pci.eclosion.doublure.EclosionMemoire;
import ca.vinaitsolution.pci.eclosion.doublure.ObservationCasMemoire;
import ca.vinaitsolution.pci.surveillance.application.vue.CasObserveVue;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Ouverture, rattachement, clôture, paramètres, signaux et lectures des éclosions (ST-06 : CA-1 à CA-6 ; règles 1 à 6). */
class CommandesEclosionTest {

    private static final Instant MAINTENANT = Instant.parse("2026-03-12T14:00:00Z");
    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-03-12");
    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final EclosionMemoire memoire = new EclosionMemoire();
    private final VoisinsSurveillanceFixes catalogues = new VoisinsSurveillanceFixes();
    private final VoisinsCasFixes voisins = new VoisinsCasFixes();
    private final ObservationCasMemoire observation = new ObservationCasMemoire(locataire);
    private final ValeursEclosionGestionnaire valeurs = new ValeursEclosionGestionnaire(catalogues);
    private final ContexteEclosionGestionnaire contexte = new ContexteEclosionGestionnaire(memoire, memoire,
            new ContexteEclosionGestionnaire.Voisins(voisins, valeurs, voisins));
    private final OuvrirEclosionGestionnaire ouverture = new OuvrirEclosionGestionnaire(memoire, contexte,
            new OuvrirEclosionGestionnaire.Services(UUID::randomUUID, horloge()));
    private final RattacherCasGestionnaire rattachement = new RattacherCasGestionnaire(memoire, contexte, observation, horloge());
    private final CloturerEclosionGestionnaire cloture = new CloturerEclosionGestionnaire(memoire, contexte, observation, horloge());
    private final UUID hull = UUID.randomUUID();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID courteDuree = UUID.randomUUID();
    private final UUID norovirus = UUID.randomUUID();
    private final UUID isolement = UUID.randomUUID();
    private final UUID gastro = UUID.randomUUID();
    private UUID programmes;

    @BeforeEach
    void configurer() {
        voisins.installation(hull, true);
        voisins.installation(gatineau, true);
        UUID categories = catalogues.catalogue("categorie-eclosion");
        catalogues.valeur(categories, courteDuree, true);
        UUID agents = catalogues.catalogue("agent");
        catalogues.valeur(agents, norovirus, true);
        UUID mesures = catalogues.catalogue("mesure");
        catalogues.valeur(mesures, isolement, true);
        programmes = catalogues.catalogue("programme");
        catalogues.valeur(programmes, gastro, true);
        memoire.enregistrer(new ParametresEclosion(locataire, new ParametresEclosion.Designation(Optional.of(new CatalogueRef(categories)),
                Optional.of(new CatalogueRef(agents)), Optional.of(new CatalogueRef(mesures)), Optional.of(new CatalogueRef(programmes))),
                memoire.charger(locataire).regles()));
    }

    @Test
    void doitOuvrirUneEclosionDansLaPortee() {
        // Act
        EclosionId id = ouvrir("ECL-2026-001");

        // Assert
        assertThat(memoire.eclosions()).singleElement().satisfies(eclosion -> {
            assertThat(eclosion.id()).isEqualTo(id);
            assertThat(eclosion.ouverture().signature().auteur()).isEqualTo(CONSEILLERE);
            assertThat(eclosion.perimetre().lieux()).containsExactly(new InstallationRef(hull));
            assertThat(eclosion.ouverture().agent()).isPresent();
        });
    }

    @Test
    void doitRendreLesErreursDeChampManquantesEnsemble() {
        // Arrange
        OuvrirEclosionCommande vide = new OuvrirEclosionCommande(locataire, new SaisieEclosionVue(Optional.of(" "), Optional.empty(),
                Optional.empty(), Optional.empty()), new SaisiePerimetreVue(Set.of(), Set.of()), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> ouverture.traiter(vide))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ)
                        .containsExactly("numero", "categorieId", "debut", "lieux"));
    }

    @Test
    void doitExigerUnNumeroNonBlanc() {
        // Arrange
        OuvrirEclosionCommande blanc = new OuvrirEclosionCommande(locataire, new SaisieEclosionVue(Optional.of(" "),
                Optional.of(courteDuree), Optional.of(norovirus), Optional.of(AUJOURDHUI)), new SaisiePerimetreVue(Set.of(hull), Set.of()),
                CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> ouverture.traiter(blanc))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("numero", "eclosion.numero-requis")));
    }

    @Test
    void doitRefuserDesValeursInconnuesOuHorsPortee() {
        // Arrange
        voisins.limiterA(Set.of(hull));
        UUID inconnue = UUID.randomUUID();
        OuvrirEclosionCommande invalide = new OuvrirEclosionCommande(locataire, new SaisieEclosionVue(Optional.of("ECL 1"),
                Optional.of(inconnue), Optional.of(inconnue), Optional.of(AUJOURDHUI.plusDays(1))),
                new SaisiePerimetreVue(Set.of(hull, gatineau), Set.of(inconnue)), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> ouverture.traiter(invalide))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(
                        "eclosion.numero-invalide", "eclosion.categorie-inconnue", "eclosion.agent-inconnu", "eclosion.debut-futur",
                        "eclosion.lieu-inconnu", "eclosion.mesure-inconnue"));
    }

    @Test
    void doitRefuserUnLieuInconnuDuTenant() {
        // Arrange
        SaisiePerimetreVue inconnu = new SaisiePerimetreVue(Set.of(UUID.randomUUID()), Set.of());
        EclosionId id = ouvrir("ECL-2026-002");

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new AjusterEclosionGestionnaire(memoire, contexte)
                .traiter(new AjusterEclosionCommande(locataire, id.valeur(), inconnu)));
    }

    @Test
    void doitRefuserUnNumeroDejaUtilise() {
        // Arrange
        ouvrir("ECL-2026-003");

        // Act & Assert
        assertThatExceptionOfType(NumeroDejaUtilise.class).isThrownBy(() -> ouvrir("ECL-2026-003"));
    }

    @Test
    void doitAjusterLieuxEtMesures() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-004");

        // Act
        new AjusterEclosionGestionnaire(memoire, contexte).traiter(new AjusterEclosionCommande(locataire, id.valeur(),
                new SaisiePerimetreVue(Set.of(hull, gatineau), Set.of())));

        // Assert
        assertThat(memoire.eclosions().getFirst().perimetre().lieux()).hasSize(2);
        assertThat(memoire.eclosions().getFirst().perimetre().mesures()).isEmpty();
    }

    @Test
    void doitRattacherUnCasVisibleEnTracantSaJustification() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-005");
        CasObserveVue cas = observation.ajouter(gastro, Optional.of(hull), AUJOURDHUI);

        // Act
        rattacher(id, cas.id(), "  Même unité  ");

        // Assert
        assertThat(memoire.eclosions().getFirst().suivi().rattachements()).singleElement().satisfies(lien -> {
            assertThat(lien.justification()).isEqualTo("Même unité");
            assertThat(lien.signature().auteur()).isEqualTo(CONSEILLERE);
            assertThat(lien.signature().le()).isEqualTo(MAINTENANT);
        });
    }

    @Test
    void doitRattacherUnCasHorsSejourAvecUnePorteeSurToutLeTenant() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-006");
        CasObserveVue horsSejour = observation.ajouter(gastro, Optional.empty(), AUJOURDHUI);

        // Act
        rattacher(id, horsSejour.id(), "Contact familial");

        // Assert
        assertThat(memoire.eclosions().getFirst().cas()).hasSize(1);
    }

    @Test
    void doitCacherUnCasDUneInstallationHorsDeLaPorteeDeGestion() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-007");
        voisins.limiterA(Set.of(hull));
        UUID gatineauCas = observation.ajouter(gastro, Optional.of(gatineau), AUJOURDHUI).id();

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> rattacher(id, gatineauCas, "Même agent"));
    }

    @Test
    void doitCacherUnCasHorsSejourAUnePorteeLimitee() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-016");
        voisins.limiterA(Set.of(hull));
        UUID horsSejour = observation.ajouter(gastro, Optional.empty(), AUJOURDHUI).id();

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> rattacher(id, horsSejour, "Même agent"));
    }

    @Test
    void doitCacherUnCasInconnu() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-017");

        // Act & Assert
        assertThatExceptionOfType(CasIntrouvable.class).isThrownBy(() -> rattacher(id, UUID.randomUUID(), "Même agent"));
    }

    @Test
    void doitCacherUneEclosionHorsDeLaPortee() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-008");
        voisins.limiterA(Set.of(gatineau));
        UUID cas = observation.ajouter(gastro, Optional.of(gatineau), AUJOURDHUI).id();

        // Act & Assert
        assertThatExceptionOfType(EclosionIntrouvable.class).isThrownBy(() -> rattacher(id, cas, "Même agent"));
    }

    @Test
    void doitExigerUnCasEtUneJustificationBornee() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-009");
        RattacherCasCommande vide = new RattacherCasCommande(locataire, id.valeur(), new SaisieRattachementVue(Optional.empty(),
                Optional.of("  ")), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rattachement.traiter(vide))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code)
                        .containsExactly("eclosion.cas-requis", "eclosion.justification-requise"));
    }

    @Test
    void doitBornerLaJustification() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-018");
        RattacherCasCommande longue = new RattacherCasCommande(locataire, id.valeur(), new SaisieRattachementVue(
                Optional.of(UUID.randomUUID()), Optional.of("x".repeat(501))), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rattachement.traiter(longue))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code)
                        .containsExactly("eclosion.justification-trop-longue"));
    }

    @Test
    void doitRefuserDeCloturerAvantLeDernierCas() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-010");
        rattacher(id, observation.ajouter(gastro, Optional.of(hull), LocalDate.parse("2026-03-10")).id(), "Index");
        rattacher(id, observation.ajouter(gastro, Optional.of(hull), LocalDate.parse("2026-03-04")).id(), "Second");

        // Act & Assert
        assertThatExceptionOfType(ClotureAnterieureDernierCas.class).isThrownBy(() -> cloturer(id, LocalDate.parse("2026-03-05")));
    }

    @Test
    void doitCloturerApresLeDernierCas() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-011");
        rattacher(id, observation.ajouter(gastro, Optional.of(hull), LocalDate.parse("2026-03-10")).id(), "Index");

        // Act
        cloturer(id, LocalDate.parse("2026-03-11"));

        // Assert
        assertThat(memoire.eclosions().getFirst().estOuverte()).isFalse();
    }

    @Test
    void doitExigerUneFin() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-012");
        CloturerEclosionCommande sansFin = new CloturerEclosionCommande(locataire, id.valeur(), Optional.empty(), CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> cloture.traiter(sansFin))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code)
                        .containsExactly("eclosion.cloture.fin-requise"));
    }

    @Test
    void doitRefuserUneFinFuture() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-019");

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> cloturer(id, AUJOURDHUI.plusDays(1)))
                .satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code)
                        .containsExactly("eclosion.cloture.fin-future"));
    }

    @Test
    void doitDesignerLesCataloguesConnusSeulement() {
        // Arrange
        DesignerParametresEclosionGestionnaire designation = new DesignerParametresEclosionGestionnaire(memoire, valeurs);
        UUID inconnu = UUID.randomUUID();

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> designation.traiter(new DesignerParametresEclosionCommande(
                locataire, new CataloguesEclosionVue(Optional.of(inconnu), Optional.of(inconnu), Optional.of(inconnu),
                Optional.of(inconnu))))).satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::champ)
                .containsExactly("catalogueCategoriesId", "catalogueAgentsId", "catalogueMesuresId", "catalogueProgrammesId"));
    }

    @Test
    void doitRemplacerLaDesignation() {
        // Arrange
        DesignerParametresEclosionGestionnaire designation = new DesignerParametresEclosionGestionnaire(memoire, valeurs);

        // Act
        designation.traiter(new DesignerParametresEclosionCommande(locataire, new CataloguesEclosionVue(Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.of(programmes))));

        // Assert
        assertThat(memoire.charger(locataire).designation().categories()).isEmpty();
        assertThat(memoire.charger(locataire).designation().programmes()).contains(new CatalogueRef(programmes));
    }

    @Test
    void doitDefinirDesReglesDeSignalValides() {
        // Arrange
        DefinirReglesSignalGestionnaire regles = new DefinirReglesSignalGestionnaire(memoire, valeurs);

        // Act
        regles.traiter(new DefinirReglesSignalCommande(locataire, List.of(regle(gastro, 3, 2))));

        // Assert
        assertThat(memoire.charger(locataire).regles().regles()).singleElement().satisfies(regle -> {
            assertThat(regle.seuil()).isEqualTo(3);
            assertThat(regle.fenetreJours()).isEqualTo(2);
        });
    }

    @Test
    void doitAccepterCinquanteReglesDeSignal() {
        // Arrange
        List<UUID> cinquante = Stream.generate(UUID::randomUUID).limit(50).toList();
        cinquante.forEach(programme -> catalogues.valeur(programmes, programme, true));
        DefinirReglesSignalGestionnaire regles = new DefinirReglesSignalGestionnaire(memoire, valeurs);

        // Act
        regles.traiter(new DefinirReglesSignalCommande(locataire, cinquante.stream().map(programme -> regle(programme, 3, 2)).toList()));

        // Assert
        assertThat(memoire.charger(locataire).regles().regles()).hasSize(50);
    }

    @Test
    void doitRefuserDesReglesDeSignalInvalidesSansDoublonDErreur() {
        // Arrange
        DefinirReglesSignalGestionnaire regles = new DefinirReglesSignalGestionnaire(memoire, valeurs);
        List<RegleSignalVue> invalides = new ArrayList<>(Collections.nCopies(50, regle(gastro, 1, 15)));
        invalides.add(new RegleSignalVue(Optional.empty(), Optional.empty(), Optional.empty()));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> regles.traiter(new DefinirReglesSignalCommande(locataire,
                invalides))).satisfies(erreur -> assertThat(erreur.erreurs()).extracting(ErreurChamp::code).containsExactly(
                "eclosion.signal.trop-de-regles", "eclosion.signal.seuil-invalide", "eclosion.signal.fenetre-invalide",
                "eclosion.signal.programme-inconnu", "eclosion.signal.programme-en-double"));
    }

    @Test
    void doitProposerUneInvestigationSansCreerDEclosion() {
        // Arrange
        new DefinirReglesSignalGestionnaire(memoire, valeurs).traiter(new DefinirReglesSignalCommande(locataire,
                List.of(regle(gastro, 3, 2))));
        observation.ajouter(gastro, Optional.of(hull), AUJOURDHUI);
        observation.ajouter(gastro, Optional.of(hull), AUJOURDHUI.minusDays(1));
        observation.ajouter(gastro, Optional.of(hull), AUJOURDHUI);
        observation.ajouter(gastro, Optional.of(gatineau), AUJOURDHUI);
        observation.ajouter(gastro, Optional.of(gatineau), AUJOURDHUI);
        observation.ajouter(gastro, Optional.of(gatineau), AUJOURDHUI);
        voisins.limiterA(Set.of(hull));

        // Act
        List<SignalVue> signaux = signaux().traiter(new ListerSignauxRequete(locataire, AUJOURDHUI));

        // Assert
        assertThat(signaux).singleElement().satisfies(signal -> {
            assertThat(signal.installationId()).isEqualTo(hull);
            assertThat(signal.cas()).hasSize(3);
            assertThat(signal.regle().seuil()).isEqualTo(3);
        });
        assertThat(memoire.eclosions()).isEmpty();
    }

    @Test
    void doitNeSignalerAucunRegroupementSansRegle() {
        // Arrange
        observation.ajouter(gastro, Optional.of(hull), AUJOURDHUI);

        // Act
        List<SignalVue> signaux = signaux().traiter(new ListerSignauxRequete(locataire, AUJOURDHUI));

        // Assert
        assertThat(signaux).isEmpty();
    }

    @Test
    void doitPresenterLaFicheAvecSaLigneDuTempsEtSaCourbe() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-013");
        rattacher(id, observation.ajouter(gastro, Optional.of(hull), LocalDate.parse("2026-03-10")).id(), "Second");
        rattacher(id, observation.ajouter(gastro, Optional.of(hull), LocalDate.parse("2026-03-08")).id(), "Index");

        // Act
        Optional<EclosionDetailVue> fiche = fiche().traiter(new LireEclosionRequete(locataire, id.valeur()));

        // Assert
        assertThat(fiche).get().satisfies(detail -> {
            assertThat(detail.suivi().cas()).extracting(EclosionDetailVue.CasRattacheVue::justification)
                    .containsExactly("Index", "Second");
            assertThat(detail.suivi().courbe()).extracting(EclosionDetailVue.PointCourbeVue::nombre).containsExactly(1L, 0L, 1L);
            assertThat(detail.resume().nombreCas()).isEqualTo(2);
            assertThat(detail.suivi().cloture()).isEmpty();
            assertThat(detail.mesures()).containsExactly(isolement);
        });
    }

    @Test
    void doitPresenterUnCasIllisibleEnFinDeLigneDuTemps() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-014");
        rattacher(id, observation.ajouter(gastro, Optional.empty(), AUJOURDHUI).id(), "Lisible");
        Eclosion eclosion = memoire.charger(locataire, id).orElseThrow();
        eclosion.rattacher(new Rattachement(
                new CasRef(UUID.randomUUID()), "Illisible",
                new Signature(CONSEILLERE, MAINTENANT)));
        memoire.mettreAJour(eclosion);
        cloturer(id, AUJOURDHUI);

        // Act
        Optional<EclosionDetailVue> fiche = fiche().traiter(new LireEclosionRequete(locataire, id.valeur()));

        // Assert
        assertThat(fiche).get().satisfies(detail -> {
            assertThat(detail.suivi().cas()).extracting(EclosionDetailVue.CasRattacheVue::justification)
                    .containsExactly("Lisible", "Illisible");
            assertThat(detail.suivi().cas().getLast().observe()).isEmpty();
            assertThat(detail.suivi().cloture()).isPresent();
            assertThat(detail.resume().periode().fin()).contains(AUJOURDHUI);
        });
    }

    @Test
    void doitCacherLaFicheHorsDeLaPortee() {
        // Arrange
        EclosionId id = ouvrir("ECL-2026-015");
        voisins.limiterA(Set.of(gatineau));

        // Act
        Optional<EclosionDetailVue> fiche = fiche().traiter(new LireEclosionRequete(locataire, id.valeur()));

        // Assert
        assertThat(fiche).isEmpty();
    }

    @Test
    void doitListerLeRegistreDansLaPorteeDeLecture() {
        // Arrange
        voisins.limiterA(Set.of(hull));
        AtomicReference<EclosionLecture.FiltreEclosions> recu = new AtomicReference<>();
        EclosionLecture lecture = (tenant, filtre, pagination) -> {
            recu.set(filtre);
            return new Page<>(List.of(), pagination.page(), pagination.taille(), 0);
        };

        // Act
        new ListerEclosionsGestionnaire(lecture, voisins).traiter(new ListerEclosionsRequete(locataire, true, new Pagination(1, 20)));

        // Assert
        assertThat(recu.get().visibles()).contains(Set.of(new InstallationRef(hull)));
        assertThat(recu.get().estOuverte()).isTrue();
    }

    @Test
    void doitPublierLesParametresEtLesRegles() {
        // Arrange
        new DefinirReglesSignalGestionnaire(memoire, valeurs).traiter(new DefinirReglesSignalCommande(locataire,
                List.of(regle(gastro, 3, 2))));

        // Act
        ParametresEclosionVue vue = new LireParametresEclosionGestionnaire(memoire, catalogues, valeurs)
                .traiter(new LireParametresEclosionRequete(locataire));

        // Assert
        assertThat(vue.valeurs().programmes()).hasSize(1);
        assertThat(vue.valeurs().categories()).hasSize(1);
        assertThat(vue.regles()).singleElement().extracting(ParametresEclosionVue.Regle::programmeId).isEqualTo(gastro);
        assertThat(vue.designes().programmes()).contains(programmes);
        assertThat(vue.catalogues()).hasSize(4);
    }

    private EclosionId ouvrir(String numero) {
        return ouverture.traiter(new OuvrirEclosionCommande(locataire, new SaisieEclosionVue(Optional.of(numero), Optional.of(courteDuree),
                Optional.of(norovirus), Optional.of(LocalDate.parse("2026-03-01"))), new SaisiePerimetreVue(Set.of(hull),
                Set.of(isolement)), CONSEILLERE));
    }

    private void rattacher(EclosionId eclosion, UUID cas, String justification) {
        rattachement.traiter(new RattacherCasCommande(locataire, eclosion.valeur(), new SaisieRattachementVue(Optional.of(cas),
                Optional.of(justification)), CONSEILLERE));
    }

    private void cloturer(EclosionId eclosion, LocalDate fin) {
        cloture.traiter(new CloturerEclosionCommande(locataire, eclosion.valeur(), Optional.of(fin), CONSEILLERE));
    }

    private ListerSignauxGestionnaire signaux() {
        return new ListerSignauxGestionnaire(memoire, memoire, observation, voisins);
    }

    private LireEclosionGestionnaire fiche() {
        return new LireEclosionGestionnaire(memoire, observation, voisins);
    }

    private static RegleSignalVue regle(UUID programme, int seuil, int fenetre) {
        return new RegleSignalVue(Optional.of(programme), Optional.of(seuil), Optional.of(fenetre));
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
