package ca.vinaitsolution.pci.patient.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.ChiffrerNomsEnClairCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.ChiffrerNomsEnClairGestionnaire;
import ca.vinaitsolution.pci.patient.application.vue.NomEnClairVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.doublure.ChiffrementNomsFactice;
import ca.vinaitsolution.pci.patient.doublure.NomsEnClairMemoire;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

/** Migration des noms en clair (ST-39, ADR 0040) : lot borné, forme protégée écrite, reprise idempotente. */
class ChiffrerNomsEnClairTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final PatientId premier = new PatientId(UUID.randomUUID());
    private final PatientId second = new PatientId(UUID.randomUUID());
    private final ChiffrementNomsFactice chiffrement = new ChiffrementNomsFactice();
    private final NomsEnClairMemoire enClair = new NomsEnClairMemoire()
            .avec(locataire, premier, new NomPatient("Côté", "Ève"))
            .avec(locataire, second, new NomPatient("Tremblay", "Jeanne"));
    private final ChiffrerNomsEnClairGestionnaire gestionnaire = new ChiffrerNomsEnClairGestionnaire(enClair, chiffrement);

    @Test
    void doitProtegerLesNomsDuLotAvecLeurEmpreinte() {
        // Act
        int traites = gestionnaire.traiter(new ChiffrerNomsEnClairCommande(locataire, 1));

        // Assert
        assertThat(traites).isEqualTo(1);
        assertThat(enClair.proteges()).containsOnlyKeys(premier);
        assertThat(enClair.proteges().get(premier)).isEqualTo(chiffrement.proteger(locataire, premier,
                new NomPatient("Côté", "Ève")));
    }

    @Test
    void doitNeRienRetraiterUneFoisLesNomsProteges() {
        // Arrange
        gestionnaire.traiter(new ChiffrerNomsEnClairCommande(locataire, 10));

        // Act
        int traites = gestionnaire.traiter(new ChiffrerNomsEnClairCommande(locataire, 10));

        // Assert
        assertThat(traites).isZero();
        assertThat(enClair.proteges()).containsOnlyKeys(premier, second);
    }

    @Test
    void doitRefuserUnLotVide() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ChiffrerNomsEnClairCommande(locataire, 0));
    }

    @Test
    void doitTaireLeNomDansLesTraces() {
        // Act
        String trace = new NomEnClairVue(premier, new NomPatient("Côté", "Ève")).toString();

        // Assert
        assertThat(trace).doesNotContain("Côté", "Ève").contains(premier.toString());
    }
}
