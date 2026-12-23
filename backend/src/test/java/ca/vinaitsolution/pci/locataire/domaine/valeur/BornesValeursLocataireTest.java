package ca.vinaitsolution.pci.locataire.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Bornes des valeurs de la console des tenants : limites exactes acceptées. */
class BornesValeursLocataireTest {

    @Test
    void doitAccepterUnMotifDeSuspensionDeLongueurMinimale() {
        // Act
        MotifSuspension resultat = new MotifSuspension("x".repeat(MotifSuspension.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.texte().length()).isEqualTo(MotifSuspension.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUnMotifDeSuspensionDeLongueurMaximale() {
        // Act
        MotifSuspension resultat = new MotifSuspension("x".repeat(MotifSuspension.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.texte().length()).isEqualTo(MotifSuspension.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterUnMotifDeDestructionDeLongueurMinimale() {
        // Act
        MotifDestruction resultat = new MotifDestruction("x".repeat(MotifDestruction.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.texte().length()).isEqualTo(MotifDestruction.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUnMotifDeDestructionDeLongueurMaximale() {
        // Act
        MotifDestruction resultat = new MotifDestruction("x".repeat(MotifDestruction.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.texte().length()).isEqualTo(MotifDestruction.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterUnNomDOffreDeLongueurMinimale() {
        // Act
        NomOffre resultat = new NomOffre("x".repeat(NomOffre.LONGUEUR_MINIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.valeur().length()).isEqualTo(NomOffre.LONGUEUR_MINIMALE);
    }

    @Test
    void doitAccepterUnNomDOffreDeLongueurMaximale() {
        // Act
        NomOffre resultat = new NomOffre("x".repeat(NomOffre.LONGUEUR_MAXIMALE));

        // Assert
        assertThat(resultat).extracting(v -> v.valeur().length()).isEqualTo(NomOffre.LONGUEUR_MAXIMALE);
    }

    @Test
    void doitAccepterLesTauxExtremesATroisDecimales() {
        // Act
        Stream<Taux> resultat = Stream.of(new Taux(BigDecimal.ZERO), new Taux(new BigDecimal("100")), new Taux(new BigDecimal("14.975")));

        // Assert
        assertThat(resultat).extracting(Taux::pourcentage).containsExactly(new BigDecimal("0.000"), new BigDecimal("100.000"), new BigDecimal("14.975"));
    }

    @Test
    void doitAccepterUnMontantNulOuAuCent() {
        // Act
        Stream<Montant> resultat = Stream.of(Montant.saisi(BigDecimal.ZERO, "prix"), Montant.saisi(new BigDecimal("12.34"), "prix"));

        // Assert
        assertThat(resultat).extracting(Montant::valeur).containsExactly(new BigDecimal("0.00"), new BigDecimal("12.34"));
    }

    @Test
    void doitAccepterUneTaxeAuxLimites() {
        // Act
        Stream<DefinitionTaxe> resultat = Stream.of(new DefinitionTaxe("TP", new Taux(BigDecimal.ONE), 0, true),
                new DefinitionTaxe("t".repeat(100), new Taux(BigDecimal.ONE), 999, true));

        // Assert
        assertThat(resultat).extracting(DefinitionTaxe::ordre).containsExactly(0, 999);
    }

    @Test
    void doitAccepterUnPlafondEgalAuxLicencesIncluses() {
        // Act
        QuotaLicences resultat = new QuotaLicences(5, Optional.of(5));

        // Assert
        assertThat(resultat).extracting(QuotaLicences::plafond).isEqualTo(Optional.of(5));
    }

    @Test
    void doitAccepterLeMaximumDeLocatairesVises() {
        // Arrange
        Set<LocataireId> locataires = Stream.generate(() -> new LocataireId(UUID.randomUUID())).limit(CibleAvis.MAXIMUM_LOCATAIRES)
                .collect(Collectors.toSet());

        // Act
        CibleAvis resultat = CibleAvis.designes(locataires);

        // Assert
        assertThat(resultat).extracting(cible -> cible.locataires().size()).isEqualTo(CibleAvis.MAXIMUM_LOCATAIRES);
    }

    @Test
    void doitRestreindreLeTarifAuxModulesOptionnels() {
        // Arrange
        CodeModule alerte = new CodeModule("alerte");
        TarifOffre tarif = new TarifOffre(Montant.ZERO, Montant.ZERO, Map.of(alerte, new Montant(BigDecimal.TEN),
                new CodeModule("eclosion"), new Montant(BigDecimal.ONE)));

        // Act
        TarifOffre resultat = tarif.restreintA(Set.of(alerte));

        // Assert
        assertThat(resultat).extracting(TarifOffre::modules).isEqualTo(Map.of(alerte, new Montant(BigDecimal.TEN)));
    }
}
