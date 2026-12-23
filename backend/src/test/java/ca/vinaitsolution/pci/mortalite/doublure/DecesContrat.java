package ca.vinaitsolution.pci.mortalite.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.mortalite.application.port.RegistreDeces;
import ca.vinaitsolution.pci.mortalite.application.vue.DecesVue;
import ca.vinaitsolution.pci.mortalite.application.vue.PeriodeDecesVue;
import ca.vinaitsolution.pci.mortalite.domaine.entite.Deces;
import ca.vinaitsolution.pci.mortalite.domaine.port.DecesRepository;
import ca.vinaitsolution.pci.mortalite.domaine.valeur.PatientRef;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/** Contrat du dépôt et du registre des décès (ST-22), exécuté contre la doublure et contre PostgreSQL (LSP, ADR 0009). */
public interface DecesContrat {

    LocalDate OCTOBRE = LocalDate.parse("2026-10-01");

    DecesRepository depot();

    RegistreDeces registre();

    @Test
    default void doitRelireUnDecesRetireDansSonTenantSeulement() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Deces deces = MortaliteFabrique.deces(locataire, UUID.randomUUID(), UUID.randomUUID(), OCTOBRE);
        depot().ajouter(deces);
        deces.retirer(MortaliteFabrique.CONSEILLERE);

        // Act
        depot().mettreAJour(deces);

        // Assert
        assertThat(depot().charger(locataire, deces.id())).get().usingRecursiveComparison().isEqualTo(deces);
        assertThat(depot().charger(new LocataireId(UUID.randomUUID()), deces.id())).isEmpty();
        assertThat(depot().actif(locataire, deces.patient())).isEmpty();
        assertThat(registre().decesActif(locataire, List.of(deces.patient()))).isEmpty();
    }

    @Test
    default void doitRendreLeDecesActifDuPatient() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        Deces deces = MortaliteFabrique.deces(locataire, patient, UUID.randomUUID(), OCTOBRE);
        depot().ajouter(deces);

        // Act
        Optional<DecesVue> lu = registre().decesActif(locataire, List.of(new PatientRef(patient)));

        // Assert
        assertThat(lu).get().extracting(DecesVue::id, vue -> vue.constat().cause(), vue -> vue.constat().imputabilite(),
                vue -> vue.declaration().auteur()).containsExactly(deces.id().valeur(), Optional.of("Choc septique"), "ATTRIBUABLE", "conseillere-1");
        assertThat(depot().actif(locataire, new PatientRef(patient))).get().usingRecursiveComparison().isEqualTo(deces);
        assertThat(registre().decesActif(new LocataireId(UUID.randomUUID()), List.of(new PatientRef(patient)))).isEmpty();
    }

    @ParameterizedTest
    @CsvSource({"0,1", "1,0"})
    default void doitRendreLeDecesDuPremierDossierDemande(int premier, int second) {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<Deces> deces = List.of(MortaliteFabrique.deces(locataire, UUID.randomUUID(), UUID.randomUUID(), OCTOBRE),
                MortaliteFabrique.deces(locataire, UUID.randomUUID(), UUID.randomUUID(), OCTOBRE));
        deces.forEach(depot()::ajouter);

        // Act
        Optional<DecesVue> lu = registre().decesActif(locataire, List.of(deces.get(premier).patient(), deces.get(second).patient()));

        // Assert
        assertThat(lu).get().extracting(DecesVue::id).isEqualTo(deces.get(premier).id().valeur());
    }

    @Test
    default void doitConserverLaProvenanceDUnDecesSaisiPuisRecuDeLADT() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Deces deces = MortaliteFabrique.deces(locataire, UUID.randomUUID(), UUID.randomUUID(), OCTOBRE);
        depot().ajouter(deces);
        deces.recevoirDeNouveau(OCTOBRE.plusDays(1), Optional.empty(), MortaliteFabrique.CLINIBASE);

        // Act
        depot().mettreAJour(deces);

        // Assert
        assertThat(depot().charger(locataire, deces.id())).get().usingRecursiveComparison().isEqualTo(deces);
        assertThat(registre().periode(locataire, new PeriodeDecesVue(OCTOBRE, OCTOBRE.plusDays(1), Optional.empty()), 10))
                .singleElement().extracting(DecesVue::origine).isEqualTo(new DecesVue.Origine("INTERFACE", Optional.of("SAISIE"),
                        Optional.of(OCTOBRE), Optional.of(new DecesVue.Declaration("hl7:CLINIBASE", MortaliteFabrique.MAINTENANT))));
    }

    @Test
    default void doitRelireUnDecesRecuSansCause() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID patient = UUID.randomUUID();
        Deces deces = MortaliteFabrique.recu(locataire, patient, UUID.randomUUID(), OCTOBRE);

        // Act
        depot().ajouter(deces);

        // Assert
        assertThat(depot().actif(locataire, new PatientRef(patient))).get().usingRecursiveComparison().isEqualTo(deces);
        assertThat(registre().decesActif(locataire, List.of(new PatientRef(patient)))).get().satisfies(vue -> {
            assertThat(vue.constat().cause()).isEmpty();
            assertThat(vue.origine()).isEqualTo(new DecesVue.Origine("INTERFACE", Optional.empty(), Optional.empty(), Optional.empty()));
        });
        assertThat(registre().periode(locataire, new PeriodeDecesVue(OCTOBRE, OCTOBRE, Optional.empty()), 10)).singleElement()
                .satisfies(vue -> assertThat(vue.constat().cause()).isEmpty());
    }

    @Test
    default void doitRendreLesDecesDeLaPeriodeLesPlusRecentsDAbordDansLesInstallations() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID hull = UUID.randomUUID();
        Deces premier = MortaliteFabrique.deces(locataire, UUID.randomUUID(), hull, OCTOBRE);
        Deces dernier = MortaliteFabrique.deces(locataire, UUID.randomUUID(), hull, LocalDate.parse("2026-10-31"));
        Deces ailleurs = MortaliteFabrique.deces(locataire, UUID.randomUUID(), UUID.randomUUID(), LocalDate.parse("2026-10-15"));
        Deces retire = MortaliteFabrique.deces(locataire, UUID.randomUUID(), hull, LocalDate.parse("2026-10-20"));
        retire.retirer(MortaliteFabrique.CONSEILLERE);
        List.of(premier, dernier, ailleurs, retire, MortaliteFabrique.deces(locataire, UUID.randomUUID(), hull, LocalDate.parse("2026-11-01")))
                .forEach(depot()::ajouter);
        PeriodeDecesVue octobre = new PeriodeDecesVue(OCTOBRE, LocalDate.parse("2026-10-31"), Optional.empty());

        // Act
        List<DecesVue> tous = registre().periode(locataire, octobre, 10);

        // Assert
        assertThat(tous).extracting(DecesVue::id).containsExactly(dernier.id().valeur(), ailleurs.id().valeur(), premier.id().valeur());
        assertThat(registre().periode(locataire, new PeriodeDecesVue(OCTOBRE, LocalDate.parse("2026-10-31"), Optional.of(Set.of(hull))), 1))
                .extracting(DecesVue::id).containsExactly(dernier.id().valeur());
        assertThat(registre().periode(locataire, new PeriodeDecesVue(OCTOBRE, LocalDate.parse("2026-10-31"), Optional.of(Set.of())), 10))
                .isEmpty();
    }

    @Test
    default void doitRendreLeDecesDuPremierDossierQuiEnAUn() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        UUID survivant = UUID.randomUUID();
        UUID absorbe = UUID.randomUUID();
        UUID ancien = UUID.randomUUID();
        Deces decesAbsorbe = MortaliteFabrique.deces(locataire, absorbe, UUID.randomUUID(), OCTOBRE);
        depot().ajouter(decesAbsorbe);
        depot().ajouter(MortaliteFabrique.deces(locataire, ancien, UUID.randomUUID(), OCTOBRE.plusDays(1)));

        // Act
        Optional<DecesVue> lu = registre().decesActif(locataire, List.of(new PatientRef(survivant), new PatientRef(absorbe),
                new PatientRef(ancien)));

        // Assert
        assertThat(lu).get().extracting(DecesVue::id, DecesVue::patientId).containsExactly(decesAbsorbe.id().valeur(), absorbe);
    }
}
