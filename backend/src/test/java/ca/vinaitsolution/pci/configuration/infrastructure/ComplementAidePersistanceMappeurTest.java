package ca.vinaitsolution.pci.configuration.infrastructure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.infrastructure.persistance.jpa.ComplementAideJpa;
import ca.vinaitsolution.pci.configuration.infrastructure.persistance.mappeur.ComplementAidePersistanceMappeur;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

/** Lecture des blocs stockés (MT-11) : un type inconnu est une corruption signalée, jamais un paragraphe deviné. */
class ComplementAidePersistanceMappeurTest {

    @Test
    void doitSignalerUnTypeDeBlocStockeInconnu() {
        // Arrange
        UUID locataire = UUID.randomUUID();
        ComplementAideJpa jpa = new ComplementAideJpa(new ComplementAideJpa.Cle(locataire, "cas"),
                "{\"fr-CA\": [{\"type\": \"IMAGE\", \"texte\": \"x\"}]}");
        ComplementAidePersistanceMappeur mappeur = new ComplementAidePersistanceMappeur(JsonMapper.builder().build());

        // Act & Assert
        assertThatIllegalStateException().isThrownBy(() -> mappeur.complement(new LocataireId(locataire), jpa))
                .withMessageContaining("IMAGE");
    }
}
