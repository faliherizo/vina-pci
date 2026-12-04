package ca.vinaitsolution.pci.patient.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.doublure.ChiffrementNomsContrat;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;
import ca.vinaitsolution.pci.patient.infrastructure.chiffrement.adaptateur.ChiffrementPatientAdaptateur;
import ca.vinaitsolution.pci.patient.infrastructure.proprietes.ProprietesChiffrement;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

class ChiffrementPatientAdaptateurTest implements ChiffrementNomsContrat {

    private static final ProprietesChiffrement CLES = new ProprietesChiffrement(
            "dGVzdC1jbGUtbWFpdHJlc3NlLTMyLW9jdGV0cy0wMDA=", "dGVzdC1jbGUtZW1wcmVpbnRlLTMyLW9jdGV0cy0wMDA=");
    private static final TypeIdentifiantRef NAS = new TypeIdentifiantRef(UUID.randomUUID());
    private final ChiffrementPatientAdaptateur chiffrement = new ChiffrementPatientAdaptateur(CLES);
    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Override
    public ChiffrementNoms chiffrementNoms() {
        return chiffrement;
    }

    @Test
    void doitChiffrerLeNomSansLaisserLireLeTexte() {
        // Act
        NomProtege protege = chiffrement.proteger(LOCATAIRE, PATIENT, NOM);

        // Assert
        assertThat(Base64.getDecoder().decode(protege.nom().encodee())).asString().doesNotContain("Bélanger");
    }

    @Test
    void doitDechiffrerCeQuIlAChiffre() {
        // Arrange
        ValeurChiffree chiffree = chiffrement.chiffrer(locataire, NAS, "046454286");

        // Act
        String valeur = chiffrement.dechiffrer(locataire, NAS, chiffree);

        // Assert
        assertThat(valeur).isEqualTo("046454286");
    }

    @Test
    void doitProduireUnChiffreDifferentAChaqueFois() {
        // Act
        ValeurChiffree premier = chiffrement.chiffrer(locataire, NAS, "046454286");

        // Assert
        assertThat(premier).isNotEqualTo(chiffrement.chiffrer(locataire, NAS, "046454286"));
    }

    @Test
    void doitRefuserDeDechiffrerPourUnAutreTenant() {
        // Arrange
        ValeurChiffree chiffree = chiffrement.chiffrer(locataire, NAS, "046454286");
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrement.dechiffrer(autre, NAS, chiffree));
    }

    @Test
    void doitRefuserDeDechiffrerSousUnAutreType() {
        // Arrange
        ValeurChiffree chiffree = chiffrement.chiffrer(locataire, NAS, "046454286");
        TypeIdentifiantRef autreType = new TypeIdentifiantRef(UUID.randomUUID());

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> chiffrement.dechiffrer(locataire, autreType, chiffree));
    }

    @Test
    void doitCalculerUneEmpreinteStableDansLeTenant() {
        // Act
        Empreinte empreinte = chiffrement.empreinte(locataire, NAS, "046454286");

        // Assert
        assertThat(empreinte).isEqualTo(chiffrement.empreinte(locataire, NAS, "046454286"));
        assertThat(empreinte).isNotEqualTo(chiffrement.empreinte(new LocataireId(UUID.randomUUID()), NAS, "046454286"));
        assertThat(empreinte.encodee()).doesNotContain("046454286");
    }

    @Test
    void doitRefuserUneCleQuiNAPasTrenteDeuxOctets() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrement("Y291cnRl",
                "dGVzdC1jbGUtZW1wcmVpbnRlLTMyLW9jdGV0cy0wMDA="));
    }

    @Test
    void doitRefuserUneCleAbsente() {
        // Act & Assert
        assertThatIllegalArgumentException().isThrownBy(() -> new ProprietesChiffrement(
                "dGVzdC1jbGUtbWFpdHJlc3NlLTMyLW9jdGV0cy0wMDA=", null));
    }
}
