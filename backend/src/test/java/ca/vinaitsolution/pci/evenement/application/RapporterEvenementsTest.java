package ca.vinaitsolution.pci.evenement.application;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.requete.RapporterEvenementsRequete;
import ca.vinaitsolution.pci.evenement.application.requete.gestionnaire.RapporterEvenementsGestionnaire;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.application.vue.RapportEvenementsVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Rapport des événements (ST-19, règles 1 et 2) sur une mesure fixe : validation, portée, total et champ nettoyé. */
class RapporterEvenementsTest {

    private static final LocalDate DEBUT = LocalDate.parse("2026-11-01");
    /** Dénombrement complet, distinct de la somme de la répartition (3) : la répartition est bornée, le total ne l'est pas. */
    private static final long DENOMBREMENT = 250;
    private final List<CriteresRapportEvenements> demandes = new ArrayList<>();
    private boolean estDansLaPortee = true;

    private final MesureEvenements mesure = new MesureEvenements() {
        @Override
        public List<CompteValeurVue> repartition(LocataireId locataire, CriteresRapportEvenements criteres) {
            demandes.add(criteres);
            return List.of(new CompteValeurVue(Optional.of("colectomie"), 2), new CompteValeurVue(Optional.empty(), 1));
        }

        @Override
        public Page<EvenementRapporteVue> detail(LocataireId locataire, CriteresRapportEvenements criteres) {
            return new Page<>(List.of(), 1, 20, DENOMBREMENT);
        }
    };

    private final PorteeUtilisateur portee = permission -> estDansLaPortee ? Optional.empty() : Optional.of(Set.of(UUID.randomUUID()));

    /** Formulaire, champ et installation demandés. */
    private record Cible(UUID formulaire, String champ, UUID installation) {

        static Cible complete(String champ) {
            return new Cible(UUID.randomUUID(), champ, UUID.randomUUID());
        }
    }

    private Optional<RapportEvenementsVue> rapporter(Cible cible, LocalDate debut, LocalDate fin) {
        return new RapporterEvenementsGestionnaire(mesure, portee).traiter(new RapporterEvenementsRequete(new LocataireId(UUID.randomUUID()),
                cible.formulaire(), cible.champ(), cible.installation(), debut, fin, new Pagination(1, 20)));
    }

    @Test
    void doitPrendreLeTotalDuDenombrementCompletPlutotQueDeLaRepartitionBornee() {
        // Act
        Optional<RapportEvenementsVue> rapport = rapporter(Cible.complete(" type "), DEBUT, DEBUT.plusDays(29));

        // Assert
        assertThat(rapport).get().satisfies(vue -> {
            assertThat(vue.total()).isEqualTo(DENOMBREMENT);
            assertThat(vue.repartition()).hasSize(2);
        });
        assertThat(demandes).singleElement().satisfies(criteres -> assertThat(criteres.champ()).isEqualTo("type"));
    }

    @Test
    void doitNeRienRendreHorsDeLaPortee() {
        // Arrange
        estDansLaPortee = false;

        // Act
        Optional<RapportEvenementsVue> rapport = rapporter(Cible.complete("type"), DEBUT, DEBUT.plusDays(29));

        // Assert
        assertThat(rapport).isEmpty();
        assertThat(demandes).isEmpty();
    }

    @Test
    void doitExigerLeFormulaireLeChampEtLInstallation() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(new Cible(null, " ", null), DEBUT, DEBUT))
                .satisfies(refus -> assertThat(refus.erreurs()).extracting(erreur -> erreur.champ()).containsExactly("formulaireId", "champ",
                        "installationId"));
    }

    @Test
    void doitExigerUnChampPresent() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete(null), DEBUT, DEBUT))
                .satisfies(refus -> assertThat(refus.erreurs()).extracting(erreur -> erreur.champ()).containsExactly("champ"));
    }

    @Test
    void doitRefuserUnChampHorsDuFormatDesCodesDeChamp() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class)
                .isThrownBy(() -> rapporter(Cible.complete("x".repeat(41)), DEBUT, DEBUT.plusDays(29)));
    }

    @Test
    void doitRefuserUnePeriodeDePlusDe366Jours() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete("type"), DEBUT,
                DEBUT.plusDays(400))).satisfies(refus -> assertThat(refus.erreurs()).extracting(erreur -> erreur.champ()).containsExactly("periode"));
    }

    @Test
    void doitRefuserUnePeriodeDe366JoursExactement() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete("type"), DEBUT,
                DEBUT.plusDays(366))).satisfies(refus -> assertThat(refus.erreurs()).extracting(erreur -> erreur.champ()).containsExactly("periode"));
    }

    @Test
    void doitRefuserUnePeriodeInversee() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete("type"), DEBUT,
                DEBUT.minusDays(1)));
    }

    @Test
    void doitRefuserUnDebutAbsent() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete("type"), null, DEBUT));
    }

    @Test
    void doitRefuserUneFinAbsente() {
        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> rapporter(Cible.complete("type"), DEBUT, null));
    }
}
