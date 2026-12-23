package ca.vinaitsolution.pci.locataire.infrastructure.export;

import ca.vinaitsolution.pci.locataire.infrastructure.export.adaptateur.LignesPrefacturesAdaptateur;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticMessageSource;

import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/** Entêtes de l'export des préfactures : une colonne traduite par champ, dans l'ordre ; le code sert de repli sans traduction. */
class LignesPrefacturesAdaptateurTest {

    @Test
    void doitTraduireChaqueEnteteDansLOrdreDesColonnes() {
        // Arrange
        StaticMessageSource messages = new StaticMessageSource();
        messages.addMessage("locataire.prefacture.export.code", Locale.getDefault(), "Code du tenant");
        messages.addMessage("locataire.prefacture.export.montant", Locale.getDefault(), "Montant");

        // Act
        List<String> entetes = new LignesPrefacturesAdaptateur(messages).entetes();

        // Assert
        assertThat(entetes).hasSize(8).startsWith("Code du tenant", "locataire.prefacture.export.nom").endsWith("Montant");
    }
}
