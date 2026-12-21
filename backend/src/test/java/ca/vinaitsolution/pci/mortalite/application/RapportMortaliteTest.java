package ca.vinaitsolution.pci.mortalite.application;

import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur.StatutPorteurAdaptateur;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.critere.CriteresMortalite;
import ca.vinaitsolution.pci.mortalite.application.requete.RapporterMortaliteRequete;
import ca.vinaitsolution.pci.mortalite.application.requete.gestionnaire.RapporterMortaliteGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.vue.LigneMortaliteVue;
import ca.vinaitsolution.pci.mortalite.application.vue.RapportMortaliteVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.DecesId;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.doublure.DecesMemoire;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.surveillance.domaine.entite.Cas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ConstatCas;
import ca.vinaitsolution.pci.surveillance.doublure.DiagnosticsPatientsMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceFabrique;
import ca.vinaitsolution.pci.surveillance.doublure.SurveillanceMemoire;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Rapport de mortalité (ST-22 : CA-2 à CA-5, règles 3 et 4 ; H-5, H-6). */
class RapportMortaliteTest {

    private static final LocalDate DEBUT = LocalDate.parse("2026-10-01");
    private static final LocalDate FIN = LocalDate.parse("2026-10-31");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final DecesMemoire deces = new DecesMemoire();
    private final SurveillanceMemoire surveillance = new SurveillanceMemoire();
    private final AlerteMemoire alertes = new AlerteMemoire();
    private final VoisinsCasFixes portee = new VoisinsCasFixes();
    private final RapporterMortaliteGestionnaire rapport = new RapporterMortaliteGestionnaire(deces,
            new DiagnosticsPatientsMemoire(surveillance), new StatutPorteurAdaptateur(alertes), portee);
    private final UUID hull = UUID.randomUUID();

    @Test
    void doitMontrerCauseStatutDePorteurEtDiagnosticDUnDecesAssocie() {
        // Arrange
        UUID patient = UUID.randomUUID();
        deces.ajouter(MortaliteFabrique.deces(locataire, patient, hull, LocalDate.parse("2026-10-20")));
        Cas nosocomial = cas(patient, LocalDate.parse("2026-10-05"), AcquisitionCas.NOSOCOMIALE);
        Portage portage = AlerteFabrique.portage(locataire, new ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef(patient));
        alertes.ajouter(portage);

        // Act
        RapportMortaliteVue vue = rapport.traiter(requete(Optional.empty(), DEBUT, FIN)).orElseThrow();

        // Assert
        assertThat(vue.totaux()).isEqualTo(new RapportMortaliteVue.Totaux(1, 1, 1));
        LigneMortaliteVue ligne = vue.lignes().elements().getFirst();
        assertThat(ligne.deces().constat().cause()).contains("Choc septique");
        assertThat(ligne.portages()).containsExactly(new LigneMortaliteVue.Portage(AlerteFabrique.EPC.valeur(), AlerteFabrique.DEBUT));
        assertThat(ligne.diagnostics()).containsExactly(new LigneMortaliteVue.Diagnostic(nosocomial.id().valeur(),
                SurveillanceFabrique.PROGRAMME.valeur(), LocalDate.parse("2026-10-05"), true));
        assertThat(ligne.estAssocie()).isTrue();
    }

    @Test
    void doitIgnorerUnCasDebuteTrenteEtUnJoursAvantLeDeces() {
        // Arrange
        UUID patient = UUID.randomUUID();
        deces.ajouter(declare(patient, hull, LocalDate.parse("2026-10-31"), Imputabilite.NON_LIEE));
        cas(patient, LocalDate.parse("2026-09-30"), AcquisitionCas.NOSOCOMIALE);
        cas(patient, LocalDate.parse("2026-10-10"), AcquisitionCas.COMMUNAUTAIRE);

        // Act
        RapportMortaliteVue vue = rapport.traiter(requete(Optional.empty(), DEBUT, FIN)).orElseThrow();

        // Assert
        assertThat(vue.totaux()).isEqualTo(new RapportMortaliteVue.Totaux(1, 0, 0));
        assertThat(vue.lignes().elements().getFirst().diagnostics()).extracting(LigneMortaliteVue.Diagnostic::debut)
                .containsExactly(LocalDate.parse("2026-10-10"));
        assertThat(vue.lignes().elements().getFirst().portages()).isEmpty();
    }

    @Test
    void doitFiltrerParInstallationEtCompterTouteLaPeriodeAuDelaDeLaPage() {
        // Arrange
        UUID gatineau = UUID.randomUUID();
        IntStream.rangeClosed(1, 21).forEach(jour -> deces.ajouter(declare(UUID.randomUUID(), hull, DEBUT.plusDays(jour),
                Imputabilite.ATTRIBUABLE)));
        deces.ajouter(declare(UUID.randomUUID(), gatineau, DEBUT, Imputabilite.ATTRIBUABLE));

        // Act
        RapportMortaliteVue vue = rapport.traiter(requete(Optional.of(hull), DEBUT, FIN)).orElseThrow();

        // Assert
        assertThat(vue.totaux()).isEqualTo(new RapportMortaliteVue.Totaux(21, 0, 21));
        assertThat(vue.lignes().elements()).hasSize(Pagination.TAILLE_PAR_DEFAUT);
        assertThat(vue.lignes().elements().getFirst().deces().constat().date()).isEqualTo(DEBUT.plusDays(21));
        assertThat(rapport.traiter(requete(Optional.empty(), DEBUT, FIN)).orElseThrow().totaux().deces()).isEqualTo(22);
    }

    @Test
    void doitLimiterLeRapportALaPorteeDeLUtilisateur() {
        // Arrange
        UUID gatineau = UUID.randomUUID();
        deces.ajouter(declare(UUID.randomUUID(), hull, DEBUT, Imputabilite.ATTRIBUABLE));
        deces.ajouter(declare(UUID.randomUUID(), gatineau, DEBUT, Imputabilite.ATTRIBUABLE));
        portee.limiterA(Set.of(hull));

        // Act
        Optional<RapportMortaliteVue> horsPortee = rapport.traiter(requete(Optional.of(gatineau), DEBUT, FIN));

        // Assert
        assertThat(horsPortee).isEmpty();
        assertThat(rapport.traiter(requete(Optional.empty(), DEBUT, FIN)).orElseThrow().totaux().deces()).isEqualTo(1);
        assertThat(rapport.traiter(requete(Optional.of(hull), DEBUT, FIN)).orElseThrow().totaux().deces()).isEqualTo(1);
    }

    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {
            "2026-10-31, 2026-10-01, fin, mortalite.rapport.periode-invalide",
            "2026-10-01, 2027-10-02, fin, mortalite.rapport.periode-trop-longue",
            "-, 2026-10-31, debut, mortalite.rapport.debut-requis",
            "2026-10-01, -, fin, mortalite.rapport.fin-requise"})
    void doitRefuserUnePeriodeIncompleteInverseeOuTropLongue(LocalDate debut, LocalDate fin, String champ, String code) {
        // Arrange
        RapporterMortaliteRequete requete = new RapporterMortaliteRequete(locataire, new CriteresMortalite(Optional.ofNullable(debut),
                Optional.ofNullable(fin), Optional.empty(), new Pagination(1, Pagination.TAILLE_PAR_DEFAUT)));

        // Act & Assert
        assertThatThrownBy(() -> rapport.traiter(requete)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp(champ, code)));
    }

    @Test
    void doitAccepterUnePeriodeDe366Jours() {
        // Act
        Optional<RapportMortaliteVue> annee = rapport.traiter(requete(Optional.empty(), DEBUT, DEBUT.plusDays(365)));

        // Assert
        assertThat(annee).isPresent();
    }

    @Test
    void doitAccepterUnePeriodeDeCinqMilleDeces() {
        // Arrange
        IntStream.rangeClosed(1, RapporterMortaliteGestionnaire.DECES_MAXIMAUX).forEach(rang -> deces.ajouter(declare(UUID.randomUUID(),
                hull, DEBUT, Imputabilite.INDETERMINEE)));
        RapporterMortaliteRequete octobre = requete(Optional.empty(), DEBUT, FIN);

        // Act
        Optional<RapportMortaliteVue> vue = rapport.traiter(octobre);

        // Assert
        assertThat(vue).isPresent();
    }

    @Test
    void doitRefuserUnePeriodeDePlusDeCinqMilleDeces() {
        // Arrange
        IntStream.rangeClosed(0, RapporterMortaliteGestionnaire.DECES_MAXIMAUX).forEach(rang -> deces.ajouter(declare(UUID.randomUUID(),
                hull, DEBUT, Imputabilite.INDETERMINEE)));
        RapporterMortaliteRequete octobre = requete(Optional.empty(), DEBUT, FIN);

        // Act & Assert
        assertThatThrownBy(() -> rapport.traiter(octobre)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("fin", "mortalite.rapport.trop-de-deces")));
    }

    private RapporterMortaliteRequete requete(Optional<UUID> installation, LocalDate debut, LocalDate fin) {
        return new RapporterMortaliteRequete(locataire, new CriteresMortalite(Optional.of(debut), Optional.of(fin), installation,
                new Pagination(1, Pagination.TAILLE_PAR_DEFAUT)));
    }

    private Deces declare(UUID patient, UUID installation, LocalDate date, Imputabilite imputabilite) {
        return Deces.declarer(new Deces.Identite(new DecesId(UUID.randomUUID()), locataire, new PatientRef(patient)),
                new Deces.Constat(new InstallationRef(installation), date, Optional.of(MortaliteFabrique.CAUSE), imputabilite), MortaliteFabrique.CONSEILLERE);
    }

    private Cas cas(UUID patient, LocalDate debut, AcquisitionCas acquisition) {
        Cas declare = Cas.declarer(new Cas.Identite(new CasId(UUID.randomUUID()), locataire,
                        new ca.vinaitsolution.pci.surveillance.domaine.valeur.PatientRef(patient)),
                new ConstatCas(SurveillanceFabrique.PROGRAMME, Optional.empty(), debut, acquisition), SurveillanceFabrique.AUTEURE,
                SurveillanceFabrique.SIGNALE_LE);
        surveillance.ajouter(declare);
        return declare;
    }
}
