package ca.vinaitsolution.pci.notification.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne de l'adresse courriel : la longueur maximale est acceptée. */
class BornesAdresseCourrielTest {

    @Test
    void doitAccepterUneAdresseDeLongueurMaximale() {
        // Arrange
        String adresse = "a".repeat(64) + "@" + "d".repeat(AdresseCourriel.LONGUEUR_MAXIMALE - 64 - 1 - 3) + ".ca";

        // Act
        boolean resultat = AdresseCourriel.estValide(adresse);

        // Assert
        assertThat(resultat).isTrue();
    }
}
