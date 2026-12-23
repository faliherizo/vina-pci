package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.commande.gestionnaire.AttributionInterventionsGestionnaire;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/** Taux ventilé par pathogène (ST-24, H-1 à H-4) : organismes du résultat déclencheur, dénominateur global, cas déclaré non attribué. */
class VentilationPathogenesAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();
    private final UUID sarm = UUID.randomUUID();
    private final UUID ecoli = UUID.randomUUID();

    @BeforeEach
    void designerLeCatalogueDesOrganismes() {
        UUID organismes = montage.catalogues.catalogue("organismes");
        montage.catalogues.valeur(organismes, sarm, true);
        montage.catalogues.laboratoire(organismes, UUID.randomUUID());
        montage.voisins.denominateurs(200, montage.ventilateur.toString(), 0);
    }

    @Test
    void doitCompterChaqueCasSousChaqueOrganismeSurLeDenominateurGlobal() {
        // Arrange
        IndicateurId id = creer();
        cas(List.of(sarm));
        cas(List.of(sarm, ecoli));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("PATHOGENE");
            assertThat(vue.nonAttribues()).isZero();
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle(), LigneVentileeVue::calcul).containsExactlyInAnyOrder(
                    tuple(sarm.toString(), new ResultatIndicateurVue.Calcul(2, 200, Optional.of(new BigDecimal("10.00")))),
                    tuple(ecoli.toString(), new ResultatIndicateurVue.Calcul(1, 200, Optional.of(new BigDecimal("5.00")))));
        });
    }

    @Test
    void doitNommerLOrganismeDuCatalogueEtGarderLIdentifiantDUnInconnu() {
        // Arrange
        IndicateurId id = creer();
        cas(List.of(sarm, ecoli));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id));

        // Assert
        assertThat(resultat).get().extracting(ResultatVentileVue::lignes).satisfies(lignes -> assertThat(lignes)
                .extracting(ligne -> ligne.valeur().cle(), ligne -> ligne.valeur().code(), ligne -> ligne.valeur().libelles())
                .containsExactlyInAnyOrder(tuple(sarm.toString(), "V", Map.of("fr-CA", "V")), tuple(ecoli.toString(), ecoli.toString(), Map.of())));
    }

    @Test
    void doitCompterNonAttribuesLeCasDeclareEtLeCasSansOrganisme() {
        // Arrange
        IndicateurId id = creer();
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), UUID.randomUUID(), Optional.of(montage.hull), LocalDate.parse("2026-03-10"),
                Optional.of(montage.confirme)));
        cas(List.of());

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.nonAttribues()).isEqualTo(2);
            assertThat(vue.lignes()).isEmpty();
        });
    }

    @Test
    void doitVentilerAuPlafondExactDeCas() {
        // Arrange
        IndicateurId id = creer();
        IntStream.range(0, AttributionInterventionsGestionnaire.CAS_MAXIMAUX).forEach(rang -> montage.voisins.cas(new CasListeVue(
                UUID.randomUUID(), UUID.randomUUID(), Optional.of(montage.hull), LocalDate.parse("2026-03-10"), Optional.of(montage.confirme))));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id));

        // Assert
        assertThat(resultat).isPresent();
    }

    @Test
    void doitRefuserAuDelaDuPlafondDeCas() {
        // Arrange
        IndicateurId id = creer();
        IntStream.rangeClosed(0, AttributionInterventionsGestionnaire.CAS_MAXIMAUX).forEach(rang -> montage.voisins.cas(new CasListeVue(
                UUID.randomUUID(), UUID.randomUUID(), Optional.of(montage.hull), LocalDate.parse("2026-03-10"), Optional.of(montage.confirme))));

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class).isThrownBy(() -> montage.ventilation().traiter(requete(id)))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.TROP_DE_CAS);
    }

    @Test
    void doitTaireLesLibellesSansCatalogueDesOrganismesDesigne() {
        // Arrange
        MontageAnalytique sansCatalogue = new MontageAnalytique();
        sansCatalogue.voisins.denominateurs(200, sansCatalogue.ventilateur.toString(), 0);
        IndicateurId id = sansCatalogue.creation(sansCatalogue.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("bac-1000"), Map.of("fr-CA", "Bactériémies"), sansCatalogue.formule()), CONSEILLERE));
        UUID casId = UUID.randomUUID();
        UUID resultat = UUID.randomUUID();
        sansCatalogue.voisins.cas(new CasListeVue(casId, UUID.randomUUID(), Optional.of(sansCatalogue.hull), LocalDate.parse("2026-03-10"),
                Optional.of(sansCatalogue.confirme)));
        sansCatalogue.voisins.resultatDuCas(casId, resultat);
        sansCatalogue.catalogues.historique(new ResultatHistoriqueVue(resultat, UUID.randomUUID(), Optional.empty(), UUID.randomUUID(),
                List.of(sarm), LocalDateTime.parse("2026-03-09T08:00:00")));

        // Act
        Optional<ResultatVentileVue> vue = sansCatalogue.ventilation().traiter(new CalculerIndicateurVentileRequete(
                new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(sansCatalogue.hull), DEBUT, FIN), Optional.of("PATHOGENE"),
                Optional.empty()));

        // Assert
        assertThat(vue).get().extracting(resultatVentile -> resultatVentile.lignes().getFirst().valeur().code()).isEqualTo(sarm.toString());
    }

    private IndicateurId creer() {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("bac-1000"), Map.of("fr-CA", "Bactériémies"), montage.formule()), CONSEILLERE));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(montage.hull), DEBUT, FIN),
                Optional.of("PATHOGENE"), Optional.empty());
    }

    /** Cas détecté sur un résultat portant ces organismes. */
    private void cas(List<UUID> organismes) {
        UUID casId = UUID.randomUUID();
        UUID resultat = UUID.randomUUID();
        montage.voisins.cas(new CasListeVue(casId, UUID.randomUUID(), Optional.of(montage.hull), LocalDate.parse("2026-03-10"),
                Optional.of(montage.confirme)));
        montage.voisins.resultatDuCas(casId, resultat);
        montage.catalogues.historique(new ResultatHistoriqueVue(resultat, UUID.randomUUID(), Optional.empty(), UUID.randomUUID(), organismes,
                LocalDateTime.parse("2026-03-09T08:00:00")));
    }
}
