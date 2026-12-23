package ca.vinaitsolution.pci.patient.domaine.valeur;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des motifs de démasquage et de défusion : longueurs minimale et maximale acceptées. */
class BornesMotifsPatientTest {

    @Test
    void doitAccepterUnMotifDeConsultationDeLongueurMinimale() {
        // Act
        MotifConsultation resultat = new MotifConsultation("m".repeat(MotifConsultation.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(motif -> motif.texte().length()).isEqualTo(MotifConsultation.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUnMotifDeConsultationDeLongueurMaximale() {
        // Act
        MotifConsultation resultat = new MotifConsultation("m".repeat(MotifConsultation.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(motif -> motif.texte().length()).isEqualTo(MotifConsultation.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterUnMotifDeDefusionDeLongueurMinimale() {
        // Act
        MotifDefusion resultat = new MotifDefusion("m".repeat(MotifDefusion.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(motif -> motif.texte().length()).isEqualTo(MotifDefusion.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUnMotifDeDefusionDeLongueurMaximale() {
        // Act
        MotifDefusion resultat = new MotifDefusion("m".repeat(MotifDefusion.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(motif -> motif.texte().length()).isEqualTo(MotifDefusion.LONGUEUR_MAXIMALE);
    }
}
