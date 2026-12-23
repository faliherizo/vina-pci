package ca.vinaitsolution.pci.configuration.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des champs, versions et blocs d'aide : limites exactes acceptées. */
class BornesFormulairesTest {

    @Test
    void doitAccepterUneLongueurMaximaleDUnCaractere() {
        // Act
        boolean resultat = ChampFormulaire.estCoherent(TypeChamp.TEXTE, new ContraintesChamp(Optional.of(1), Optional.empty(), Optional.empty(),
                Optional.empty()));

        // Assert
        assertThat(resultat).isTrue();
    }

    @Test
    void doitAccepterLaLongueurMaximaleAdmise() {
        // Act
        boolean resultat = ChampFormulaire.estCoherent(TypeChamp.TEXTE, new ContraintesChamp(Optional.of(ChampFormulaire.LONGUEUR_MAXIMALE),
                Optional.empty(), Optional.empty(), Optional.empty()));

        // Assert
        assertThat(resultat).isTrue();
    }

    @Test
    void doitAccepterUnMinimumEgalAuMaximum() {
        // Act
        boolean resultat = ChampFormulaire.estCoherent(TypeChamp.NOMBRE, new ContraintesChamp(Optional.empty(), Optional.of(BigDecimal.TEN),
                Optional.of(BigDecimal.TEN), Optional.empty()));

        // Assert
        assertThat(resultat).isTrue();
    }

    @Test
    void doitAccepterLeMaximumDeChamps() {
        // Arrange
        List<ChampFormulaire> champs = IntStream.range(0, VersionFormulaire.CHAMPS_MAXIMUM)
                .mapToObj(rang -> new ChampFormulaire("c" + rang, Map.of("fr-CA", "Champ"), TypeChamp.BOOLEEN, false, ContraintesChamp.AUCUNE)).toList();

        // Act
        VersionFormulaire resultat = new VersionFormulaire(1, champs, new Signature(new Acteur("pilote-1"), Instant.EPOCH), Optional.empty());

        // Assert
        assertThat(resultat).extracting(version -> version.champs().size()).isEqualTo(VersionFormulaire.CHAMPS_MAXIMUM);
    }

    @Test
    void doitAccepterUnParagrapheDeLongueurMaximale() {
        // Act
        boolean resultat = new BlocAide.Paragraphe("t".repeat(BlocAide.TEXTE_MAXIMAL)).estValide();

        // Assert
        assertThat(resultat).isTrue();
    }

    @Test
    void doitAccepterUnLibelleDeLienDeLongueurMaximale() {
        // Act
        boolean resultat = new BlocAide.Lien("l".repeat(BlocAide.LIBELLE_MAXIMAL), "/aide").aUnLibelleValide();

        // Assert
        assertThat(resultat).isTrue();
    }
}
