package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.DefinirTranchesAgeCommande;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.DefinirTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.requete.LireTranchesAgeRequete;
import ca.vinaitsolution.pci.analytique.application.requete.gestionnaire.LireTranchesAgeGestionnaire;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.TranchesAgeVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.analytique.domaine.valeur.TranchesAge;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Taux ventilés par unité de soins, par clientèle de l'unité et par tranche d'âge (ST-36 b, C-68, Q-76). Hull : urgence (sans
 * clientèle), pédiatrie (clientèle Pédiatrie), néonatologie (clientèle hors catalogue) ; un séjour passe de l'urgence à la pédiatrie.
 */
class VentilationAxesSejourAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final ClienteleVue pediatrie = new ClienteleVue(UUID.randomUUID(), "PED", Map.of("fr-CA", "Pédiatrie", "en-CA", "Pediatrics"),
            true);
    private final UUID urgence = montage.missions.unite(montage.hull, "URG", Optional.empty());
    private final UUID unitePediatrie = montage.missions.unite(montage.hull, "PED", Optional.of(pediatrie.id()));
    private final UUID neonatologie = montage.missions.unite(montage.hull, "NEO", Optional.of(UUID.randomUUID()));

    VentilationAxesSejourAnalytiqueTest() {
        montage.missions.installation(montage.hull, Optional.empty());
        montage.clienteles.clientele(locataire, pediatrie);
    }

    /**
     * Séjour 1 : urgence du 1er au 5 mars, pédiatrie jusqu'au 11 (4 + 6 jours) ; séjour 2 : pédiatrie dès le 10 (22 jours) ; séjour 3 :
     * néonatologie dès le 20 (12 jours). Cas : 2 mars (urgence), 6 mars (pédiatrie), 15 mars (pédiatrie), 25 mars (néonatologie), et
     * un cas sans séjour.
     */
    private void hospitalisations() {
        Sejour premier = sejour(urgence, "2026-03-01T08:00");
        premier.transferer(new UniteRef(unitePediatrie), LocalDateTime.parse("2026-03-05T10:00"));
        premier.sortir(LocalDateTime.parse("2026-03-11T10:00"));
        montage.sejoursParcours.mettreAJour(premier);
        Sejour second = sejour(unitePediatrie, "2026-03-10T08:00");
        Sejour troisieme = sejour(neonatologie, "2026-03-20T08:00");
        casAuSejour(LocalDate.parse("2026-03-02"), premier);
        casAuSejour(LocalDate.parse("2026-03-06"), premier);
        casAuSejour(LocalDate.parse("2026-03-15"), second);
        casAuSejour(LocalDate.parse("2026-03-25"), troisieme);
        cas(LocalDate.parse("2026-03-26"));
    }

    @Test
    void doitVentilerParUniteSelonLUniteOccupeeAuJourDuCas() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        hospitalisations();

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "UNITE"));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("UNITE");
            assertThat(vue.nonAttribues()).isEqualTo(1);
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().code(), ligne -> ligne.calcul().numerateur(),
                    ligne -> ligne.calcul().denominateur()).containsExactlyInAnyOrder(tuple("URG", 1L, 4L), tuple("PED", 2L, 28L),
                    tuple("NEO", 1L, 12L));
            assertThat(vue.lignes()).filteredOn(ligne -> ligne.valeur().code().equals("PED")).singleElement()
                    .satisfies(ligne -> {
                        assertThat(ligne.valeur().cle()).isEqualTo(unitePediatrie.toString());
                        assertThat(ligne.valeur().nom()).contains("Unité PED");
                        assertThat(ligne.calcul().valeur()).contains(new BigDecimal("71.43"));
                    });
            assertThat(vue.global().calcul().numerateur()).isEqualTo(5);
        });
    }

    @Test
    void doitNommerParSonIdentifiantUneUniteInconnueDeLInstallation() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        UUID autreInstallation = UUID.randomUUID();
        montage.missions.installation(autreInstallation, Optional.empty());
        UUID ailleurs = montage.missions.unite(autreInstallation, "EXT", Optional.empty());
        casAuSejour(LocalDate.parse("2026-03-02"), sejour(ailleurs, "2026-03-01T08:00"));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "UNITE"));

        // Assert
        assertThat(resultat).get().extracting(vue -> vue.lignes().getFirst().valeur()).satisfies(valeur -> {
            assertThat(valeur.code()).isEqualTo(ailleurs.toString());
            assertThat(valeur.nom()).isEmpty();
        });
    }

    @Test
    void doitVentilerParClienteleEnPoolantSesUnites() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        hospitalisations();
        montage.missions.unite(montage.hull, "PED-2", Optional.of(pediatrie.id()));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "CLIENTELE"));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("CLIENTELE");
            assertThat(vue.lignes()).singleElement().satisfies(ligne -> {
                assertThat(ligne.valeur().cle()).isEqualTo(pediatrie.id().toString());
                assertThat(ligne.valeur().code()).isEqualTo("PED");
                assertThat(ligne.valeur().libelles()).containsEntry("en-CA", "Pediatrics");
                assertThat(ligne.calcul()).isEqualTo(new ResultatIndicateurVue.Calcul(2, 28, Optional.of(new BigDecimal("71.43"))));
            });
            assertThat(vue.nonAttribues()).isEqualTo(3);
            assertThat(vue.global().calcul().numerateur()).isEqualTo(5);
        });
    }

    @Test
    void doitRegrouperLesAgesDansLesTranchesDuTenant() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        montage.tranches.enregistrer(locataire, new TranchesAge(List.of(1, 18, 65)));
        casAgeAuSejour(LocalDate.parse("2026-03-02"), 4, 2);
        casAgeAuSejour(LocalDate.parse("2026-03-03"), 17, 1);
        casAgeAuSejour(LocalDate.parse("2026-03-04"), 70, 1);
        casAgeAuSejour(LocalDate.parse("2026-03-05"), 0, 1);
        montage.sejours.presence(AxeSejourVue.AGE, age(4), 100);
        montage.sejours.presence(AxeSejourVue.AGE, age(17), 100);
        montage.sejours.presence(AxeSejourVue.AGE, age(70), 400);
        montage.sejours.presence(AxeSejourVue.AGE, age(0), 50);
        cas(LocalDate.parse("2026-03-06"));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "TRANCHE_AGE"));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("TRANCHE_AGE");
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().code()).containsExactly("1-17", "65+");
            assertThat(vue.lignes()).extracting(LigneVentileeVue::calcul).containsExactly(
                    new ResultatIndicateurVue.Calcul(3, 200, Optional.of(new BigDecimal("15.00"))),
                    new ResultatIndicateurVue.Calcul(1, 400, Optional.of(new BigDecimal("2.50"))));
            assertThat(vue.nonAttribues()).isEqualTo(2);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"UNITE", "CLIENTELE", "SPECIALITE"})
    void doitVentilerJusquALaBorneExacteDesSejours(String axe) {
        // Arrange
        IndicateurId id = creer(montage.formule());
        casSurAutantDeSejours(VentilationSejours.SEJOURS_MAXIMAUX);

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, axe));

        // Assert
        assertThat(resultat).get().extracting(ResultatVentileVue::nonAttribues).isEqualTo((long) VentilationSejours.SEJOURS_MAXIMAUX);
    }

    @Test
    void doitRefuserPlusDeSejoursQueLaBorneDeLaVentilation() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        casSurAutantDeSejours(VentilationSejours.SEJOURS_MAXIMAUX + 1);

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "UNITE")))
                .withMessage("analytique.ventilation.trop-de-sejours");
    }

    @Test
    void doitRefuserLaVentilationParTrancheAgeSansTranchesDefinies() {
        // Arrange
        IndicateurId id = creer(montage.formule());

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "TRANCHE_AGE")))
                .withMessage("analytique.ventilation.tranches-age-non-definies");
    }

    @Test
    void doitExigerLInstallationPourLesAxesDeSejour() {
        // Arrange
        IndicateurId id = creer(montage.formule());
        CalculerIndicateurVentileRequete sansInstallation = new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire,
                id.valeur(), Optional.empty(), DEBUT, FIN), Optional.of("UNITE"), Optional.empty());

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.ventilation().traiter(sansInstallation))
                .satisfies(erreur -> assertThat(erreur.erreurs()).containsExactly(
                        new ErreurChamp("installationId", "analytique.installation.requise")));
    }

    @Test
    void doitRefuserUnIndicateurRapporteAUneExposition() {
        // Arrange
        IndicateurId id = creer(new SaisieFormuleVue(Optional.of(montage.programme), Set.of(), Optional.of("EXPOSITION"),
                Optional.of(montage.ventilateur), Optional.of(1000)));

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "CLIENTELE")))
                .withMessage("analytique.ventilation.denominateur-non-ventilable");
    }

    @Test
    void doitRendreVideUnIndicateurInconnu() {
        // Arrange
        CalculerIndicateurVentileRequete inconnu = new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire,
                UUID.randomUUID(), Optional.of(montage.hull), DEBUT, FIN), Optional.of("UNITE"), Optional.empty());

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(inconnu);

        // Assert
        assertThat(resultat).isEmpty();
    }

    @Test
    void doitDefinirPuisRelireLesTranchesDuTenant() {
        // Arrange
        new DefinirTranchesAgeGestionnaire(montage.tranches).traiter(new DefinirTranchesAgeCommande(locataire, List.of(0, 18, 65)));

        // Act
        TranchesAgeVue lues = new LireTranchesAgeGestionnaire(montage.tranches).traiter(new LireTranchesAgeRequete(locataire));

        // Assert
        assertThat(lues.bornes()).containsExactly(0, 18, 65);
        assertThat(new LireTranchesAgeGestionnaire(montage.tranches).traiter(new LireTranchesAgeRequete(
                new LocataireId(UUID.randomUUID()))).bornes()).isEmpty();
    }

    private IndicateurId creer(SaisieFormuleVue formule) {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("taux-1000"), Map.of("fr-CA", "Taux"), formule), CONSEILLERE));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id, String axe) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(montage.hull),
                DEBUT, FIN), Optional.of(axe), Optional.empty());
    }

    private Sejour sejour(UUID unite, String admission) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire, new ContexteSejour(new PatientRef(UUID.randomUUID()),
                new InstallationRef(montage.hull), new NumeroVisite(UUID.randomUUID().toString().substring(0, 30))),
                new Mouvement(new UniteRef(unite), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        montage.sejoursParcours.ajouter(sejour);
        return sejour;
    }

    private UUID cas(LocalDate debut) {
        UUID cas = UUID.randomUUID();
        montage.voisins.cas(new CasListeVue(cas, UUID.randomUUID(), Optional.of(montage.hull), debut, Optional.of(montage.confirme)));
        return cas;
    }

    private void casAuSejour(LocalDate debut, Sejour sejour) {
        montage.voisins.sejourDuCas(cas(debut), sejour.id().valeur());
    }

    /** Un cas confirmé le 2 mars sur chacun de ces séjours, tous distincts. */
    private void casSurAutantDeSejours(int nombre) {
        java.util.stream.IntStream.range(0, nombre).forEach(rang -> montage.voisins.sejourDuCas(cas(LocalDate.parse("2026-03-02")),
                UUID.randomUUID()));
    }

    private static ValeurAxeVue age(int annees) {
        return new ValeurAxeVue("AGE|" + annees, String.valueOf(annees), Optional.empty(), Map.of());
    }

    /** Autant de cas confirmés qu'indiqué, au même séjour, admis à cet âge. */
    private void casAgeAuSejour(LocalDate debut, int annees, int nombre) {
        UUID sejour = UUID.randomUUID();
        montage.sejours.valeur(AxeSejourVue.AGE, sejour, age(annees));
        java.util.stream.IntStream.range(0, nombre).forEach(rang -> montage.voisins.sejourDuCas(cas(debut), sejour));
    }
}
