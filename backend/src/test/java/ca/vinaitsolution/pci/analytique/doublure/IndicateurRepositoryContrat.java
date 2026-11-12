package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.analytique.domaine.entite.Indicateur;
import ca.vinaitsolution.pci.analytique.domaine.exception.CodeDejaUtilise;
import ca.vinaitsolution.pci.analytique.domaine.exception.IndicateurIntrouvable;
import ca.vinaitsolution.pci.analytique.domaine.port.IndicateurRepository;
import ca.vinaitsolution.pci.analytique.domaine.valeur.CodeIndicateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Denominateur;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Formule;
import ca.vinaitsolution.pci.analytique.domaine.valeur.Signature;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Contrat du dépôt des indicateurs, exécuté contre la doublure et contre Spring Data JPA / Hibernate (LSP, ADR 0009). */
public interface IndicateurRepositoryContrat {

    IndicateurRepository indicateurs();

    @Test
    default void doitRelireUnIndicateurDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Indicateur indicateur = AnalytiqueFabrique.indicateur(locataire, "sarm-1000");
        indicateurs().ajouter(indicateur);

        // Act
        Optional<Indicateur> relu = indicateurs().charger(locataire, indicateur.id());

        // Assert
        assertThat(relu).get().usingRecursiveComparison().isEqualTo(indicateur);
        assertThat(indicateurs().charger(new LocataireId(UUID.randomUUID()), indicateur.id())).isEmpty();
        assertThat(indicateurs().codeUtilise(locataire, new CodeIndicateur("sarm-1000"))).isTrue();
        assertThat(indicateurs().codeUtilise(new LocataireId(UUID.randomUUID()), new CodeIndicateur("sarm-1000"))).isFalse();
    }

    @Test
    default void doitConserverLaRevisionDeLaFormule() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Indicateur indicateur = AnalytiqueFabrique.indicateur(locataire, "pav-1000");
        indicateurs().ajouter(indicateur);
        indicateur.reviser(new Formule(AnalytiqueFabrique.PROGRAMME, Set.of(), new Denominateur.Exposition(AnalytiqueFabrique.VENTILATEUR),
                100), new Signature(AnalytiqueFabrique.AUTEURE, AnalytiqueFabrique.LE.plusSeconds(3600)));

        // Act
        indicateurs().mettreAJour(indicateur);

        // Assert
        assertThat(indicateurs().charger(locataire, indicateur.id())).get().usingRecursiveComparison().isEqualTo(indicateur);
    }

    @Test
    default void doitRefuserUnCodeDejaUtiliseDansLeTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        indicateurs().ajouter(AnalytiqueFabrique.indicateur(locataire, "doublon"));
        indicateurs().ajouter(AnalytiqueFabrique.indicateur(new LocataireId(UUID.randomUUID()), "doublon"));

        // Act & Assert
        assertThatExceptionOfType(CodeDejaUtilise.class).isThrownBy(() -> indicateurs().ajouter(AnalytiqueFabrique.indicateur(locataire,
                "doublon")));
    }

    @Test
    default void doitRefuserDeMettreAJourUnIndicateurInconnu() {
        // Act & Assert
        assertThatExceptionOfType(IndicateurIntrouvable.class).isThrownBy(() -> indicateurs().mettreAJour(
                AnalytiqueFabrique.indicateur(new LocataireId(UUID.randomUUID()), "absent")));
    }

    @Test
    default void doitListerLesIndicateursDuTenantParCode() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        indicateurs().ajouter(AnalytiqueFabrique.indicateur(locataire, "zeta"));
        indicateurs().ajouter(AnalytiqueFabrique.indicateur(locataire, "alpha"));
        indicateurs().ajouter(AnalytiqueFabrique.indicateur(new LocataireId(UUID.randomUUID()), "beta"));

        // Act
        List<Indicateur> liste = indicateurs().lister(locataire);

        // Assert
        assertThat(liste).extracting(indicateur -> indicateur.identite().code().valeur()).containsExactly("alpha", "zeta");
    }
}
