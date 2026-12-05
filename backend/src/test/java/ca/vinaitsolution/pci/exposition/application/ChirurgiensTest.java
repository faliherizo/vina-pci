package ca.vinaitsolution.pci.exposition.application;

import ca.vinaitsolution.pci.patient.doublure.EquivalencesPatientsFixes;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.ChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.commande.gestionnaire.NommageChirurgiensGestionnaire;
import ca.vinaitsolution.pci.exposition.application.requete.ListerExpositionsRequete;
import ca.vinaitsolution.pci.exposition.application.requete.gestionnaire.ListerExpositionsGestionnaire;
import ca.vinaitsolution.pci.exposition.application.vue.AttributionInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.AxeInterventionVue;
import ca.vinaitsolution.pci.exposition.application.vue.CasAttribuableVue;
import ca.vinaitsolution.pci.exposition.application.vue.CompteInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ExpositionVue;
import ca.vinaitsolution.pci.exposition.application.vue.PeriodeInterventionsVue;
import ca.vinaitsolution.pci.exposition.application.vue.ValeurInterventionVue;
import ca.vinaitsolution.pci.exposition.domaine.entite.Exposition;
import ca.vinaitsolution.pci.exposition.domaine.valeur.ExpositionId;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.exposition.domaine.valeur.PrecisionsIntervention;
import ca.vinaitsolution.pci.exposition.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionFabrique;
import ca.vinaitsolution.pci.exposition.doublure.ExpositionMemoire;
import ca.vinaitsolution.pci.exposition.doublure.VentilationInterventionsMemoire;
import ca.vinaitsolution.pci.patient.doublure.CataloguesPatientFixes;
import ca.vinaitsolution.pci.surveillance.doublure.VoisinsCasFixes;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ST-37 (ADR 0046) : le chirurgien est une valeur du catalogue désigné par le tenant ; seule une valeur en vigueur est acceptée, et le
 * nom affiché (fiche, ventilation) est le libellé de référence de la valeur, retirée comprise ; un code absent du catalogue reste sans nom.
 */
class ChirurgiensTest {

    private static final PeriodeInterventionsVue MARS = new PeriodeInterventionsVue(ExpositionFabrique.INTERVENTION.valeur(),
            ExpositionFabrique.HULL.valeur(), LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final CataloguesPatientFixes referentiel = new CataloguesPatientFixes();
    private final ChirurgiensGestionnaire chirurgiens = new ChirurgiensGestionnaire(referentiel, referentiel);
    private final ExpositionMemoire memoire = new ExpositionMemoire();
    private final NommageChirurgiensGestionnaire ventilation = new NommageChirurgiensGestionnaire(new VentilationInterventionsMemoire(memoire),
            chirurgiens);

    @Test
    void doitNeRienProposerNiAccepterSansCatalogueDesigne() {
        // Act
        List<?> valeurs = chirurgiens.valeurs(locataire);

        // Assert
        assertThat(valeurs).isEmpty();
        assertThat(chirurgiens.catalogue(locataire)).isEmpty();
        assertThat(chirurgiens.codeEnVigueur(locataire, UUID.randomUUID())).isEmpty();
        assertThat(chirurgiens.noms(locataire).apply("C100")).isEmpty();
    }

    @Test
    void doitNAccepterQuUneValeurEnVigueurDuCatalogueDesigne() {
        // Arrange
        UUID catalogue = designer();
        UUID roy = referentiel.valeur(catalogue, "C100", "Dre Roy", true);
        UUID retire = referentiel.valeur(catalogue, "C900", "Dr Parti", false);
        UUID ailleurs = referentiel.valeur(referentiel.catalogue("autre"), "C300", "Dr Autre", true);

        // Act
        Optional<String> code = chirurgiens.codeEnVigueur(locataire, roy);

        // Assert
        assertThat(code).contains("C100");
        assertThat(chirurgiens.codeEnVigueur(locataire, retire)).isEmpty();
        assertThat(chirurgiens.codeEnVigueur(locataire, ailleurs)).isEmpty();
        assertThat(chirurgiens.valeurs(locataire)).hasSize(2);
    }

    @Test
    void doitNommerParLeLibelleDeReferenceRetireCompris() {
        // Arrange
        UUID catalogue = designer();
        referentiel.valeur(catalogue, "C100", "Dre Roy", true);
        referentiel.valeur(catalogue, "C900", "Dr Parti", false);

        // Act
        var noms = chirurgiens.noms(locataire);

        // Assert
        assertThat(noms.apply("C100")).contains("Dre Roy");
        assertThat(noms.apply("C900")).contains("Dr Parti");
        assertThat(noms.apply("C404")).isEmpty();
    }

    @Test
    void doitNommerLesChirurgiensDeLaVentilationEtLaisserLeTypeDeChirurgie() {
        // Arrange
        referentiel.valeur(designer(), "C100", "Dre Roy", true);
        UUID patient = UUID.randomUUID();
        intervention(patient, "C100");
        intervention(UUID.randomUUID(), "C404");
        CasAttribuableVue cas = new CasAttribuableVue(UUID.randomUUID(), patient, ExpositionFabrique.HULL.valeur(), LocalDate.parse("2026-03-15"));

        // Act
        Map<UUID, ValeurInterventionVue> attribuees = ventilation.attribuer(locataire, demande(AxeInterventionVue.CHIRURGIEN, cas));

        // Assert
        assertThat(attribuees).containsExactly(Map.entry(cas.id(), new ValeurInterventionVue("C100", "C100", Optional.of("Dre Roy"))));
        assertThat(ventilation.interventions(locataire, AxeInterventionVue.CHIRURGIEN, MARS)).containsExactlyInAnyOrder(
                new CompteInterventionsVue(new ValeurInterventionVue("C100", "C100", Optional.of("Dre Roy")), 1),
                new CompteInterventionsVue(new ValeurInterventionVue("C404", "C404", Optional.empty()), 1));
        assertThat(ventilation.attribuer(locataire, demande(AxeInterventionVue.TYPE_CHIRURGIE, cas)))
                .containsExactly(Map.entry(cas.id(), new ValeurInterventionVue("HANCHE", "HANCHE", Optional.empty())));
    }

    @Test
    void doitRendreUneVentilationVideSansLireLeCatalogue() {
        // Arrange
        CasAttribuableVue cas = new CasAttribuableVue(UUID.randomUUID(), UUID.randomUUID(), ExpositionFabrique.HULL.valeur(),
                LocalDate.parse("2026-03-15"));

        // Act
        Map<UUID, ValeurInterventionVue> attribuees = ventilation.attribuer(locataire, demande(AxeInterventionVue.CHIRURGIEN, cas));

        // Assert
        assertThat(attribuees).isEmpty();
        assertThat(ventilation.interventions(locataire, AxeInterventionVue.CHIRURGIEN, MARS)).isEmpty();
    }

    @Test
    void doitNommerLeChirurgienDansLaFicheDuPatient() {
        // Arrange
        referentiel.valeur(designer(), "C100", "Dre Roy", true);
        VoisinsCasFixes patients = new VoisinsCasFixes();
        UUID patient = patients.patient();
        intervention(patient, "C100");
        intervention(patient, null);

        // Act
        Page<ExpositionVue> page = new ListerExpositionsGestionnaire(memoire, patients, chirurgiens, new EquivalencesPatientsFixes())
                .traiter(new ListerExpositionsRequete(locataire, patient, new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).extracting(vue -> vue.precisions().chirurgienNom())
                .containsExactlyInAnyOrder(Optional.of("Dre Roy"), Optional.empty());
    }

    @Test
    void doitRendreLaPageTelleQuelleSansChirurgien() {
        // Arrange
        VoisinsCasFixes patients = new VoisinsCasFixes();
        UUID patient = patients.patient();
        intervention(patient, null);

        // Act
        Page<ExpositionVue> page = new ListerExpositionsGestionnaire(memoire, patients, chirurgiens, new EquivalencesPatientsFixes())
                .traiter(new ListerExpositionsRequete(locataire, patient, new Pagination(1, 10)));

        // Assert
        assertThat(page.elements()).singleElement().extracting(vue -> vue.precisions().chirurgienCode()).isEqualTo(Optional.empty());
    }

    private UUID designer() {
        UUID catalogue = referentiel.catalogue("chirurgiens");
        referentiel.designer(ChirurgiensGestionnaire.ROLE, catalogue);
        return catalogue;
    }

    private void intervention(UUID patient, String chirurgien) {
        Exposition exposition = Exposition.declarer(new Exposition.Identite(new ExpositionId(UUID.randomUUID()), locataire),
                new Exposition.Declaration(new PatientRef(patient), ExpositionFabrique.INTERVENTION, ExpositionFabrique.HULL,
                        LocalDateTime.parse("2026-03-05T08:00"), new Exposition.Origine(Provenance.SAISIE, ExpositionFabrique.CONSEILLERE)));
        exposition.preciser(new PrecisionsIntervention(Optional.ofNullable(chirurgien).map(PrecisionsIntervention.Chirurgien::new),
                Optional.of("HANCHE")));
        memoire.ajouter(exposition);
    }

    private static AttributionInterventionsVue demande(AxeInterventionVue axe, CasAttribuableVue cas) {
        return new AttributionInterventionsVue(ExpositionFabrique.INTERVENTION.valeur(), axe, List.of(cas));
    }
}
