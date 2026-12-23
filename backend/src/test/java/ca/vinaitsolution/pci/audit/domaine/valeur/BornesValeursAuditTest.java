package ca.vinaitsolution.pci.audit.domaine.valeur;

import org.junit.jupiter.api.Test;

import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des valeurs du journal de configuration : la limite exacte est acceptée. */
class BornesValeursAuditTest {

    @Test
    void doitAccepterUnActeurDeLongueurMaximale() {
        // Act
        Modification resultat = new Modification("a".repeat(Modification.ACTEUR_MAXIMAL), new DomaineConfiguration("a.b.c"), "o",
                new TreeMap<>());

        // Assert
        assertThat(resultat).extracting(Modification::acteur).isEqualTo("a".repeat(Modification.ACTEUR_MAXIMAL));
    }

    @Test
    void doitAccepterUnObjetDeLongueurMaximale() {
        // Act
        Modification resultat = new Modification("a", new DomaineConfiguration("a.b.c"), "o".repeat(Modification.OBJET_MAXIMAL),
                new TreeMap<>());

        // Assert
        assertThat(resultat).extracting(Modification::objet).isEqualTo("o".repeat(Modification.OBJET_MAXIMAL));
    }

    @Test
    void doitAccepterUnContenuDeTailleMaximale() {
        // Arrange
        TreeMap<String, String> contenu = new TreeMap<>();
        contenu.put("c", "v".repeat(Modification.CONTENU_MAXIMAL - 1));

        // Act
        Modification resultat = new Modification("a", new DomaineConfiguration("a.b.c"), "o", contenu);

        // Assert
        assertThat(resultat).extracting(modification -> modification.contenu().get("c").length()).isEqualTo(Modification.CONTENU_MAXIMAL - 1);
    }

    @Test
    void doitAccepterUnDomaineDeCentVingtCaracteres() {
        // Arrange
        String code = "a.b." + "c".repeat(116);

        // Act
        DomaineConfiguration resultat = new DomaineConfiguration(code);

        // Assert
        assertThat(resultat).extracting(DomaineConfiguration::code).isEqualTo(code);
    }
}
