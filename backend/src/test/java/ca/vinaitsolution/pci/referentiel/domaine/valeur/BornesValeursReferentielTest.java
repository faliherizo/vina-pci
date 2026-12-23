package ca.vinaitsolution.pci.referentiel.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes de la justification et des caractères visibles : limites exactes acceptées. */
class BornesValeursReferentielTest {

    @Test
    void doitAccepterUneJustificationDeLongueurMinimale() {
        // Act
        Justification resultat = new Justification("j".repeat(Justification.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(justification -> justification.texte().length()).isEqualTo(Justification.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUneJustificationDeLongueurMaximale() {
        // Act
        Justification resultat = new Justification("j".repeat(Justification.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(justification -> justification.texte().length()).isEqualTo(Justification.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterAucunCaractereVisible() {
        // Act
        CaracteresVisibles resultat = new CaracteresVisibles(0);

        // Assert
        assertThat(resultat).extracting(CaracteresVisibles::valeur).isEqualTo(0);
    }

    @Test
    void doitAccepterLeMaximumDeCaracteresVisibles() {
        // Act
        CaracteresVisibles resultat = new CaracteresVisibles(CaracteresVisibles.MAXIMUM);

        // Assert
        assertThat(resultat).extracting(CaracteresVisibles::valeur).isEqualTo(CaracteresVisibles.MAXIMUM);
    }
}
