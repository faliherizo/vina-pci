package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.commande.ExporterCasCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerCourbeRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.ExporterResultatRequete;
import ca.vinaitsolution.pci.analytique.application.vue.CourbeVue;
import ca.vinaitsolution.pci.analytique.application.vue.DemandeExportCasVue;
import ca.vinaitsolution.pci.analytique.application.vue.FichierExportVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.TableauExportVue;
import ca.vinaitsolution.pci.analytique.domaine.evenement.ExportNominatifProduit;
import ca.vinaitsolution.pci.analytique.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Courbe épidémique (CA-4), export de la liste des cas (CA-2, CA-3) et d'un résultat (EF-009), dans la portée (ST-08). */
class ExportsAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-14"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final UUID gatineau = UUID.randomUUID();
    private final UUID patient = UUID.randomUUID();

    @Test
    void doitConstruireLaCourbeHebdomadaireEtLaVentilationParInstallation() {
        // Arrange
        cas(LocalDate.parse("2026-03-01"), Optional.of(montage.hull), patient);
        cas(LocalDate.parse("2026-03-09"), Optional.of(gatineau), patient);
        cas(LocalDate.parse("2026-03-10"), Optional.of(gatineau), patient);

        // Act
        Optional<CourbeVue> courbe = montage.courbe().traiter(courbe(Optional.empty(), Optional.of("SEMAINE")));

        // Assert
        assertThat(courbe).get().satisfies(vue -> {
            assertThat(vue.granularite()).isEqualTo("SEMAINE");
            assertThat(vue.points()).containsExactly(new CourbeVue.Point(LocalDate.parse("2026-03-01"), 1),
                    new CourbeVue.Point(LocalDate.parse("2026-03-08"), 2));
            assertThat(vue.ventilation()).containsExactlyInAnyOrder(new CourbeVue.Ventilation(montage.hull, 1),
                    new CourbeVue.Ventilation(gatineau, 2));
            assertThat(vue.programmeId()).isEqualTo(montage.programme);
        });
    }

    @Test
    void doitTracerUneCourbeQuotidienneDUneInstallationParDefaut() {
        // Arrange
        cas(LocalDate.parse("2026-03-01"), Optional.of(montage.hull), patient);
        cas(LocalDate.parse("2026-03-01"), Optional.of(gatineau), patient);

        // Act
        Optional<CourbeVue> courbe = montage.courbe().traiter(courbe(Optional.of(montage.hull), Optional.empty()));

        // Assert
        assertThat(courbe).get().satisfies(vue -> {
            assertThat(vue.granularite()).isEqualTo("JOUR");
            assertThat(vue.points()).hasSize(14).first().isEqualTo(new CourbeVue.Point(LocalDate.parse("2026-03-01"), 1));
            assertThat(vue.ventilation()).containsExactly(new CourbeVue.Ventilation(montage.hull, 1));
        });
    }

    @Test
    void doitRendreUneCourbeNulleSansLectureQuandLaPorteeEstVide() {
        // Arrange
        montage.portee.lecture(Set.of());
        cas(LocalDate.parse("2026-03-01"), Optional.of(montage.hull), patient);

        // Act
        Optional<CourbeVue> courbe = montage.courbe().traiter(courbe(Optional.empty(), Optional.empty()));

        // Assert
        assertThat(courbe).get().satisfies(vue -> {
            assertThat(vue.points()).extracting(CourbeVue.Point::cas).containsOnly(0L);
            assertThat(vue.ventilation()).isEmpty();
        });
        assertThat(montage.voisins.filtres()).isEmpty();
    }

    @Test
    void doitExigerLeProgrammeEtUneGranulariteConnue() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.courbe().traiter(new CalculerCourbeRequete(locataire,
                        Optional.empty(), Optional.empty(), DEBUT, FIN, Optional.empty())))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("programmeId", "analytique.courbe.programme-requis"));
    }

    @Test
    void doitRefuserUneGranulariteInconnue() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.courbe().traiter(courbe(Optional.empty(),
                        Optional.of("MOIS"))))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("granularite", "analytique.courbe.granularite-inconnue"));
    }

    @Test
    void doitExporterLaListeDesCasDeIdentifieeParDefaut() {
        // Arrange
        UUID etatInconnu = UUID.randomUUID();
        UUID lieuInconnu = UUID.randomUUID();
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.of(montage.confirme));
        cas(LocalDate.parse("2026-03-03"), Optional.of(lieuInconnu), patient, Optional.of(etatInconnu));
        cas(LocalDate.parse("2026-03-04"), Optional.empty(), UUID.randomUUID(), Optional.empty());

        // Act
        FichierExportVue fichier = montage.exportCas().traiter(exporter(Optional.empty(), false, Optional.empty()));

        // Assert
        assertThat(fichier.nom()).isEqualTo("cas-2026-03-01_2026-03-14");
        assertThat(fichier.format()).isEqualTo(FormatFichier.CSV);
        assertThat(montage.csv.tableaux()).singleElement().satisfies(tableau -> {
            assertThat(tableau.titre()).isEqualTo("analytique.export.titre.cas");
            assertThat(tableau.entetes()).last().isEqualTo("analytique.export.colonne.patient");
            assertThat(tableau.lignes()).hasSize(3);
            assertThat(tableau.lignes().get(0).subList(0, 3)).containsExactly("2026-03-02", "I", "V");
            assertThat(tableau.lignes().get(1).subList(1, 3)).containsExactly(lieuInconnu.toString(), etatInconnu.toString());
            assertThat(tableau.lignes().get(2).subList(1, 3)).containsExactly("", "");
            assertThat(tableau.lignes().get(0).get(3)).matches("P-[0-9A-F]{8}").isEqualTo(tableau.lignes().get(1).get(3));
            assertThat(tableau.lignes().toString()).doesNotContain(patient.toString());
        });
        assertThat(montage.voisins.evenements()).isEmpty();
    }

    @Test
    void doitExporterNominativementAvecPermissionEtMotifApresConsignation() {
        // Arrange
        UUID inconnu = UUID.randomUUID();
        montage.voisins.identite(new IdentiteVue(patient, "Tremblay", "Lucie", LocalDate.parse("1950-04-02")));
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.of(montage.confirme));
        cas(LocalDate.parse("2026-03-03"), Optional.of(montage.hull), inconnu, Optional.empty());

        // Act
        montage.exportCas().traiter(exporter(Optional.of(montage.hull), true, Optional.of("  Enquête d'éclosion  ")));

        // Assert
        assertThat(montage.voisins.evenements()).singleElement().isInstanceOfSatisfying(ExportNominatifProduit.class, evenement -> {
            assertThat(evenement.patients()).containsExactlyInAnyOrder(patient, inconnu);
            assertThat(evenement.motif()).isEqualTo("Enquête d'éclosion");
            assertThat(evenement.acteur()).isEqualTo("conseillere-1");
            assertThat(evenement.locataire()).isEqualTo(locataire);
        });
        assertThat(montage.csv.tableaux()).singleElement().satisfies(tableau -> {
            assertThat(tableau.entetes()).contains("analytique.export.colonne.nom").doesNotContain("analytique.export.colonne.patient");
            assertThat(tableau.lignes().get(0).subList(3, 6)).containsExactly("Tremblay", "Lucie", "1950-04-02");
            assertThat(tableau.lignes().get(1).subList(3, 6)).containsExactly("", "", "");
        });
    }

    @Test
    void doitExporterDeIdentifieSansPermissionNominative() {
        // Arrange
        montage.portee.nominatif(Set.of(gatineau));
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.empty());

        // Act
        montage.exportCas().traiter(exporter(Optional.of(montage.hull), true, Optional.empty()));

        // Assert
        assertThat(montage.voisins.evenements()).isEmpty();
        assertThat(montage.csv.tableaux()).singleElement().extracting(TableauExportVue::entetes).asInstanceOf(InstanceOfAssertFactories.LIST)
                .contains("analytique.export.colonne.patient");
    }

    @Test
    void doitRefuserLeNominatifSurToutLeTenantQuandLaPermissionEstLimitee() {
        // Arrange
        montage.portee.nominatif(Set.of(montage.hull));

        // Act
        montage.exportCas().traiter(exporter(Optional.empty(), true, Optional.of("Enquête")));

        // Assert
        assertThat(montage.voisins.evenements()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void doitExigerUnMotifPourLExportNominatif(String motif) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.exportCas().traiter(exporter(Optional.of(montage.hull),
                        true, Optional.of(motif))))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("motif", "analytique.export.motif-requis"));
    }

    @Test
    void doitAccepterUnMotifDeCinqCentsCaracteres() {
        // Arrange
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.empty());

        // Act
        montage.exportCas().traiter(exporter(Optional.of(montage.hull), true, Optional.of("m".repeat(500))));

        // Assert
        assertThat(montage.voisins.evenements()).singleElement().isInstanceOfSatisfying(ExportNominatifProduit.class,
                evenement -> assertThat(evenement.motif()).hasSize(500));
    }

    @Test
    void doitRefuserUnMotifDePlusDeCinqCentsCaracteres() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.exportCas().traiter(exporter(Optional.of(montage.hull),
                true, Optional.of("m".repeat(501)))));
    }

    @Test
    void doitExporterUneListeVideSansLectureQuandLaPorteeEstVide() {
        // Arrange
        montage.portee.lecture(Set.of());
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.empty());

        // Act
        montage.exportCas().traiter(exporter(Optional.empty(), false, Optional.empty()));

        // Assert
        assertThat(montage.csv.tableaux()).singleElement().extracting(TableauExportVue::lignes).asInstanceOf(InstanceOfAssertFactories.LIST)
                .isEmpty();
        assertThat(montage.voisins.filtres()).isEmpty();
    }

    @Test
    void doitExigerLeProgrammeEtUnFormatConnuPourExporterLesCas() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.exportCas().traiter(new ExporterCasCommande(locataire,
                        new DemandeExportCasVue(Optional.empty(), Optional.empty(), DEBUT, FIN, Optional.of("csv"), false, Optional.empty()),
                        CONSEILLERE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("programmeId", "analytique.export.programme-requis"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"pdf", "docx"})
    void doitRefuserUnFormatInconnuOuNonEnregistre(String format) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> montage.exportCas().traiter(new ExporterCasCommande(locataire,
                        new DemandeExportCasVue(Optional.of(montage.programme), Optional.empty(), DEBUT, FIN, Optional.of(format), false,
                                Optional.empty()), CONSEILLERE)))
                .extracting(ValidationEchouee::erreurs).asInstanceOf(InstanceOfAssertFactories.LIST)
                .containsExactly(new ErreurChamp("format", "analytique.export.format-inconnu"));
    }

    @Test
    void doitCacherLExportDUneInstallationHorsDeLaPortee() {
        // Arrange
        montage.portee.lecture(Set.of(gatineau));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class).isThrownBy(() -> montage.exportCas().traiter(exporter(
                Optional.of(montage.hull), false, Optional.empty())));
    }

    @Test
    void doitExporterLeResultatDUnIndicateurAvecSaDefinition() {
        // Arrange
        IndicateurId id = creer();
        montage.voisins.denominateurs(220, montage.ventilateur.toString(), 0);
        cas(LocalDate.parse("2026-03-02"), Optional.of(montage.hull), patient, Optional.of(montage.confirme));

        // Act
        Optional<FichierExportVue> fichier = montage.exportResultat().traiter(new ExporterResultatRequete(resultat(id.valeur(),
                montage.hull), Optional.of("CSV")));

        // Assert
        assertThat(fichier).get().extracting(FichierExportVue::nom).isEqualTo("indicateur-sarm-1000-2026-03-01_2026-03-14");
        assertThat(montage.csv.tableaux()).singleElement().satisfies(tableau -> {
            assertThat(tableau.titre()).isEqualTo("analytique.export.titre.indicateur");
            assertThat(tableau.lignes()).containsExactly(List.of("sarm-1000 — Taux SARM", "1", "I", "2026-03-01", "2026-03-14", "1", "220",
                    "1000", "4.55"));
        });
    }

    @Test
    void doitExporterUnResultatNonCalculableDUneInstallationSansCode() {
        // Arrange
        IndicateurId id = creer();
        montage.installations.installation(gatineau, true);

        // Act
        montage.exportResultat().traiter(new ExporterResultatRequete(resultat(id.valeur(), UUID.randomUUID()), Optional.of("csv")));

        // Assert
        assertThat(montage.csv.tableaux()).singleElement().satisfies(tableau -> {
            assertThat(tableau.lignes().get(0).get(2)).matches("[0-9a-f-]{36}");
            assertThat(tableau.lignes().get(0).get(8)).isEmpty();
        });
    }

    @Test
    void doitRendreVideLExportDUnIndicateurInconnu() {
        // Act
        Optional<FichierExportVue> fichier = montage.exportResultat().traiter(new ExporterResultatRequete(resultat(UUID.randomUUID(),
                montage.hull), Optional.of("xlsx")));

        // Assert
        assertThat(fichier).isEmpty();
    }

    @Test
    void doitComparerLesFichiersParContenuSansLeDivulguer() {
        // Arrange
        byte[] contenu = "a;b".getBytes(StandardCharsets.UTF_8);
        FichierExportVue fichier = new FichierExportVue("cas", FormatFichier.CSV, contenu);

        // Act
        contenu[0] = 'z';

        // Assert
        assertThat(fichier).isEqualTo(new FichierExportVue("cas", FormatFichier.CSV, "a;b".getBytes(StandardCharsets.UTF_8)))
                .hasSameHashCodeAs(new FichierExportVue("cas", FormatFichier.CSV, "a;b".getBytes(StandardCharsets.UTF_8)))
                .isNotEqualTo(new FichierExportVue("cas", FormatFichier.XLSX, "a;b".getBytes(StandardCharsets.UTF_8)))
                .isNotEqualTo(new FichierExportVue("autre", FormatFichier.CSV, "a;b".getBytes(StandardCharsets.UTF_8)))
                .doesNotHaveSameHashCodeAs(new FichierExportVue("autre", FormatFichier.CSV, "a;b".getBytes(StandardCharsets.UTF_8)))
                .isNotEqualTo(new FichierExportVue("cas", FormatFichier.CSV, new byte[0])).isNotEqualTo("cas");
        assertThat(fichier.toString()).isEqualTo("FichierExportVue[cas, CSV, 3 octets]");
        assertThat(fichier.contenu()).isNotSameAs(fichier.contenu());
    }

    private IndicateurId creer() {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire, new SaisieIndicateurVue(
                Optional.of("sarm-1000"), Map.of("fr-CA", "Taux SARM"), montage.formule()), CONSEILLERE));
    }

    private CalculerIndicateurRequete resultat(UUID indicateur, UUID installation) {
        return new CalculerIndicateurRequete(locataire, indicateur, Optional.of(installation), DEBUT, FIN);
    }

    private CalculerCourbeRequete courbe(Optional<UUID> installation, Optional<String> granularite) {
        return new CalculerCourbeRequete(locataire, Optional.of(montage.programme), installation, DEBUT, FIN, granularite);
    }

    private ExporterCasCommande exporter(Optional<UUID> installation, boolean estNominatif, Optional<String> motif) {
        return new ExporterCasCommande(locataire, new DemandeExportCasVue(Optional.of(montage.programme), installation, DEBUT, FIN,
                Optional.of("csv"), estNominatif, motif), CONSEILLERE);
    }

    private void cas(LocalDate debut, Optional<UUID> installation, UUID personne) {
        cas(debut, installation, personne, Optional.empty());
    }

    private void cas(LocalDate debut, Optional<UUID> installation, UUID personne, Optional<UUID> etat) {
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), personne, installation, debut, etat));
    }
}
