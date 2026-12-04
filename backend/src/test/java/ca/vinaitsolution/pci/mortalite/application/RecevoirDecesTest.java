package ca.vinaitsolution.pci.mortalite.application;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.DeclarerDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.commande.gestionnaire.RecevoirDecesGestionnaire;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesSignaleVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Cause;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Imputabilite;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Provenance;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.Signature;
import ca.vinaitsolution.pci.mortalite.doublure.DecesMemoire;
import ca.vinaitsolution.pci.mortalite.doublure.MortaliteFabrique;
import ca.vinaitsolution.pci.mortalite.infrastructure.publication.adaptateur.EnregistrementDecesAdaptateur;
import ca.vinaitsolution.pci.patient.doublure.CataloguesPatientFixes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Réception d'un décès signalé par l'ADT (ST-34 : R-3 à R-7, CA-1 à CA-3, CA-T ; ADR 0044). */
class RecevoirDecesTest {

    private static final LocalDate DECES = LocalDate.parse("2026-11-01");
    private static final LocalDate SORTIE = LocalDate.parse("2026-11-02");

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());
    private final UUID patient = UUID.randomUUID();
    private final UUID hull = UUID.randomUUID();
    private final DecesMemoire memoire = new DecesMemoire();
    private final CataloguesPatientFixes catalogues = new CataloguesPatientFixes();
    private final EnregistrementDecesAdaptateur reception = new EnregistrementDecesAdaptateur(new RecevoirDecesGestionnaire(memoire,
            new RecevoirDecesGestionnaire.Correspondances(catalogues, catalogues),
            new DeclarerDecesGestionnaire.Services(UUID::randomUUID, new HorlogeMortalite())));

    private DecesSignaleVue signale(String systeme, DecesSignaleVue.Signalement signalement) {
        return new DecesSignaleVue(patient, hull, systeme, signalement);
    }

    private static DecesSignaleVue.Signalement signalement(Optional<LocalDate> date, boolean estIndique, Optional<String> disposition,
                                                           Optional<LocalDate> sortie) {
        return new DecesSignaleVue.Signalement(date, estIndique, disposition, Optional.empty(), sortie);
    }

    private void designerLaDispositionDecede() {
        UUID dispositions = catalogues.catalogue("disposition-deces");
        catalogues.correspondance(dispositions, "CLINIBASE", "20", catalogues.valeur(dispositions, "DECEDE", true));
        catalogues.designer(RecevoirDecesGestionnaire.ROLE_DISPOSITION_DECES, dispositions);
    }

    private Optional<Deces> actif() {
        return memoire.actif(locataire, new PatientRef(patient));
    }

    @Test
    void doitCreerLeDecesRecu() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", new DecesSignaleVue.Signalement(Optional.of(DECES), true, Optional.empty(),
                Optional.of(" Sepsis "), Optional.empty()));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(actif()).get().satisfies(deces -> {
            assertThat(deces.constat().date()).isEqualTo(DECES);
            assertThat(deces.constat().installation().valeur()).isEqualTo(hull);
            assertThat(deces.constat().cause()).contains(new Cause("Sepsis"));
            assertThat(deces.constat().imputabilite()).isEqualTo(Imputabilite.INDETERMINEE);
            assertThat(deces.origine().date()).isEqualTo(Provenance.INTERFACE);
            assertThat(deces.declaration()).isEqualTo(new Signature(new Acteur("hl7:CLINIBASE"), MortaliteFabrique.MAINTENANT));
        });
    }

    @Test
    void doitRetenirLIndicateurAvecLaDateDeSortie() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), true, Optional.empty(), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(actif()).get().extracting(deces -> deces.constat().date()).isEqualTo(SORTIE);
    }

    @Test
    void doitRetenirLaDateDeDecesSansIndicateur() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.of(DECES), false, Optional.empty(), Optional.of(SORTIE)));

        // Act
        reception.signaler(locataire, vue);

        // Assert
        assertThat(actif()).get().extracting(deces -> deces.constat().date()).isEqualTo(DECES);
    }

    @Test
    void doitRetenirLaDispositionTraduiteParLaCorrespondance() {
        // Arrange
        designerLaDispositionDecede();
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), false, Optional.of("20"), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(actif()).get().extracting(deces -> deces.constat().date()).isEqualTo(SORTIE);
    }

    @ParameterizedTest
    @CsvSource({"CLINIBASE, 01", "SICHELD, 20"})
    void doitIgnorerUneDispositionSansCorrespondanceOuDUnAutreSysteme(String systeme, String disposition) {
        // Arrange
        designerLaDispositionDecede();
        DecesSignaleVue vue = signale(systeme, signalement(Optional.empty(), false, Optional.of(disposition), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(actif()).isEmpty();
    }

    @Test
    void doitIgnorerUneDispositionSansCatalogueDesigne() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), false, Optional.of("20"), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(actif()).isEmpty();
    }

    @Test
    void doitIgnorerUneDispositionSansAucunChampDeDeces() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), false, Optional.empty(), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
    }

    @Test
    void doitIgnorerUnDecesSansDate() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), true, Optional.empty(), Optional.empty()));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(actif()).isEmpty();
    }

    @Test
    void doitIgnorerUneDateFutureSansSeRabattreSurLaSortie() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.of(HorlogeMortalite.AUJOURDHUI.plusDays(1)), true,
                Optional.empty(), Optional.of(SORTIE)));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
        assertThat(actif()).isEmpty();
    }

    @Test
    void doitRemplacerLaDateSaisieEnLaConservant() {
        // Arrange
        Deces saisi = MortaliteFabrique.deces(locataire, patient, hull, SORTIE);
        memoire.ajouter(saisi);
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.of(DECES), true, Optional.empty(), Optional.empty()));

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isTrue();
        assertThat(actif()).get().satisfies(deces -> {
            assertThat(deces.id()).isEqualTo(saisi.id());
            assertThat(deces.constat().date()).isEqualTo(DECES);
            assertThat(deces.origine().dateSaisieRemplacee()).contains(SORTIE);
            assertThat(deces.constat().cause()).contains(MortaliteFabrique.CAUSE);
        });
    }

    @Test
    void doitEtreSansEffetSurUnSignalementRepete() {
        // Arrange
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.of(DECES), true, Optional.empty(), Optional.empty()));
        reception.signaler(locataire, vue);

        // Act
        boolean estModifie = reception.signaler(locataire, vue);

        // Assert
        assertThat(estModifie).isFalse();
    }

    @Test
    void doitIgnorerLaDesignationDUnAutreTenant() {
        // Arrange
        designerLaDispositionDecede();
        CataloguesPatientFixes autreTenant = new CataloguesPatientFixes();
        EnregistrementDecesAdaptateur ailleurs = new EnregistrementDecesAdaptateur(new RecevoirDecesGestionnaire(memoire,
                new RecevoirDecesGestionnaire.Correspondances(autreTenant, autreTenant),
                new DeclarerDecesGestionnaire.Services(UUID::randomUUID, new HorlogeMortalite())));
        DecesSignaleVue vue = signale("CLINIBASE", signalement(Optional.empty(), false, Optional.of("20"), Optional.of(SORTIE)));

        // Act
        boolean estModifie = ailleurs.signaler(new LocataireId(UUID.randomUUID()), vue);

        // Assert
        assertThat(estModifie).isFalse();
    }
}
