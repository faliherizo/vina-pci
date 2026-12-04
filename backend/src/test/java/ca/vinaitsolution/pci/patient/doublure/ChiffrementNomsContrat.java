package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Contrat observable du port ChiffrementNoms (ADR 0040), exécuté contre la doublure et contre l'adaptateur AES-GCM. */
public interface ChiffrementNomsContrat {

    LocataireId LOCATAIRE = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000c1"));
    PatientId PATIENT = new PatientId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000d1"));
    NomPatient NOM = new NomPatient("Bélanger", "Émilie");

    ChiffrementNoms chiffrementNoms();

    @Test
    default void doitDevoilerLeNomQuIlAProtege() {
        // Arrange
        NomProtege protege = chiffrementNoms().proteger(LOCATAIRE, PATIENT, NOM);

        // Act
        NomPatient nom = chiffrementNoms().devoiler(LOCATAIRE, PATIENT, protege.nom(), protege.prenom());

        // Assert
        assertThat(nom).isEqualTo(NOM);
    }

    @Test
    default void doitRefuserDeDevoilerPourUnAutrePatient() {
        // Arrange
        NomProtege protege = chiffrementNoms().proteger(LOCATAIRE, PATIENT, NOM);
        PatientId autre = new PatientId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000d2"));

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrementNoms().devoiler(LOCATAIRE, autre, protege.nom(),
                protege.prenom()));
    }

    @Test
    default void doitRefuserDeDevoilerPourUnAutreTenant() {
        // Arrange
        NomProtege protege = chiffrementNoms().proteger(LOCATAIRE, PATIENT, NOM);
        LocataireId autre = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000c2"));

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrementNoms().devoiler(autre, PATIENT, protege.nom(),
                protege.prenom()));
    }

    @Test
    default void doitProtegerAvecLEmpreinteDuNomRecherche() {
        // Act
        NomProtege protege = chiffrementNoms().proteger(LOCATAIRE, PATIENT, NOM);

        // Assert
        assertThat(protege.empreinteNom()).isEqualTo(chiffrementNoms().empreinteNom(LOCATAIRE, "  belanger "));
    }

    @Test
    default void doitDistinguerLesEmpreintesDeDeuxTenants() {
        // Arrange
        LocataireId autre = new LocataireId(UUID.fromString("0f3c2b1a-0000-4000-8000-0000000000c2"));

        // Act
        Empreinte empreinte = chiffrementNoms().empreinteNom(autre, "Bélanger");

        // Assert
        assertThat(empreinte).isNotEqualTo(chiffrementNoms().empreinteNom(LOCATAIRE, "Bélanger"));
    }

    @Test
    default void doitDistinguerLesEmpreintesDeDeuxNoms() {
        // Act
        Empreinte empreinte = chiffrementNoms().empreinteNom(LOCATAIRE, "Bélange");

        // Assert
        assertThat(empreinte).isNotEqualTo(chiffrementNoms().empreinteNom(LOCATAIRE, "Bélanger"));
    }
}
