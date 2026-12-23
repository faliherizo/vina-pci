package ca.vinaitsolution.pci.incident.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des personnes touchées : zéro, et autant au Québec que de personnes concernées. */
class BornesPersonnesTest {

    @Test
    void doitAccepterAucunePersonne() {
        // Act
        Rubriques.Personnes resultat = new Rubriques.Personnes(0, 0);

        // Assert
        assertThat(resultat).extracting(Rubriques.Personnes::concernees).isEqualTo(0L);
    }

    @Test
    void doitAccepterToutesLesPersonnesAuQuebec() {
        // Act
        Rubriques.Personnes resultat = new Rubriques.Personnes(7, 7);

        // Assert
        assertThat(resultat).extracting(Rubriques.Personnes::auQuebec).isEqualTo(7L);
    }
}
