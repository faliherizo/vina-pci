package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.critere.CriteresFileTransmissions;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.ETAT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.MAINTENANT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.PROGRAMME;
import static org.assertj.core.api.Assertions.assertThat;

/** Contrat de la boîte d'envoi et du déclencheur (CA-T), exécuté contre la doublure et contre Spring Data JPA. */
public interface TransmissionContrat {

    CriteresFileTransmissions TOUTES = new CriteresFileTransmissions(Optional.empty(), Optional.empty());

    TransmissionRepository transmissions();

    TransmissionLecture lecture();

    DesignationRepository designations();

    @Test
    default void doitRendreLesTransmissionsEchuesDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission echue = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(600));
        Transmission reportee = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(300));
        List.of(echue, reportee).forEach(transmissions()::ajouter);
        reportee.nonConfiguree(MAINTENANT);
        transmissions().mettreAJour(reportee);
        transmissions().ajouter(TransmissionFabrique.preparee(new LocataireId(UUID.randomUUID()), MAINTENANT.minusSeconds(600)));

        // Act
        List<Transmission> lot = transmissions().aDistribuer(locataire, MAINTENANT, 10);

        // Assert
        assertThat(lot).singleElement().satisfies(t -> {
            assertThat(t.identite().id()).isEqualTo(echue.identite().id());
            assertThat(t.identite().charge()).isEqualTo(echue.identite().charge());
        });
        Page<TransmissionVue> page = lecture().lister(locataire, TOUTES, new Pagination(1, 1));
        assertThat(page.total()).isEqualTo(2);
        assertThat(page.elements()).singleElement().satisfies(vue -> {
            assertThat(vue.etat().motif()).isEqualTo(Optional.of("destination-non-configuree"));
            assertThat(vue.etat().prochainEssai()).isEqualTo(MAINTENANT.plus(Transmission.REVUE_NON_CONFIGUREE));
            assertThat(vue.destination()).isEqualTo("SI_SPIN");
        });
    }

    @Test
    default void doitRemplacerLeDeclencheurDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        designations().enregistrer(new Designation(locataire, Optional.of(UUID.randomUUID()), Set.of(UUID.randomUUID()), false, false));

        // Act
        designations().enregistrer(new Designation(locataire, Optional.of(ETAT), Set.of(PROGRAMME), true, true));

        // Assert
        assertThat(designations().charger(locataire)).isEqualTo(new Designation(locataire, Optional.of(ETAT), Set.of(PROGRAMME), true, true));
        assertThat(designations().charger(new LocataireId(UUID.randomUUID())).programmes()).isEmpty();
    }

    @Test
    default void doitConserverLaChargeDUnMouvementDePortage() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission portage = TransmissionFabrique.portagePrepare(locataire, MAINTENANT.minusSeconds(60));

        // Act
        transmissions().ajouter(portage);

        // Assert
        assertThat(transmissions().aDistribuer(locataire, MAINTENANT, 10)).singleElement()
                .satisfies(lue -> assertThat(lue.identite().charge()).isEqualTo(portage.identite().charge()));
        assertThat(lecture().lister(locataire, TOUTES, new Pagination(1, 10)).elements()).singleElement().satisfies(vue -> {
            assertThat(vue.objet()).isEqualTo(new TransmissionVue.Objet("PORTAGE", portage.identite().charge().objet(),
                    portage.identite().charge().patient()));
            assertThat(vue.destination()).isEqualTo("ADMISSION");
        });
    }

    @Test
    default void doitFiltrerLaFileEtRendreLesDeclarationsASaisirDuTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission aSaisir = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(600));
        Transmission enAttente = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(300));
        Transmission ailleurs = TransmissionFabrique.preparee(new LocataireId(UUID.randomUUID()), MAINTENANT.minusSeconds(600));
        List.of(aSaisir, enAttente, ailleurs).forEach(transmissions()::ajouter);
        List.of(aSaisir, ailleurs).forEach(transmission -> {
            transmission.aSaisir(MAINTENANT);
            transmissions().mettreAJour(transmission);
        });

        // Act
        List<Transmission> lues = transmissions().aSaisir(locataire, 10);

        // Assert
        assertThat(lues).singleElement().satisfies(t -> assertThat(t.identite().id()).isEqualTo(aSaisir.identite().id()));
        assertThat(lecture().lister(locataire, new CriteresFileTransmissions(Optional.of(StatutTransmission.A_SAISIR), Optional.empty()),
                new Pagination(1, 10)).elements())
                .singleElement().satisfies(vue -> assertThat(vue.id()).isEqualTo(aSaisir.identite().id().valeur()));
        assertThat(transmissions().aDistribuer(locataire, MAINTENANT, 10)).singleElement()
                .satisfies(t -> assertThat(t.identite().id()).isEqualTo(enAttente.identite().id()));
    }

    @Test
    default void doitLimiterLaFileAUneDestinationAvecOuSansStatut() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission enException = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(600));
        Transmission enAttente = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(300));
        Transmission portage = TransmissionFabrique.portagePrepare(locataire, MAINTENANT.minusSeconds(200));
        Transmission portageEnException = TransmissionFabrique.portagePrepare(locataire, MAINTENANT.minusSeconds(100));
        List.of(enException, enAttente, portage, portageEnException).forEach(transmissions()::ajouter);
        List.of(enException, portageEnException).forEach(transmission -> {
            transmission.refusee("refus-sans-motif", MAINTENANT);
            transmissions().mettreAJour(transmission);
        });
        CriteresFileTransmissions siSpin = new CriteresFileTransmissions(Optional.empty(), Optional.of(DestinationTransmission.SI_SPIN));

        // Act
        Page<TransmissionVue> declarations = lecture().lister(locataire, siSpin, new Pagination(1, 10));

        // Assert
        assertThat(declarations.elements()).extracting(TransmissionVue::id)
                .containsExactly(enAttente.identite().id().valeur(), enException.identite().id().valeur());
        assertThat(lecture().lister(locataire, new CriteresFileTransmissions(Optional.of(StatutTransmission.EXCEPTION),
                Optional.of(DestinationTransmission.SI_SPIN)), new Pagination(1, 10)).elements()).singleElement()
                .satisfies(vue -> assertThat(vue.id()).isEqualTo(enException.identite().id().valeur()));
        assertThat(lecture().lister(new LocataireId(UUID.randomUUID()), siSpin, new Pagination(1, 10)).total()).isZero();
    }

    @Test
    default void doitConserverLAuteurDUneSaisieManuelleEtNeChargerQueDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission transmission = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(60));
        transmissions().ajouter(transmission);
        transmission.aSaisir(MAINTENANT);
        transmission.saisieManuellement(new Acteur("conseillere-demo"), MAINTENANT);

        // Act
        transmissions().mettreAJour(transmission);

        // Assert
        assertThat(transmissions().charger(locataire, transmission.identite().id())).hasValueSatisfying(lue ->
                assertThat(lue.suivi()).isEqualTo(transmission.suivi()));
        assertThat(transmissions().charger(new LocataireId(UUID.randomUUID()), transmission.identite().id())).isEmpty();
        assertThat(transmissions().aDistribuer(locataire, MAINTENANT, 10)).isEmpty();
    }

    @Test
    default void doitRefuserLeRemplacementDUnSuiviChangeEntreTemps() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Transmission transmission = TransmissionFabrique.preparee(locataire, MAINTENANT.minusSeconds(60));
        transmissions().ajouter(transmission);
        transmission.aSaisir(MAINTENANT);
        transmissions().mettreAJour(transmission);
        Transmission premiere = transmissions().charger(locataire, transmission.identite().id()).orElseThrow();
        Transmission seconde = transmissions().charger(locataire, transmission.identite().id()).orElseThrow();
        premiere.saisieManuellement(new Acteur("conseillere-a"), MAINTENANT);
        seconde.saisieManuellement(new Acteur("conseillere-b"), MAINTENANT);
        transmissions().mettreAJourSiEncore(premiere, StatutTransmission.A_SAISIR);

        // Act
        boolean remplace = transmissions().mettreAJourSiEncore(seconde, StatutTransmission.A_SAISIR);

        // Assert
        assertThat(remplace).isFalse();
        assertThat(transmissions().charger(locataire, transmission.identite().id())).hasValueSatisfying(lue ->
                assertThat(lue.suivi().saisiePar()).contains(new Acteur("conseillere-a")));
    }
}
