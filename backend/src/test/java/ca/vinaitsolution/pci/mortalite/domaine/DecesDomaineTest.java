package ca.vinaitsolution.pci.mortalite.domaine;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.exception.DecesDejaRetire;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PermissionMortalite;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Décès (ST-22) : retrait unique (règle 2, H-2), cause bornée et masquée (H-4), imputabilité (H-3). */
class DecesDomaineTest {

    @Test
    void doitNePlusEtreActifUneFoisRetire() {
        // Arrange
        Deces deces = MortaliteFabrique.deces(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.parse("2026-10-20"));

        // Act
        deces.retirer(MortaliteFabrique.CONSEILLERE);

        // Assert
        assertThat(deces.estActif()).isFalse();
        assertThat(deces.retrait()).contains(MortaliteFabrique.CONSEILLERE);
    }

    @Test
    void doitRefuserUnSecondRetrait() {
        // Arrange
        Deces deces = MortaliteFabrique.deces(new LocataireId(UUID.randomUUID()), UUID.randomUUID(), UUID.randomUUID(),
                LocalDate.parse("2026-10-20"));
        deces.retirer(MortaliteFabrique.CONSEILLERE);

        // Act & Assert
        assertThatThrownBy(() -> deces.retirer(MortaliteFabrique.CONSEILLERE)).isInstanceOf(DecesDejaRetire.class)
                .hasMessageContaining(DecesDejaRetire.CODE);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "   "})
    void doitExigerUneCause(String texte) {
        // Act & Assert
        assertThatThrownBy(() -> new Cause(texte)).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("cause", Cause.REQUISE)));
    }

    @Test
    void doitBornerLaCauseApresAvoirRetireLesEspaces() {
        // Arrange
        String limite = "x".repeat(Cause.LONGUEUR_MAXIMALE);

        // Act
        Cause cause = new Cause("  " + limite + "  ");

        // Assert
        assertThat(cause.texte()).isEqualTo(limite);
        assertThat(cause.toString()).isEqualTo("Cause[***]");
        assertThatThrownBy(() -> new Cause(limite + "y")).isInstanceOfSatisfying(ValidationEchouee.class, erreur ->
                assertThat(erreur.erreurs()).containsExactly(new ErreurChamp("cause", Cause.TROP_LONGUE)));
    }

    @Test
    void doitReconnaitreLesImputabilitesParLeurNomExact() {
        // Act
        var attribuable = Imputabilite.parNom("ATTRIBUABLE");

        // Assert
        assertThat(attribuable).contains(Imputabilite.ATTRIBUABLE);
        assertThat(Imputabilite.parNom("attribuable")).isEmpty();
        assertThat(PermissionMortalite.DECLARER.code()).isEqualTo("mortalite.declarer");
    }
}
