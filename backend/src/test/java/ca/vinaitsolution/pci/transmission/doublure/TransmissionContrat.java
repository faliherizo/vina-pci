package ca.vinaitsolution.pci.transmission.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.entite.Transmission;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;
import ca.vinaitsolution.pci.transmission.domaine.port.TransmissionRepository;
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
        Page<TransmissionVue> page = lecture().lister(locataire, new Pagination(1, 1));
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
        designations().enregistrer(new Designation(locataire, Optional.of(UUID.randomUUID()), Set.of(UUID.randomUUID()), false));

        // Act
        designations().enregistrer(new Designation(locataire, Optional.of(ETAT), Set.of(PROGRAMME), true));

        // Assert
        assertThat(designations().charger(locataire)).isEqualTo(new Designation(locataire, Optional.of(ETAT), Set.of(PROGRAMME), true));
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
        assertThat(lecture().lister(locataire, new Pagination(1, 10)).elements()).singleElement().satisfies(vue -> {
            assertThat(vue.objet()).isEqualTo(new TransmissionVue.Objet("PORTAGE", portage.identite().charge().objet()));
            assertThat(vue.destination()).isEqualTo("ADMISSION");
        });
    }
}
