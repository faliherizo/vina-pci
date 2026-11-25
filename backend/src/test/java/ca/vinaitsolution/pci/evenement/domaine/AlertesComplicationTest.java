package ca.vinaitsolution.pci.evenement.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Formulaires d'alerte de complication (ST-23, H-2, H-6). */
class AlertesComplicationTest {

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Test
    void doitDeclencherPourUnFormulaireDesigne() {
        // Arrange
        FormulaireId designe = new FormulaireId(UUID.randomUUID());
        AlertesComplication alertes = new AlertesComplication(locataire, Set.of(designe));

        // Act
        boolean declenche = alertes.declenche(designe);

        // Assert
        assertThat(declenche).isTrue();
        assertThat(alertes.declenche(new FormulaireId(UUID.randomUUID()))).isFalse();
    }

    @Test
    void doitNeRienDeclencherParDefaut() {
        // Act
        AlertesComplication alertes = AlertesComplication.aucune(locataire);

        // Assert
        assertThat(alertes.formulaires()).isEmpty();
    }

    @Test
    void doitAccepterVingtFormulaires() {
        // Act
        AlertesComplication alertes = new AlertesComplication(locataire, formulaires(AlertesComplication.MAXIMUM));

        // Assert
        assertThat(alertes.formulaires()).hasSize(20);
    }

    @Test
    void doitRefuserUnVingtEtUniemeFormulaire() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> new AlertesComplication(locataire, formulaires(AlertesComplication.MAXIMUM + 1)))
                .extracting(ValidationEchouee::erreurs)
                .isEqualTo(List.of(new ErreurChamp("formulaires", AlertesComplication.TROP_DE_FORMULAIRES)));
    }

    private static Set<FormulaireId> formulaires(int nombre) {
        return Stream.generate(() -> new FormulaireId(UUID.randomUUID())).limit(nombre).collect(Collectors.toSet());
    }
}
