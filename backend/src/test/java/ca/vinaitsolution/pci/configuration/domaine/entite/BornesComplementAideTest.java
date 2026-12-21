package ca.vinaitsolution.pci.configuration.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.domaine.valeur.BlocAide;
import ca.vinaitsolution.pci.configuration.domaine.valeur.CleEcran;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Borne du complément d'aide : le maximum de blocs par langue est accepté. */
class BornesComplementAideTest {

    @Test
    void doitAccepterLeMaximumDeBlocs() {
        // Arrange
        List<BlocAide> blocs = Collections.nCopies(ComplementAide.BLOCS_MAXIMAUX, new BlocAide.Paragraphe("Texte"));

        // Act
        ComplementAide resultat = new ComplementAide(new LocataireId(UUID.randomUUID()), new CleEcran("ecran.cas"),
                Map.of(ComplementAide.REFERENCE, blocs));

        // Assert
        assertThat(resultat).extracting(aide -> aide.blocs().get(ComplementAide.REFERENCE).size()).isEqualTo(ComplementAide.BLOCS_MAXIMAUX);
    }
}
