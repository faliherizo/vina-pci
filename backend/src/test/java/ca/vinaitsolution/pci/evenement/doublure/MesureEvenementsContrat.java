package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.application.critere.CriteresRapportEvenements;
import ca.vinaitsolution.pci.evenement.application.port.MesureEvenements;
import ca.vinaitsolution.pci.evenement.application.vue.CompteValeurVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.EvenementPatient;
import ca.vinaitsolution.pci.evenement.domaine.port.EvenementRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.EvenementId;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.evenement.domaine.valeur.Signature;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port {@link MesureEvenements} (ST-19), exécuté contre la doublure et contre l'adaptateur PostgreSQL (LSP) : événements
 * retenus (tenant, formulaire toutes versions, installation, jours bornes incluses), ordre de la répartition et du détail, plafond.
 */
public interface MesureEvenementsContrat {

    UUID FORMULAIRE = UUID.fromString("5d1c0000-0000-4000-8000-000000000019");
    UUID HULL = UUID.fromString("5d1c0000-0000-4000-8000-0000000000a1");
    String CHAMP = "issue";

    EvenementRepository evenements();

    MesureEvenements mesure();

    /** Événement du formulaire de référence (version 1) à l'installation de Hull. */
    static EvenementPatient evenement(LocataireId locataire, String moment, Map<String, String> valeurs) {
        return evenement(new EvenementId(UUID.randomUUID()), locataire, new Origine(new FormulaireRef(FORMULAIRE, 1), HULL, moment), valeurs);
    }

    static EvenementPatient evenement(EvenementId id, LocataireId locataire, Origine origine, Map<String, String> valeurs) {
        return new EvenementPatient(id, locataire, new EvenementPatient.Contexte(new PatientRef(UUID.randomUUID()), origine.formulaire(),
                new InstallationRef(origine.installation()), LocalDateTime.parse(origine.moment())), valeurs,
                new Signature(new Acteur("conseillere-1"), Instant.parse("2026-11-12T13:00:00Z")));
    }

    static CriteresRapportEvenements octobre(Pagination pagination) {
        return new CriteresRapportEvenements(FORMULAIRE, CHAMP, HULL, LocalDate.parse("2026-10-01"), LocalDate.parse("2026-10-31"), pagination);
    }

    /** Formulaire (et version), installation et moment d'un événement. */
    record Origine(FormulaireRef formulaire, UUID installation, String moment) {
    }

    @Test
    default void doitRepartirLesEvenementsRetenusDuPlusFrequentAuMoinsFrequent() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        evenements().ajouter(evenement(locataire, "2026-10-01T00:00", Map.of(CHAMP, "colectomie")));
        evenements().ajouter(evenement(locataire, "2026-10-31T23:59", Map.of(CHAMP, "colectomie")));
        evenements().ajouter(evenement(new EvenementId(UUID.randomUUID()), locataire,
                new Origine(new FormulaireRef(FORMULAIRE, 2), HULL, "2026-10-15T08:00"), Map.of(CHAMP, "colectomie")));
        evenements().ajouter(evenement(locataire, "2026-10-12T08:00", Map.of(CHAMP, "deces")));
        evenements().ajouter(evenement(locataire, "2026-10-13T08:00", Map.of(CHAMP, "abces")));
        evenements().ajouter(evenement(locataire, "2026-10-14T08:00", Map.of("note", "sans issue")));
        evenements().ajouter(evenement(locataire, "2026-11-01T00:00", Map.of(CHAMP, "deces")));
        evenements().ajouter(evenement(locataire, "2026-09-30T23:59", Map.of(CHAMP, "deces")));
        evenements().ajouter(evenement(new LocataireId(UUID.randomUUID()), "2026-10-12T08:00", Map.of(CHAMP, "deces")));
        evenements().ajouter(evenement(new EvenementId(UUID.randomUUID()), locataire,
                new Origine(new FormulaireRef(UUID.randomUUID(), 1), HULL, "2026-10-12T08:00"), Map.of(CHAMP, "deces")));
        evenements().ajouter(evenement(new EvenementId(UUID.randomUUID()), locataire,
                new Origine(new FormulaireRef(FORMULAIRE, 1), UUID.randomUUID(), "2026-10-12T08:00"), Map.of(CHAMP, "deces")));

        // Act
        List<CompteValeurVue> repartition = mesure().repartition(locataire, octobre(new Pagination(1, 20)));

        // Assert
        assertThat(repartition).containsExactly(new CompteValeurVue(Optional.of("colectomie"), 3), new CompteValeurVue(Optional.of("abces"), 1),
                new CompteValeurVue(Optional.of("deces"), 1), new CompteValeurVue(Optional.empty(), 1));
    }

    @Test
    default void doitDetaillerDuPlusRecentAuPlusAncienAvecLeTotalDuRapport() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        EvenementPatient ancien = evenement(locataire, "2026-10-02T08:00", Map.of(CHAMP, "deces"));
        EvenementPatient median = evenement(locataire, "2026-10-10T08:00", Map.of("note", "sans issue"));
        EvenementPatient recent = evenement(locataire, "2026-10-20T08:00", Map.of(CHAMP, "colectomie"));
        List.of(ancien, recent, median).forEach(evenements()::ajouter);

        // Act
        Page<EvenementRapporteVue> page = mesure().detail(locataire, octobre(new Pagination(1, 2)));

        // Assert
        assertThat(page.total()).isEqualTo(3);
        assertThat(page.elements()).containsExactly(
                new EvenementRapporteVue(recent.id().valeur(), recent.contexte().patient().valeur(), HULL,
                        LocalDateTime.parse("2026-10-20T08:00"), Optional.of("colectomie")),
                new EvenementRapporteVue(median.id().valeur(), median.contexte().patient().valeur(), HULL,
                        LocalDateTime.parse("2026-10-10T08:00"), Optional.empty()));
    }

    @Test
    default void doitDepartagerDesEvenementsSimultanesSelonLOrdreDesIdentifiantsDeLaBase() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        EvenementId premierBitLeve = new EvenementId(UUID.fromString("f0000000-0000-4000-8000-000000000001"));
        EvenementId premierBitBaisse = new EvenementId(UUID.fromString("10000000-0000-4000-8000-000000000001"));
        Origine simultane = new Origine(new FormulaireRef(FORMULAIRE, 1), HULL, "2026-10-10T08:00");
        evenements().ajouter(evenement(premierBitLeve, locataire, simultane, Map.of()));
        evenements().ajouter(evenement(premierBitBaisse, locataire, simultane, Map.of()));

        // Act
        Page<EvenementRapporteVue> page = mesure().detail(locataire, octobre(new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).extracting(EvenementRapporteVue::evenement).containsExactly(premierBitBaisse.valeur(), premierBitLeve.valeur());
    }

    @Test
    default void doitPlafonnerLaRepartitionAuxValeursLesPlusFrequentes() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        IntStream.rangeClosed(0, MesureEvenements.VALEURS_MAXIMALES).forEach(rang ->
                evenements().ajouter(evenement(locataire, "2026-10-10T08:00", Map.of(CHAMP, "v%03d".formatted(rang)))));
        evenements().ajouter(evenement(locataire, "2026-10-11T08:00", Map.of(CHAMP, "v200")));

        // Act
        List<CompteValeurVue> repartition = mesure().repartition(locataire, octobre(new Pagination(1, 20)));

        // Assert
        assertThat(repartition).hasSize(MesureEvenements.VALEURS_MAXIMALES);
        assertThat(repartition.getFirst()).isEqualTo(new CompteValeurVue(Optional.of("v200"), 2));
        assertThat(repartition.getLast()).isEqualTo(new CompteValeurVue(Optional.of("v198"), 1));
    }
}
