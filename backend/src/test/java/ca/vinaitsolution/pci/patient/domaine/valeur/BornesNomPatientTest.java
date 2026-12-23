package ca.vinaitsolution.pci.patient.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne du nom du patient et masquage des valeurs sensibles dans leur représentation textuelle. */
class BornesNomPatientTest {

    @Test
    void doitAccepterUnNomDeLongueurMaximale() {
        // Act
        NomPatient resultat = new NomPatient("n".repeat(NomPatient.LONGUEUR_MAXIMALE), "p".repeat(NomPatient.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(nom -> nom.nom().length(), nom -> nom.prenom().length())
                .containsExactly(NomPatient.LONGUEUR_MAXIMALE, NomPatient.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitMasquerUneValeurChiffree() {
        // Act
        String resultat = new ValeurChiffree("secret").toString();

        // Assert
        assertThat(resultat).isEqualTo("ValeurChiffree[***]");
    }

    @Test
    void doitMasquerUneEmpreinte() {
        // Act
        String resultat = new Empreinte("secret").toString();

        // Assert
        assertThat(resultat).isEqualTo("Empreinte[***]");
    }
}
