package ca.vinaitsolution.pci.transmission.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.requete.gestionnaire.ListerTransmissionsGestionnaire;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.doublure.PorteesFixes;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * File des transmissions selon la permission (ST-76, API5) : `transmission.administrer` lit toute la file ; sans elle, seules les
 * déclarations destinées à SI-SPIN paraissent (refus par défaut) ; filtre sur la destination.
 */
class ListerTransmissionsTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final TransmissionMemoire memoire = new TransmissionMemoire();
    private Transmission declaration;
    private Transmission declarationEnException;
    private Transmission portage;

    @BeforeEach
    void preparerLaFile() {
        declaration = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(300));
        declarationEnException = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(200));
        portage = TransmissionFabrique.portagePrepare(locataire, MAINTENANT.minusSeconds(100));
        List.of(declaration, declarationEnException, portage).forEach(memoire::ajouter);
        declarationEnException.refusee("refus-sans-motif", MAINTENANT);
        memoire.mettreAJour(declarationEnException);
    }

    private Page<TransmissionVue> lister(PorteeUtilisateur portee, String statut, String destination) {
        return new ListerTransmissionsGestionnaire(memoire, portee).traiter(new ListerTransmissionsRequete(locataire, Optional.ofNullable(statut),
                Optional.ofNullable(destination), new Pagination(2, 10)));
    }

    private static List<UUID> ids(Transmission... transmissions) {
        return List.of(transmissions).stream().map(transmission -> transmission.identite().id().valeur()).toList();
    }

    private List<UUID> lus(PorteeUtilisateur portee, String statut, String destination) {
        return new ListerTransmissionsGestionnaire(memoire, portee).traiter(new ListerTransmissionsRequete(locataire, Optional.ofNullable(statut),
                Optional.ofNullable(destination), new Pagination(1, 10))).elements().stream().map(TransmissionVue::id).toList();
    }

    @Test
    void doitRendreToutesLesDestinationsAuParametrage() {
        // Act
        List<UUID> file = lus(PorteesFixes.administrateur(), null, null);

        // Assert
        assertThat(file).isEqualTo(ids(portage, declarationEnException, declaration));
    }

    @Test
    void doitLimiterLaConseillereAuxDeclarationsSiSpin() {
        // Act
        List<UUID> file = lus(PorteesFixes.conseillere(), null, null);

        // Assert
        assertThat(file).isEqualTo(ids(declarationEnException, declaration));
    }

    @Test
    void doitTenirPourParametrageLaPermissionDetenueSurUneInstallation() {
        // Act
        List<UUID> file = lus(PorteesFixes.administrateurDUneInstallation(UUID.randomUUID()), null, null);

        // Assert
        assertThat(file).contains(portage.identite().id().valeur()).hasSize(3);
    }

    @Test
    void doitNeRienRendreALaConseillereQuiDemandeLesRenvoisAuSystemeDAdmission() {
        // Act
        Page<TransmissionVue> page = lister(PorteesFixes.conseillere(), null, "ADMISSION");

        // Assert
        assertThat(page).isEqualTo(new Page<TransmissionVue>(List.of(), 2, 10, 0));
    }

    @Test
    void doitRendreALaConseillereLesDeclarationsSiSpinEnException() {
        // Act
        List<UUID> file = lus(PorteesFixes.conseillere(), "EXCEPTION", "SI_SPIN");

        // Assert
        assertThat(file).isEqualTo(ids(declarationEnException));
    }

    @Test
    void doitFiltrerLaFileDuParametrageSurUneDestination() {
        // Act
        List<UUID> file = lus(PorteesFixes.administrateur(), " ", " ADMISSION ");

        // Assert
        assertThat(file).isEqualTo(ids(portage));
    }

    @ParameterizedTest
    @ValueSource(strings = {"INCONNUE", "si_spin"})
    void doitRefuserUneDestinationInconnue(String destination) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> lus(PorteesFixes.administrateur(), null, destination))
                .extracting(ValidationEchouee::erreurs).isEqualTo(List.of(new ErreurChamp("destination", "transmission.destination-invalide")));
    }
}
