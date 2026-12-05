package ca.vinaitsolution.pci.analytique.application;

import ca.vinaitsolution.pci.analytique.application.commande.CreerIndicateurCommande;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurRequete;
import ca.vinaitsolution.pci.analytique.application.requete.CalculerIndicateurVentileRequete;
import ca.vinaitsolution.pci.analytique.application.vue.LigneVentileeVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatIndicateurVue;
import ca.vinaitsolution.pci.analytique.application.vue.ResultatVentileVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieFormuleVue;
import ca.vinaitsolution.pci.analytique.application.vue.SaisieIndicateurVue;
import ca.vinaitsolution.pci.analytique.domaine.exception.VentilationImpossible;
import ca.vinaitsolution.pci.analytique.domaine.valeur.IndicateurId;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Signature;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.application.vue.CasListeVue;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Taux d'ISO ventilés par intervention (ST-21, ADR 0033) : chirurgien (CA-2) nommé par le catalogue du tenant, code seul s'il en est
 * absent (ST-37), fenêtre de 30 jours (CA-3), dénominateur exigé (CA-4).
 */
class VentilationInterventionsAnalytiqueTest {

    private static final Acteur CONSEILLERE = new Acteur("conseillere-1");
    private static final Optional<LocalDate> DEBUT = Optional.of(LocalDate.parse("2026-03-01"));
    private static final Optional<LocalDate> FIN = Optional.of(LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final MontageAnalytique montage = new MontageAnalytique();

    @Test
    void doitVentilerLeTauxDISOParChirurgienSurSesInterventions() {
        // Arrange
        IndicateurId id = creer(parIntervention());
        UUID catalogue = montage.chirurgiens.catalogue("chirurgiens");
        montage.chirurgiens.designer(ChirurgiensGestionnaire.ROLE, catalogue);
        montage.chirurgiens.valeur(catalogue, "C200", "Dr Lavoie", true);
        intervention(UUID.randomUUID(), "2026-03-02", "C100");
        intervention(UUID.randomUUID(), "2026-03-04", "C100");
        UUID opere = UUID.randomUUID();
        intervention(opere, "2026-03-06", "C200");
        cas(opere, LocalDate.parse("2026-03-16"));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "CHIRURGIEN"));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.axe()).isEqualTo("CHIRURGIEN");
            assertThat(vue.nonAttribues()).isZero();
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle(), LigneVentileeVue::calcul).containsExactly(
                    tuple("C100", new ResultatIndicateurVue.Calcul(0, 2, Optional.of(new BigDecimal("0.00")))),
                    tuple("C200", new ResultatIndicateurVue.Calcul(1, 1, Optional.of(new BigDecimal("100.00")))));
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().nom()).containsExactly(Optional.empty(), Optional.of("Dr Lavoie"));
        });
    }

    @Test
    void doitCompterNonAttribueUnCasAuDelaDeLaFenetreDeTrenteJours() {
        // Arrange
        IndicateurId id = creer(parIntervention());
        UUID opere = UUID.randomUUID();
        intervention(opere, "2026-03-01", "C100");
        cas(opere, LocalDate.parse("2026-03-31").plusDays(0));
        cas(UUID.randomUUID(), LocalDate.parse("2026-03-20"));

        // Act
        Optional<ResultatVentileVue> resultat = montage.ventilation().traiter(requete(id, "TYPE_CHIRURGIE"));

        // Assert
        assertThat(resultat).get().satisfies(vue -> {
            assertThat(vue.nonAttribues()).isEqualTo(1);
            assertThat(vue.lignes()).extracting(ligne -> ligne.valeur().cle()).containsExactly("HANCHE");
            assertThat(vue.lignes().getFirst().calcul().numerateur()).isEqualTo(1);
        });
    }

    @Test
    void doitRefuserDeVentilerParInterventionUnIndicateurRapporteAuxPatientsJours() {
        // Arrange
        IndicateurId id = creer(montage.formule());

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "CHIRURGIEN")))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.DENOMINATEUR_INTERVENTION);
    }

    @Test
    void doitRefuserDeVentilerParSejourUnIndicateurRapporteAuxInterventions() {
        // Arrange
        IndicateurId id = creer(parIntervention());

        // Act & Assert
        assertThatExceptionOfType(VentilationImpossible.class)
                .isThrownBy(() -> montage.ventilation().traiter(requete(id, "SPECIALITE")))
                .extracting(VentilationImpossible::code).isEqualTo(VentilationImpossible.DENOMINATEUR);
    }

    private SaisieFormuleVue parIntervention() {
        return new SaisieFormuleVue(Optional.of(montage.programme), Set.of(montage.confirme), Optional.of("EXPOSITION"),
                Optional.of(montage.ventilateur), Optional.of(100));
    }

    private IndicateurId creer(SaisieFormuleVue formule) {
        return montage.creation(montage.memoire).traiter(new CreerIndicateurCommande(locataire,
                new SaisieIndicateurVue(Optional.of("iso-100"), Map.of("fr-CA", "ISO"), formule), CONSEILLERE));
    }

    private CalculerIndicateurVentileRequete requete(IndicateurId id, String axe) {
        return new CalculerIndicateurVentileRequete(new CalculerIndicateurRequete(locataire, id.valeur(), Optional.of(montage.hull), DEBUT, FIN),
                Optional.of(axe), Optional.empty());
    }

    private void intervention(UUID patient, String jour, String chirurgien) {
        Exposition exposition = Exposition.declarer(new Exposition.Identite(new ExpositionId(UUID.randomUUID()), locataire),
                new Exposition.Declaration(new PatientRef(patient), new ValeurRef(montage.ventilateur), new InstallationRef(montage.hull),
                        LocalDate.parse(jour).atTime(8, 0), new Exposition.Origine(Provenance.SAISIE,
                        new Signature(CONSEILLERE, Instant.parse("2026-03-01T12:00:00Z")))));
        exposition.preciser(new PrecisionsIntervention(Optional.of(new PrecisionsIntervention.Chirurgien(chirurgien)),
                Optional.of("HANCHE")));
        montage.interventions.ajouter(exposition);
    }

    private void cas(UUID patient, LocalDate debut) {
        montage.voisins.cas(new CasListeVue(UUID.randomUUID(), patient, Optional.of(montage.hull), debut, Optional.of(montage.confirme)));
    }
}
