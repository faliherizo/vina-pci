package ca.vinaitsolution.pci.audit.domaine.entite;

import ca.vinaitsolution.pci.audit.domaine.valeur.DomaineConfiguration;
import ca.vinaitsolution.pci.audit.domaine.valeur.Modification;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/** Texte canonique empreinté : le contenu est écrit chemin=valeur, une entrée par ligne. */
class TexteEntreeJournalTest {

    @Test
    void doitEcrireLeContenuCheminEgalValeur() {
        // Arrange
        TreeMap<String, String> contenu = new TreeMap<>();
        contenu.put("seuil", "3");
        contenu.put("fenetre", "7");
        Modification modification = new Modification("pilote-1", new DomaineConfiguration("a.b.c"), "objet", contenu);

        // Act
        String resultat = EntreeJournalConfiguration.texte("0", 1, new EntreeJournalConfiguration.Contexte(Instant.EPOCH, modification, 2));

        // Assert
        assertThat(resultat).endsWith("\n2\nfenetre=7\nseuil=3");
    }
}
