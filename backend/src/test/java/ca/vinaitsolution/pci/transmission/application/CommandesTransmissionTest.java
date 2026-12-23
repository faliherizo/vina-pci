package ca.vinaitsolution.pci.transmission.application;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.commande.DefinirDesignationCommande;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.requete.LireDesignationRequete;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.LireDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.DesignationVue;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;
import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.transmission.domaine.evenement.DonneesPatientTransmises;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.transmission.doublure.CanalFixe;
import ca.vinaitsolution.pci.transmission.doublure.PatientsFixes;
import ca.vinaitsolution.pci.transmission.doublure.PorteesFixes;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.ETAT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.PROGRAMME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Désignation (règle 1), préparation (CA-1, CA-4) et distribution selon l'issue du canal (CA-2, CA-2 bis), sur doublures. */
class CommandesTransmissionTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final TransmissionMemoire memoire = new TransmissionMemoire();
    private final PatientsFixes patients = new PatientsFixes();
    private final List<EvenementDomaine> evenements = new ArrayList<>();

    private DistribuerTransmissionsGestionnaire distribution(CanalTransmission canal) {
        return new DistribuerTransmissionsGestionnaire(memoire, canal, patients,
                new DistribuerTransmissionsGestionnaire.Services(TransmissionFabrique.horloge(), evenements::add, memoire));
    }

    private void preparer() {
        designer();
        preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.charge(ETAT, PROGRAMME)));
    }

    private PreparerTransmissionGestionnaire preparation() {
        return new PreparerTransmissionGestionnaire(memoire, memoire, UUID::randomUUID, TransmissionFabrique.horloge());
    }

    private void designer() {
        new DefinirDesignationGestionnaire(memoire).traiter(new DefinirDesignationCommande(locataire, " " + ETAT + " ", List.of(PROGRAMME.toString()),
                true, false));
    }

    @Test
    void doitPreparerUneTransmissionEnAttentePourUnCasDesigne() {
        // Arrange
        designer();

        // Act
        Optional<TransmissionId> preparee = preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.charge(ETAT, PROGRAMME)));

        // Assert
        assertThat(preparee).isPresent();
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().statut()).isEqualTo("EN_ATTENTE");
            assertThat(vue.destination()).isEqualTo("SI_SPIN");
        });
    }

    @Test
    void doitIgnorerUnAutreProgrammeOuUnAutreEtat() {
        // Arrange
        designer();

        // Act
        Optional<TransmissionId> autreEtat = preparation().traiter(new PreparerTransmissionCommande(locataire,
                TransmissionFabrique.charge(UUID.randomUUID(), PROGRAMME)));

        // Assert
        assertThat(autreEtat).isEmpty();
        assertThat(preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.charge(ETAT, UUID.randomUUID())))).isEmpty();
        assertThat(lister()).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"ACCEPTEE, TRANSMISE, 1", "INDISPONIBLE, EN_ATTENTE, 1", "NON_CONFIGUREE, EN_ATTENTE, 0", "REFUSEE, EXCEPTION, 1"})
    void doitSuivreLIssueDuCanal(CanalTransmission.Issue issue, String statut, int tentatives) {
        // Arrange
        preparer();
        DistribuerTransmissionsGestionnaire distribution = distribution(CanalFixe.rendant(issue));

        // Act
        int distribuees = distribution.traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(distribuees).isEqualTo(1);
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().statut()).isEqualTo(statut);
            assertThat(vue.etat().tentatives()).isEqualTo(tentatives);
        });
        assertThat(distribution.traiter(new DistribuerTransmissionsCommande(locataire))).isZero();
    }

    @Test
    void doitConserverLeMotifDUnRefus() {
        // Arrange
        preparer();
        DistribuerTransmissionsGestionnaire distribution = distribution(new CanalFixe(true,
                new CanalTransmission.Resultat(CanalTransmission.Issue.REFUSEE, Optional.of("programme-inconnu"))));

        // Act
        distribution.traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().extracting(vue -> vue.etat().motif()).isEqualTo(Optional.of("programme-inconnu"));
    }

    /** ST-07 c, CA-8 : dossier, date de naissance et sexe lus au moment de l'envoi, divulgation annoncée avant l'envoi. */
    @Test
    void doitTransmettreLesDonneesDuPatientEtAnnoncerLeurDivulgation() {
        // Arrange
        preparer();
        CanalFixe canal = CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE);

        // Act
        distribution(canal).traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(canal.envois()).containsExactly(new PatientTransmis("D-1001", LocalDate.of(1949, 9, 23), "F"));
        assertThat(evenements).singleElement().isInstanceOfSatisfying(DonneesPatientTransmises.class, evenement -> {
            assertThat(evenement.patient()).isEqualTo(TransmissionFabrique.PATIENT);
            assertThat(evenement.destination()).isEqualTo("SI_SPIN");
            assertThat(evenement.transmission()).isEqualTo(lister().getFirst().id());
        });
    }

    static Stream<Arguments> donneesIncompletes() {
        return Stream.of(
                Arguments.of("sans sexe", new DonneesDeclarationVue(Optional.of("D-1"), LocalDate.of(1949, 9, 23), Optional.empty())),
                Arguments.of("sans dossier", new DonneesDeclarationVue(Optional.empty(), LocalDate.of(1949, 9, 23), Optional.of("F"))));
    }

    /** ST-07 c, CA-9 : données incomplètes → exception au motif stable, sans appel ni divulgation. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("donneesIncompletes")
    void doitMettreEnExceptionSansAppelUnPatientIncomplet(String cas, DonneesDeclarationVue donnees) {
        // Arrange
        preparer();
        patients.fixer(TransmissionFabrique.PATIENT, donnees);
        CanalFixe canal = CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE);

        // Act
        distribution(canal).traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().statut()).isEqualTo("EXCEPTION");
            assertThat(vue.etat().motif()).contains(DistribuerTransmissionsGestionnaire.DONNEES_INCOMPLETES);
        });
        assertThat(canal.envois()).isEmpty();
        assertThat(evenements).isEmpty();
    }

    @Test
    void doitMettreEnExceptionUnPatientInconnu() {
        // Arrange
        preparer();
        patients.oublier(TransmissionFabrique.PATIENT);
        CanalFixe canal = CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE);

        // Act
        distribution(canal).traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().extracting(vue -> vue.etat().statut()).isEqualTo("EXCEPTION");
        assertThat(canal.envois()).isEmpty();
    }

    @Test
    void doitMettreEnExceptionUneTransmissionPrepareeSansPatient() {
        // Arrange
        designer();
        preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.chargeSansPatient(ETAT, PROGRAMME)));
        CanalFixe canal = CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE);

        // Act
        distribution(canal).traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().extracting(vue -> vue.etat().motif())
                .isEqualTo(Optional.of(DistribuerTransmissionsGestionnaire.DONNEES_INCOMPLETES));
        assertThat(canal.envois()).isEmpty();
    }

    /** Sans destination configurée (Q-07), rien n'est lu ni divulgué : la transmission attend. */
    @Test
    void doitAttendreSansLireNiDivulguerVersUneDestinationNonConfiguree() {
        // Arrange
        preparer();
        CanalFixe canal = new CanalFixe(false, new CanalTransmission.Resultat(CanalTransmission.Issue.ACCEPTEE, Optional.empty()));

        // Act
        distribution(canal).traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().statut()).isEqualTo("EN_ATTENTE");
            assertThat(vue.etat().tentatives()).isZero();
        });
        assertThat(canal.envois()).isEmpty();
        assertThat(evenements).isEmpty();
    }

    @Test
    void doitRendreLaDesignationEtNeRienDesignerParDefaut() {
        // Arrange
        designer();

        // Act
        Optional<DesignationVue> vue = new LireDesignationGestionnaire(memoire).traiter(new LireDesignationRequete(locataire));

        // Assert
        assertThat(vue).contains(new DesignationVue(Optional.of(ETAT.toString()), List.of(PROGRAMME.toString()), true, false));
        assertThat(new LireDesignationGestionnaire(memoire).traiter(new LireDesignationRequete(new LocataireId(UUID.randomUUID()))))
                .contains(new DesignationVue(Optional.empty(), List.of(), false, false));
    }

    @Test
    void doitRefuserParChampDesValeursMalFormees() {
        // Arrange
        DefinirDesignationGestionnaire definition = new DefinirDesignationGestionnaire(memoire);
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, "pas-un-identifiant", Arrays.asList("x", null), false, false);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> definition.traiter(commande)).extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("etatDeclencheur", "transmission.valeur-invalide"), new ErreurChamp("programmes",
                        "transmission.valeur-invalide")));
    }

    @Test
    void doitRefuserTropDeProgrammes() {
        // Arrange
        List<String> programmes = IntStream.rangeClosed(0, DefinirDesignationGestionnaire.PROGRAMMES_MAXIMUM).mapToObj(rang -> UUID.randomUUID().toString())
                .toList();
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, null, programmes, false, false);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new DefinirDesignationGestionnaire(memoire).traiter(commande))
                .extracting(ValidationEchouee::erreurs).isEqualTo(List.of(new ErreurChamp("programmes", "transmission.programmes-trop-nombreux")));
    }

    @Test
    void doitTenirUnEtatDeclencheurBlancPourAbsent() {
        // Arrange
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, "   ", List.of(PROGRAMME.toString()), false, false);

        // Act
        new DefinirDesignationGestionnaire(memoire).traiter(commande);

        // Assert
        assertThat(memoire.charger(locataire).etatDeclencheur()).isEmpty();
    }

    @Test
    void doitAccepterLeNombreMaximumDeProgrammes() {
        // Arrange
        List<String> programmes = IntStream.range(0, DefinirDesignationGestionnaire.PROGRAMMES_MAXIMUM).mapToObj(rang -> UUID.randomUUID().toString())
                .toList();
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, null, programmes, false, false);

        // Act
        new DefinirDesignationGestionnaire(memoire).traiter(commande);

        // Assert
        assertThat(memoire.charger(locataire).programmes()).hasSize(DefinirDesignationGestionnaire.PROGRAMMES_MAXIMUM);
    }

    private List<TransmissionVue> lister() {
        return new ListerTransmissionsGestionnaire(memoire, PorteesFixes.administrateur()).traiter(new ListerTransmissionsRequete(locataire, Optional.empty(),
                Optional.empty(), new Pagination(1, 20))).elements();
    }
}
