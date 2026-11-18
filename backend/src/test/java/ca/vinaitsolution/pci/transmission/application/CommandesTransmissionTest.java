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
import ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique;
import ca.vinaitsolution.pci.transmission.doublure.TransmissionMemoire;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.ETAT;
import static ca.vinaitsolution.pci.transmission.doublure.TransmissionFabrique.PROGRAMME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Désignation (règle 1), préparation (CA-1, CA-4) et distribution selon l'issue du canal (CA-2, CA-2 bis), sur doublures. */
class CommandesTransmissionTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final TransmissionMemoire memoire = new TransmissionMemoire();

    private PreparerTransmissionGestionnaire preparation() {
        return new PreparerTransmissionGestionnaire(memoire, memoire, UUID::randomUUID, TransmissionFabrique.horloge());
    }

    private void designer() {
        new DefinirDesignationGestionnaire(memoire).traiter(new DefinirDesignationCommande(locataire, " " + ETAT + " ", List.of(PROGRAMME.toString())));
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
            assertThat(vue.statut()).isEqualTo("EN_ATTENTE");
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
        designer();
        preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.charge(ETAT, PROGRAMME)));
        DistribuerTransmissionsGestionnaire distribution = new DistribuerTransmissionsGestionnaire(memoire,
                (destination, charge) -> new CanalTransmission.Resultat(issue, Optional.empty()), TransmissionFabrique.horloge());

        // Act
        int distribuees = distribution.traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(distribuees).isEqualTo(1);
        assertThat(lister()).singleElement().satisfies(vue -> {
            assertThat(vue.statut()).isEqualTo(statut);
            assertThat(vue.tentatives()).isEqualTo(tentatives);
        });
        assertThat(distribution.traiter(new DistribuerTransmissionsCommande(locataire))).isZero();
    }

    @Test
    void doitConserverLeMotifDUnRefus() {
        // Arrange
        designer();
        preparation().traiter(new PreparerTransmissionCommande(locataire, TransmissionFabrique.charge(ETAT, PROGRAMME)));
        DistribuerTransmissionsGestionnaire distribution = new DistribuerTransmissionsGestionnaire(memoire,
                (destination, charge) -> new CanalTransmission.Resultat(CanalTransmission.Issue.REFUSEE, Optional.of("programme-inconnu")),
                TransmissionFabrique.horloge());

        // Act
        distribution.traiter(new DistribuerTransmissionsCommande(locataire));

        // Assert
        assertThat(lister()).singleElement().extracting(TransmissionVue::motif).isEqualTo(Optional.of("programme-inconnu"));
    }

    @Test
    void doitRendreLaDesignationEtNeRienDesignerParDefaut() {
        // Arrange
        designer();

        // Act
        Optional<DesignationVue> vue = new LireDesignationGestionnaire(memoire).traiter(new LireDesignationRequete(locataire));

        // Assert
        assertThat(vue).contains(new DesignationVue(Optional.of(ETAT.toString()), List.of(PROGRAMME.toString())));
        assertThat(new LireDesignationGestionnaire(memoire).traiter(new LireDesignationRequete(new LocataireId(UUID.randomUUID()))))
                .contains(new DesignationVue(Optional.empty(), List.of()));
    }

    @Test
    void doitRefuserParChampDesValeursMalFormees() {
        // Arrange
        DefinirDesignationGestionnaire definition = new DefinirDesignationGestionnaire(memoire);
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, "pas-un-identifiant", Arrays.asList("x", null));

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
        DefinirDesignationCommande commande = new DefinirDesignationCommande(locataire, null, programmes);

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> new DefinirDesignationGestionnaire(memoire).traiter(commande))
                .extracting(ValidationEchouee::erreurs).isEqualTo(List.of(new ErreurChamp("programmes", "transmission.programmes-trop-nombreux")));
    }

    private List<TransmissionVue> lister() {
        return new ListerTransmissionsGestionnaire(memoire).traiter(new ListerTransmissionsRequete(locataire, new Pagination(1, 20))).elements();
    }
}
