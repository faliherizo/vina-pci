package ca.vinaitsolution.pci.transmission.application;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.DonneesDeclarationVue;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsSurveillanceFixes;
import ca.vinaitsolution.pci.transmission.application.commande.DefinirDesignationCommande;
import ca.vinaitsolution.pci.transmission.application.commande.DistribuerTransmissionsCommande;
import ca.vinaitsolution.pci.transmission.application.commande.PreparerTransmissionPortageCommande;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DefinirDesignationGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.DistribuerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.commande.gestionnaire.PreparerTransmissionPortageGestionnaire;
import ca.vinaitsolution.pci.transmission.application.port.CanalTransmission;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.ChargePortage;
import ca.vinaitsolution.pci.transmission.domaine.valeur.TransmissionId;
import ca.vinaitsolution.pci.transmission.doublure.CanalFixe;
import ca.vinaitsolution.pci.transmission.doublure.PatientsFixes;
import ca.vinaitsolution.pci.transmission.doublure.PorteesFixes;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.PATIENT;
import static org.assertj.core.api.Assertions.assertThat;

/** Statut de porteur renvoyé au système d'admission (ST-28 : CA-1 à CA-3, règles 2 à 4 et 7). */
class PortagesVersAdmissionTest {

    private static final LocalDate JOUR = LocalDate.parse("2026-11-10");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final TransmissionMemoire memoire = new TransmissionMemoire();
    private final VoisinsSurveillanceFixes sejours = new VoisinsSurveillanceFixes();
    private final PreparerTransmissionPortageGestionnaire preparation = new PreparerTransmissionPortageGestionnaire(memoire, memoire, sejours,
            new PreparerTransmissionPortageGestionnaire.Services(UUID::randomUUID, TransmissionFabrique.horloge()));
    private final UUID portage = UUID.randomUUID();

    private void activer(boolean portagesVersAdmission) {
        new DefinirDesignationGestionnaire(memoire).traiter(new DefinirDesignationCommande(locataire, null, List.of(), portagesVersAdmission, false));
    }

    private PreparerTransmissionPortageCommande mouvement(ChargePortage.Mouvement mouvement) {
        return new PreparerTransmissionPortageCommande(locataire, new PreparerTransmissionPortageCommande.Portage(portage, PATIENT,
                UUID.randomUUID()), mouvement, JOUR, MAINTENANT);
    }

    private List<TransmissionVue> lister() {
        return new ListerTransmissionsGestionnaire(memoire, PorteesFixes.administrateur()).traiter(new ListerTransmissionsRequete(locataire, Optional.empty(),
                Optional.empty(), new Pagination(1, 20))).elements();
    }

    @Test
    void doitPreparerLeRenvoiDUnPortageDeclarePendantUnSejour() {
        // Arrange
        activer(true);
        UUID hull = UUID.randomUUID();
        sejours.sejourDe(PATIENT, hull, LocalDateTime.parse("2026-11-10T09:30"));

        // Act
        Optional<TransmissionId> preparee = preparation.traiter(mouvement(ChargePortage.Mouvement.DEBUT));

        // Assert
        assertThat(preparee).isPresent();
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.destination()).isEqualTo("ADMISSION");
            assertThat(vue.objet()).isEqualTo(new TransmissionVue.Objet("PORTAGE", portage, Optional.of(PATIENT)));
            assertThat(vue.etat().statut()).isEqualTo("EN_ATTENTE");
        });
        assertThat(memoire.aDistribuer(locataire, MAINTENANT, 10)).singleElement().extracting(Transmission::identite)
                .satisfies(identite -> assertThat(identite.charge()).isEqualTo(new ChargePortage(portage, PATIENT,
                        ((ChargePortage) identite.charge()).agent(), Optional.of(hull), ChargePortage.Mouvement.DEBUT, JOUR, MAINTENANT)));
    }

    @Test
    void doitRetenirLInstallationDUnSejourTermineLeJourDuMouvement() {
        // Arrange
        activer(true);
        UUID hull = UUID.randomUUID();
        sejours.sejourSorti(PATIENT, hull, LocalDateTime.parse("2026-11-01T09:30"), LocalDateTime.parse("2026-11-10T11:00"));

        // Act
        preparation.traiter(mouvement(ChargePortage.Mouvement.FIN));

        // Assert
        assertThat(memoire.aDistribuer(locataire, MAINTENANT, 10)).singleElement()
                .extracting(transmission -> ((ChargePortage) transmission.identite().charge()).installation()).isEqualTo(Optional.of(hull));
    }

    @Test
    void doitPreparerUneTransmissionParMouvement() {
        // Arrange
        activer(true);
        preparation.traiter(mouvement(ChargePortage.Mouvement.DEBUT));

        // Act
        preparation.traiter(mouvement(ChargePortage.Mouvement.FIN));

        // Assert
        assertThat(memoire.aDistribuer(locataire, MAINTENANT, 10)).extracting(transmission -> ((ChargePortage) transmission.identite().charge())
                .mouvement()).containsExactlyInAnyOrder(ChargePortage.Mouvement.DEBUT, ChargePortage.Mouvement.FIN);
    }

    @Test
    void doitNeRienPreparerSansActivationDuTenant() {
        // Arrange
        activer(false);

        // Act
        Optional<TransmissionId> preparee = preparation.traiter(mouvement(ChargePortage.Mouvement.DEBUT));

        // Assert
        assertThat(preparee).isEmpty();
        assertThat(lister()).isEmpty();
    }

    @Test
    void doitPasserEnExceptionUnPortageSansSejourEnCours() {
        // Arrange
        activer(true);
        preparation.traiter(mouvement(ChargePortage.Mouvement.DEBUT));
        PatientsFixes patients = new PatientsFixes();
        patients.fixer(PATIENT, new DonneesDeclarationVue(Optional.empty(),
                LocalDate.of(1949, 9, 23), Optional.of("F")));
        DistribuerTransmissionsGestionnaire distribution = new DistribuerTransmissionsGestionnaire(memoire,
                CanalFixe.rendant(CanalTransmission.Issue.ACCEPTEE), patients,
                new DistribuerTransmissionsGestionnaire.Services(TransmissionFabrique.horloge(), evenement -> { }, memoire));

        // Act
        distribution.traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().statut()).isEqualTo("EXCEPTION");
            assertThat(vue.etat().motif()).contains(DistribuerTransmissionsGestionnaire.DONNEES_INCOMPLETES);
        });
    }
}
