package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.critere.ChampTriSejour;
import ca.vinaitsolution.pci.parcours.application.critere.CriteresSejours;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.port.SejourLecture;
import ca.vinaitsolution.pci.parcours.application.vue.CliniqueVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourListeVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteClinique;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ProfilAdmission;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Liste des séjours d'une installation et séjour en cours d'un patient (ST-16 a, ST-17 ; ST-70 d), exécutés contre chaque moteur :
 * durée en jours entiers calculée par la base, filtre et tri sur la durée, absents rangés en dernier, pagination, tenant.
 */
public interface ListeSejoursContrat {

    LocalDateTime MAINTENANT = LocalDateTime.parse("2026-11-20T12:00");

    SejourRepository sejours();

    SejourLecture lecture();

    RepertoireSejours repertoire();

    /** Admission et sortie (absente pour un séjour en cours) au format ISO local. */
    record Dates(String admission, String sortie) {
    }

    @Test
    default void doitCalculerLaDureeEnJoursEntiersEtCourirJusquAMaintenantPourUnSejourEnCours() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        ajouter(locataire, installation, new Dates("2026-11-10T08:00", "2026-11-13T07:59"), null);
        ajouter(locataire, installation, new Dates("2026-11-15T12:00", null), null);

        // Act
        Page<SejourListeVue> page = lecture().sejours(locataire, criteres(installation, Optional.empty(), tri(ChampTriSejour.ADMISSION, false), 20));

        // Assert
        assertThat(page.elements()).extracting(SejourListeVue::dureeJours).containsExactly(2L, 5L);
        assertThat(page.elements()).extracting(SejourListeVue::sortiLe).containsExactly(Optional.of(LocalDateTime.parse("2026-11-13T07:59")),
                Optional.empty());
    }

    @Test
    default void doitFiltrerParDureeMinimaleEtTrierParDureeDecroissante() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        ajouter(locataire, installation, new Dates("2026-11-01T08:00", "2026-11-02T08:00"), null);
        ajouter(locataire, installation, new Dates("2026-11-01T08:00", "2026-11-05T08:00"), null);
        ajouter(locataire, installation, new Dates("2026-11-01T08:00", "2026-11-11T08:00"), null);

        // Act
        Page<SejourListeVue> page = lecture().sejours(locataire, criteres(installation, Optional.of(2), tri(ChampTriSejour.DUREE, true), 20));

        // Assert
        assertThat(page.elements()).extracting(SejourListeVue::dureeJours).containsExactly(10L, 4L);
        assertThat(page.total()).isEqualTo(2);
    }

    @Test
    default void doitRangerEnDernierLesSejoursSansSpecialiteDansLesDeuxSens() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        ajouter(locataire, installation, new Dates("2026-11-01T08:00", null), null);
        ajouter(locataire, installation, new Dates("2026-11-02T08:00", null), "MED");
        ajouter(locataire, installation, new Dates("2026-11-03T08:00", null), "CHIR");

        // Act
        Page<SejourListeVue> page = lecture().sejours(locataire, criteres(installation, Optional.empty(), tri(ChampTriSejour.SPECIALITE, true), 20));

        // Assert
        assertThat(page.elements()).extracting(vue -> vue.clinique().specialite().map(CliniqueVue.CodeVue::code).orElse("aucune"))
                .containsExactly("MED", "CHIR", "aucune");
    }

    @Test
    default void doitPaginerEnComptantTousLesSejoursDeLInstallationDuTenant() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        ajouter(locataire, installation, new Dates("2026-11-01T08:00", null), null);
        ajouter(locataire, installation, new Dates("2026-11-02T08:00", null), null);
        ajouter(locataire, installation, new Dates("2026-11-03T08:00", null), null);
        ajouter(locataire, nouvelleInstallation(), new Dates("2026-11-03T08:00", null), null);
        ajouter(nouveauTenant(), installation, new Dates("2026-11-03T08:00", null), null);

        // Act
        Page<SejourListeVue> page = lecture().sejours(locataire, criteres(installation, Optional.empty(), tri(ChampTriSejour.ADMISSION, true), 2));

        // Assert
        assertThat(page.elements()).extracting(SejourListeVue::admisLe)
                .containsExactly(LocalDateTime.parse("2026-11-03T08:00"), LocalDateTime.parse("2026-11-02T08:00"));
        assertThat(page.total()).isEqualTo(3);
    }

    @Test
    default void doitAppliquerChaqueFiltreDuMedecinDeLaDureeMaximaleEtDuProfil() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        Sejour retenu = sejourProfile(locataire, installation, new ProfilSejour("M1", "2026-11-05T08:00", "F", 40));
        sejourProfile(locataire, installation, new ProfilSejour("M2", "2026-11-05T08:00", "F", 40));
        sejourProfile(locataire, installation, new ProfilSejour("M1", "2026-11-11T08:00", "F", 40));
        sejourProfile(locataire, installation, new ProfilSejour("M1", "2026-11-05T08:00", "F", 20));
        sejourProfile(locataire, installation, new ProfilSejour("M1", "2026-11-05T08:00", "F", 70));
        sejourProfile(locataire, installation, new ProfilSejour("M1", "2026-11-05T08:00", "M", 40));
        CriteresSejours.Filtres filtres = new CriteresSejours.Filtres(Optional.empty(), Optional.of("M1"), Optional.empty(), Optional.of(5),
                new CriteresSejours.Profil(Optional.of("F"), Optional.of(30), Optional.of(60)));
        CriteresSejours criteres = new CriteresSejours(installation.valeur(), new CriteresSejours.Periode(LocalDate.parse("2026-11-01"),
                LocalDate.parse("2026-11-30")), filtres, tri(ChampTriSejour.ADMISSION, false), new Pagination(1, 20), MAINTENANT);

        // Act
        Page<SejourListeVue> page = lecture().sejours(locataire, criteres);

        // Assert
        assertThat(page.elements()).extracting(SejourListeVue::id).containsExactly(retenu.id().valeur());
    }

    @Test
    default void doitRetrouverUnSejourParSonNumeroDeVisiteOuSonIdentifiantDansLeSeulTenant() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        Sejour sejour = sejour(locataire, installation, new PatientRef(UUID.randomUUID()), new Dates("2026-11-01T08:00", null));
        sejours().ajouter(sejour);
        String numero = sejour.contexte().numero().valeur();
        String identifiant = sejour.id().valeur().toString();

        // Act
        Optional<SejourRefVue> parNumero = repertoire().parNumero(locataire, installation.valeur().toString(), numero);

        // Assert
        assertThat(parNumero).get().satisfies(vue -> {
            assertThat(vue.id()).isEqualTo(sejour.id().valeur());
            assertThat(vue.installationId()).isEqualTo(installation.valeur());
            assertThat(vue.admisLe()).isEqualTo(LocalDateTime.parse("2026-11-01T08:00"));
        });
        assertThat(repertoire().parId(locataire, identifiant)).get().extracting(SejourRefVue::id).isEqualTo(sejour.id().valeur());
        assertThat(repertoire().parId(nouveauTenant(), identifiant)).isEmpty();
        assertThat(repertoire().parNumero(nouveauTenant(), installation.valeur().toString(), numero)).isEmpty();
    }

    @Test
    default void doitTrouverLeSejourEnCoursLePlusRecentAuMomentDonne() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = nouvelleInstallation();
        PatientRef patient = new PatientRef(UUID.randomUUID());
        sejours().ajouter(sejour(locataire, installation, patient, new Dates("2026-11-01T08:00", "2026-11-03T08:00")));
        Sejour courant = sejour(locataire, installation, patient, new Dates("2026-11-10T08:00", null));
        sejours().ajouter(courant);

        // Act
        Optional<SejourRefVue> enCours = repertoire().enCoursLe(locataire, patient.valeur().toString(), LocalDateTime.parse("2026-11-12T00:00"));

        // Assert
        assertThat(enCours).get().extracting(SejourRefVue::id).isEqualTo(courant.id().valeur());
    }

    @Test
    default void doitNeTrouverAucunSejourEnCoursApresLaSortie() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        PatientRef patient = new PatientRef(UUID.randomUUID());
        sejours().ajouter(sejour(locataire, nouvelleInstallation(), patient, new Dates("2026-11-01T08:00", "2026-11-03T08:00")));

        // Act
        Optional<SejourRefVue> enCours = repertoire().enCoursLe(locataire, patient.valeur().toString(), LocalDateTime.parse("2026-11-03T08:00"));

        // Assert
        assertThat(enCours).isEmpty();
    }

    /** Séjour admis le 1er novembre, sorti à la date donnée, avec son médecin traitant, son sexe et son âge à l'admission. */
    record ProfilSejour(String medecin, String sortie, String sexe, int age) {
    }

    private Sejour sejourProfile(LocataireId locataire, InstallationRef installation, ProfilSejour profil) {
        Sejour sejour = sejour(locataire, installation, new PatientRef(UUID.randomUUID()), new Dates("2026-11-01T08:00", profil.sortie()));
        sejour.completerContexte(new ContexteClinique(Optional.of(new ContexteClinique.Medecin(new CodeSource("MED", profil.medecin()), "Dupont")),
                Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty()));
        sejour.fixerProfil(new ProfilAdmission(Optional.of(new CodeSource("SEXE", profil.sexe())), Optional.of(profil.age())));
        sejours().ajouter(sejour);
        return sejour;
    }

    private static LocataireId nouveauTenant() {
        return new LocataireId(UUID.randomUUID());
    }

    private static InstallationRef nouvelleInstallation() {
        return new InstallationRef(UUID.randomUUID());
    }

    private void ajouter(LocataireId locataire, InstallationRef installation, Dates dates, String specialite) {
        Sejour sejour = sejour(locataire, installation, new PatientRef(UUID.randomUUID()), dates);
        Optional.ofNullable(specialite).ifPresent(code -> sejour.completerContexte(new ContexteClinique(Optional.empty(),
                Optional.of(new CodeSource("SPEC", code)), Optional.empty(), Optional.empty(), Optional.empty())));
        sejours().ajouter(sejour);
    }

    private static Sejour sejour(LocataireId locataire, InstallationRef installation, PatientRef patient, Dates dates) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire,
                new ContexteSejour(patient, installation, new NumeroVisite("V-" + UUID.randomUUID().toString().substring(0, 8))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(dates.admission()), NatureMouvement.ADMISSION));
        Optional.ofNullable(dates.sortie()).map(LocalDateTime::parse).ifPresent(sejour::sortir);
        return sejour;
    }

    private static CriteresSejours.Tri tri(ChampTriSejour champ, boolean descendant) {
        return new CriteresSejours.Tri(champ, descendant);
    }

    private static CriteresSejours criteres(InstallationRef installation, Optional<Integer> dureeMinimale, CriteresSejours.Tri tri, int taille) {
        return new CriteresSejours(installation.valeur(), new CriteresSejours.Periode(LocalDate.parse("2026-11-01"), LocalDate.parse("2026-11-30")),
                new CriteresSejours.Filtres(Optional.empty(), Optional.empty(), dureeMinimale, Optional.empty()), tri, new Pagination(1, taille),
                MAINTENANT);
    }
}
