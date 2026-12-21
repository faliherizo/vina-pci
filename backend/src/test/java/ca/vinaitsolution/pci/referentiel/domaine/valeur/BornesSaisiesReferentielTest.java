package ca.vinaitsolution.pci.referentiel.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des libellés et des valeurs saisies : longueurs maximales acceptées. */
class BornesSaisiesReferentielTest {

    @Test
    void doitAccepterUnLibelleDeLongueurMaximale() {
        // Act
        Libelles resultat = new Libelles(Map.of(Libelles.LANGUE_REFERENCE, "l".repeat(Libelles.LONGUEUR_MAXIMALE)));

        // Assert
        assertThat(resultat).extracting(libelles -> libelles.parLangue().get(Libelles.LANGUE_REFERENCE).length()).isEqualTo(Libelles.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterUneValeurDeLongueurMaximale() {
        // Act
        ValeurSaisie resultat = new ValeurSaisie("V".repeat(ValeurSaisie.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(valeur -> valeur.normalisee().length()).isEqualTo(ValeurSaisie.LONGUEUR_MAXIMALE);
    }
}
