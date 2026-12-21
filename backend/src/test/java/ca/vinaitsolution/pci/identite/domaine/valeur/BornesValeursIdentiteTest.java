package ca.vinaitsolution.pci.identite.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes du nom affiché : longueurs minimale et maximale acceptées. */
class BornesValeursIdentiteTest {

    @Test
    void doitAccepterUnNomDeLongueurMinimale() {
        // Act
        NomAffiche resultat = new NomAffiche("ab");

        // Assert
        assertThat(resultat).extracting(NomAffiche::valeur).isEqualTo("ab");
    }

    @Test
    void doitAccepterUnNomDeLongueurMaximale() {
        // Act
        NomAffiche resultat = new NomAffiche("n".repeat(NomAffiche.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(nom -> nom.valeur().length()).isEqualTo(NomAffiche.LONGUEUR_MAXIMALE);
    }
}
