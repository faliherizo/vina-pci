package ca.vinaitsolution.pci.patient.api.mappeur;

import ca.vinaitsolution.pci.commun.application.pagination.Tri;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.patient.api.dto.RecherchePatientsDemande;
import ca.vinaitsolution.pci.patient.application.critere.ChampTriPatient;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

class RecherchePatientsMappeurTest {

    @Test
    void doitAppliquerLesValeursParDefaut() {
        // Act
        CriteresRecherchePatients criteres = RecherchePatientsMappeur.criteres(new RecherchePatientsDemande(" ", null,
                null, null, null, null));

        // Assert
        assertThat(criteres.nom()).isEmpty();
        assertThat(criteres.page().pagination().page()).isEqualTo(1);
        assertThat(criteres.page().pagination().taille()).isEqualTo(20);
        assertThat(criteres.page().tri()).isEqualTo(new Tri<>(ChampTriPatient.CREATION, true));
    }

    @Test
    void doitConvertirUnIdentifiantRecherche() {
        // Act
        CriteresRecherchePatients criteres = RecherchePatientsMappeur.criteres(new RecherchePatientsDemande(null, null,
                new RecherchePatientsDemande.IdentifiantRecherche("NAS", "046454286"), 2, 50, "-dateNaissance"));

        // Assert
        assertThat(criteres.identifiant()).isEqualTo(Optional.of(new CriteresRecherchePatients.Identifiant("NAS",
                "046454286")));
        assertThat(criteres.page().tri()).isEqualTo(new Tri<>(ChampTriPatient.DATE_NAISSANCE, true));
    }

    @ParameterizedTest
    @ValueSource(strings = {"nom", "prenom", "-", "creation;DROP TABLE"})
    void doitRefuserUnTriHorsListeBlanche(String tri) {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> RecherchePatientsMappeur.tri(tri));
    }

    @Test
    void doitMasquerLaValeurRechercheeDansLesTraces() {
        // Act
        String trace = new RecherchePatientsDemande.IdentifiantRecherche("NAS", "046454286").toString();

        // Assert
        assertThat(trace).doesNotContain("046454286");
    }

    @Test
    void doitMasquerLeNomEtLaNaissanceRecherchesDansLesTraces() {
        // Act
        String trace = new RecherchePatientsDemande("Bélanger", LocalDate.of(1985, 4, 12), null, 1, 20, null)
                .toString();

        // Assert
        assertThat(trace).doesNotContain("Bélanger", "1985");
    }
}
