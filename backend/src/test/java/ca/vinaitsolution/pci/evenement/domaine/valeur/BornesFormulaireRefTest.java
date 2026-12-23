package ca.vinaitsolution.pci.evenement.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne de la référence de formulaire : la version 1 est la première admise. */
class BornesFormulaireRefTest {

    @Test
    void doitAccepterLaPremiereVersion() {
        // Act
        FormulaireRef resultat = new FormulaireRef(UUID.randomUUID(), 1);

        // Assert
        assertThat(resultat).extracting(FormulaireRef::version).isEqualTo(1);
    }
}
