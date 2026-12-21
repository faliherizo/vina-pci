package ca.vinaitsolution.pci.mortalite.application.validator;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne de la cause du décès : 250 caractères acceptés une fois rognée. */
class BornesConstatDecesTest {

    @Test
    void doitAccepterUneCauseDeLongueurMaximale() {
        // Act
        Optional<ErreurChamp> resultat = ConstatDecesValidation.erreurCause(Optional.of("c".repeat(Cause.LONGUEUR_MAXIMALE)));

        // Assert
        assertThat(resultat).isEmpty();
    }
}
