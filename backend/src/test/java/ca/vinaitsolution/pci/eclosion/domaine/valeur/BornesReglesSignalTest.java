package ca.vinaitsolution.pci.eclosion.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des règles de signal et du rattachement : limites exactes acceptées. */
class BornesReglesSignalTest {

    @Test
    void doitAccepterLesSeuilsExtremes() {
        // Act
        List<Boolean> resultat = List.of(RegleSignal.estSeuilValide(RegleSignal.SEUIL_MINIMAL),
                RegleSignal.estSeuilValide(RegleSignal.SEUIL_MAXIMAL));

        // Assert
        assertThat(resultat).containsOnly(true);
    }

    @Test
    void doitAccepterLesFenetresExtremes() {
        // Act
        List<Boolean> resultat = List.of(RegleSignal.estFenetreValide(1), RegleSignal.estFenetreValide(RegleSignal.FENETRE_MAXIMALE));

        // Assert
        assertThat(resultat).containsOnly(true);
    }

    @Test
    void doitAccepterUneJustificationDeLongueurMaximale() {
        // Act
        Rattachement resultat = new Rattachement(new CasRef(UUID.randomUUID()), "j".repeat(Rattachement.LONGUEUR_MAXIMALE),
                new Signature(new Acteur("conseillere-1"), Instant.EPOCH));

        // Assert
        assertThat(resultat).extracting(rattachement -> rattachement.justification().length()).isEqualTo(Rattachement.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterLeMaximumDeRegles() {
        // Arrange
        List<RegleSignal> regles = Stream.generate(() -> new RegleSignal(new ValeurRef(UUID.randomUUID()), RegleSignal.SEUIL_MINIMAL, 1))
                .limit(ReglesSignal.MAXIMUM).toList();

        // Act
        ReglesSignal resultat = new ReglesSignal(regles);

        // Assert
        assertThat(resultat).extracting(lot -> lot.regles().size()).isEqualTo(ReglesSignal.MAXIMUM);
    }
}
