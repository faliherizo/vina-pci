package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.DonneesDeclarationPatient;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantProtegeLecture;
import ca.vinaitsolution.pci.patient.application.port.IdentifiantsEnClair;
import ca.vinaitsolution.pci.patient.application.port.IdentitesPatients;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantEnClairVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentiteVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.DateNaissance;
import ca.vinaitsolution.pci.patient.domaine.valeur.EtatCivil;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantPatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentitePatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurMasquee;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurProtegee;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Lectures du module patient (ST-70 d), exécutées contre chaque moteur : fiche, recherche multicritère paginée, valeur protégée,
 * identités d'un export, identifiants en clair par lots, données d'une déclaration. Les patients sont écrits par le vrai
 * {@link PatientRepository}, noms et identifiants protégés par les vrais chiffrements : rien n'est écrit en SQL.
 */
public interface LecturesPatientsContrat {

    /** Ports réels du module, tels que l'API les assemble. */
    record Ports(PatientRepository patients, FusionRepository fusions, Chiffrements chiffrements, Lectures lectures) {
    }

    /** Chiffrements des noms et des identifiants, avec les clés du tenant. */
    record Chiffrements(ChiffrementNoms noms, ChiffrementIdentifiants identifiants) {
    }

    /** Ports de lecture vérifiés. */
    record Lectures(PatientLecture patients, IdentifiantProtegeLecture proteges, IdentitesPatients identites,
                    IdentifiantsEnClair enClair, DonneesDeclarationPatient declarations) {
    }

    Ports ports();

    @Test
    default void doitConsulterLaFicheAvecLeNomDechiffreEtLesIdentifiantsMasques() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient patient = patient(locataire, new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        identifier(patient, Optional.empty(), "046454286");
        ports().patients().ajouter(patient);

        // Act
        Optional<PatientVue> fiche = ports().lectures().patients().consulter(locataire, patient.id());

        // Assert
        assertThat(fiche).get().satisfies(vue -> {
            assertThat(vue.nom()).isEqualTo("Tremblay");
            assertThat(vue.prenom()).isEqualTo("Jeanne");
            assertThat(vue.identifiants()).singleElement().satisfies(identifiant ->
                    assertThat(identifiant.valeurMasquee()).endsWith("286").doesNotContain("046454"));
        });
    }

    @Test
    default void doitTaireLePatientDUnAutreTenant() {
        // Arrange
        Patient patient = patient(nouveauTenant(), new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        ports().patients().ajouter(patient);

        // Act
        Optional<PatientVue> fiche = ports().lectures().patients().consulter(nouveauTenant(), patient.id());

        // Assert
        assertThat(fiche).isEmpty();
    }

    @Test
    default void doitRetrouverLePatientParSonNomCompletAccentsCompris() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient cherche = patient(locataire, new NomPatient("Bélanger", "Hélène"), LocalDate.of(1950, 1, 2));
        ports().patients().ajouter(cherche);
        ports().patients().ajouter(patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1950, 1, 2)));
        CriteresLecturePatients criteres = new CriteresLecturePatients(
                Optional.of(ports().chiffrements().noms().empreinteNom(locataire, "BELANGER")), Optional.empty(), Optional.empty(),
                page(1, 20, ChampTriPatient.CREATION, CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS));

        // Act
        Page<PatientResumeVue> trouves = ports().lectures().patients().rechercher(locataire, criteres);

        // Assert
        assertThat(trouves.elements()).extracting(PatientResumeVue::id, PatientResumeVue::prenom)
                .containsExactly(tuple(cherche.id().valeur(), "Hélène"));
    }

    @Test
    default void doitRetrouverLePatientParLaValeurExacteDUnIdentifiant() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient cherche = patient(locataire, new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        identifier(cherche, Optional.empty(), "046454286");
        ports().patients().ajouter(cherche);
        Patient autre = patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1985, 4, 12));
        identifier(autre, Optional.empty(), "130692544");
        ports().patients().ajouter(autre);
        CriteresLecturePatients criteres = new CriteresLecturePatients(Optional.empty(), Optional.of(LocalDate.of(1985, 4, 12)),
                Optional.of(new CriteresLecturePatients.Empreintes(PatientsFabrique.TYPE_NAS,
                        ports().chiffrements().identifiants().empreinte(locataire, PatientsFabrique.TYPE_NAS, "046454286"))),
                page(1, 20, ChampTriPatient.CREATION, CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS));

        // Act
        Page<PatientResumeVue> trouves = ports().lectures().patients().rechercher(locataire, criteres);

        // Assert
        assertThat(trouves.elements()).extracting(PatientResumeVue::id).containsExactly(cherche.id().valeur());
    }

    @Test
    default void doitPaginerParNaissanceDecroissanteEnComptantTousLesPatients() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        ports().patients().ajouter(patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1960, 6, 1)));
        ports().patients().ajouter(patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1990, 6, 1)));
        ports().patients().ajouter(patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1975, 6, 1)));
        CriteresLecturePatients criteres = new CriteresLecturePatients(Optional.empty(), Optional.empty(), Optional.empty(),
                page(1, 2, ChampTriPatient.DATE_NAISSANCE, CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS));

        // Act
        Page<PatientResumeVue> premiere = ports().lectures().patients().rechercher(locataire, criteres);

        // Assert
        assertThat(premiere.elements()).extracting(PatientResumeVue::dateNaissance)
                .containsExactly(LocalDate.of(1990, 6, 1), LocalDate.of(1975, 6, 1));
        assertThat(premiere.total()).isEqualTo(3);
    }

    @Test
    default void doitEcarterLeDossierAbsorbeParUneFusionActiveDesDossiersCourants() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient survivant = patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1970, 3, 3));
        Patient absorbe = patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1970, 3, 3));
        ports().patients().ajouter(survivant);
        ports().patients().ajouter(absorbe);
        ports().fusions().ajouter(FusionsFabrique.fusion(locataire, survivant.id(), absorbe.id()));
        CriteresLecturePatients criteres = new CriteresLecturePatients(Optional.empty(), Optional.empty(), Optional.empty(),
                page(1, 20, ChampTriPatient.CREATION, CriteresRecherchePatients.Perimetre.DOSSIERS_COURANTS));

        // Act
        Page<PatientResumeVue> courants = ports().lectures().patients().rechercher(locataire, criteres);

        // Assert
        assertThat(courants.elements()).extracting(PatientResumeVue::id).containsExactly(survivant.id().valeur());
    }

    @Test
    default void doitGarderLeDossierAbsorbeQuandLePerimetreLeDemande() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient survivant = patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1970, 3, 3));
        Patient absorbe = patient(locataire, new NomPatient("Roy", "Luc"), LocalDate.of(1970, 3, 3));
        ports().patients().ajouter(survivant);
        ports().patients().ajouter(absorbe);
        ports().fusions().ajouter(FusionsFabrique.fusion(locataire, survivant.id(), absorbe.id()));
        CriteresLecturePatients criteres = new CriteresLecturePatients(Optional.empty(), Optional.empty(), Optional.empty(),
                page(1, 20, ChampTriPatient.CREATION, CriteresRecherchePatients.Perimetre.AVEC_ABSORBES));

        // Act
        Page<PatientResumeVue> tous = ports().lectures().patients().rechercher(locataire, criteres);

        // Assert
        assertThat(tous.total()).isEqualTo(2);
    }

    @Test
    default void doitLireLaValeurChiffreeDUnIdentifiantDuPatient() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient patient = patient(locataire, new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        IdentifiantPatientId identifiant = identifier(patient, Optional.empty(), "046454286");
        ports().patients().ajouter(patient);

        // Act
        Optional<IdentifiantProtegeVue> lu = ports().lectures().proteges().lire(locataire, patient.id(), identifiant);

        // Assert
        assertThat(lu).get().satisfies(vue -> assertThat(ports().chiffrements().identifiants()
                .dechiffrer(locataire, vue.type(), vue.valeur())).isEqualTo("046454286"));
    }

    @Test
    default void doitRendreLesIdentitesDemandeesTrieesParNom() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient roy = patient(locataire, UUID.fromString("00000000-0000-4000-8000-000000000001"), new NomPatient("Roy", "Luc"));
        Patient ayotte = patient(locataire, UUID.fromString("00000000-0000-4000-8000-000000000003"), new NomPatient("Ayotte", "Zoé"));
        Patient royAnne = patient(locataire, UUID.fromString("00000000-0000-4000-8000-000000000002"), new NomPatient("Roy", "Anne"));
        ports().patients().ajouter(roy);
        ports().patients().ajouter(ayotte);
        ports().patients().ajouter(royAnne);

        // Act
        List<IdentiteVue> identites = ports().lectures().identites().identites(locataire, Set.of(roy.id().valeur().toString(),
                ayotte.id().valeur().toString(), royAnne.id().valeur().toString(), UUID.randomUUID().toString()));

        // Assert
        assertThat(identites).extracting(IdentiteVue::nom, IdentiteVue::prenom).containsExactly(
                tuple("Ayotte", "Zoé"), tuple("Roy", "Anne"), tuple("Roy", "Luc"));
    }

    @Test
    default void doitRendreLesIdentifiantsEnClairParLotsApresLeDernierLu() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        Patient patient = patient(locataire, new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        identifier(patient, Optional.empty(), "046454286");
        identifier(patient, Optional.of(new InstallationRef(UUID.randomUUID())), "H123");
        ports().patients().ajouter(patient);
        List<IdentifiantEnClairVue> premier = ports().lectures().enClair().suivants(locataire, Optional.empty(), 1);

        // Act
        List<IdentifiantEnClairVue> suivant = ports().lectures().enClair().suivants(locataire, Optional.of(premier.getFirst().id()), 5);

        // Assert
        assertThat(premier).hasSize(1);
        assertThat(suivant).extracting(IdentifiantEnClairVue::valeur).hasSize(1).doesNotContain(premier.getFirst().valeur())
                .containsAnyOf("046454286", "H123");
    }

    @Test
    default void doitRendreLeNumeroDeDossierDeLInstallationEtLaNaissance() {
        // Arrange
        LocataireId locataire = nouveauTenant();
        InstallationRef installation = new InstallationRef(UUID.randomUUID());
        Patient patient = patient(locataire, new NomPatient("Tremblay", "Jeanne"), LocalDate.of(1985, 4, 12));
        identifier(patient, Optional.of(installation), "H123");
        ports().patients().ajouter(patient);

        // Act
        Optional<DonneesDeclarationVue> donnees = ports().lectures().declarations().donnees(locataire, patient.id().valeur().toString(),
                Optional.of(installation.valeur().toString()));

        // Assert
        assertThat(donnees).get().satisfies(vue -> {
            assertThat(vue.dossier()).contains("H123");
            assertThat(vue.dateNaissance()).isEqualTo(LocalDate.of(1985, 4, 12));
            assertThat(vue.sexe()).isEmpty();
        });
    }

    private static LocataireId nouveauTenant() {
        return new LocataireId(UUID.randomUUID());
    }

    private static Patient patient(LocataireId locataire, NomPatient nom, LocalDate naissance) {
        return Patient.creer(new IdentitePatient(new PatientId(UUID.randomUUID()), locataire),
                new EtatCivil(nom, new DateNaissance(naissance)));
    }

    /** Identifiant imposé : Luc précède Anne, pour que seul le prénom puisse rétablir l'ordre attendu. */
    private static Patient patient(LocataireId locataire, UUID id, NomPatient nom) {
        return Patient.creer(new IdentitePatient(new PatientId(id), locataire),
                new EtatCivil(nom, new DateNaissance(LocalDate.of(1960, 1, 1))));
    }

    /** Identifiant protégé par le vrai chiffrement du tenant : déchiffrable par les lectures en clair. */
    private IdentifiantPatientId identifier(Patient patient, Optional<InstallationRef> installation, String valeur) {
        ChiffrementIdentifiants chiffrement = ports().chiffrements().identifiants();
        IdentifiantPatientId id = PatientsFabrique.nouvelIdentifiant();
        ValeurProtegee protegee = new ValeurProtegee(chiffrement.chiffrer(patient.locataire(), PatientsFabrique.TYPE_NAS, valeur),
                chiffrement.empreinte(patient.locataire(), PatientsFabrique.TYPE_NAS, valeur), ValeurMasquee.de(valeur, 3));
        patient.ajouterIdentifiant(id, new IdentifiantProtege(PatientsFabrique.TYPE_NAS, installation, protegee, true));
        return id;
    }

    private static CriteresRecherchePatients.Page page(int numero, int taille, ChampTriPatient champ,
                                                       CriteresRecherchePatients.Perimetre perimetre) {
        return new CriteresRecherchePatients.Page(new Pagination(numero, taille), new Tri<>(champ, true), perimetre);
    }
}
