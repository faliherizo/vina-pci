package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.VentilationSejours;
import ca.vinaitsolution.pci.parcours.application.vue.AxeSejourVue;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceAxeVue;
import ca.vinaitsolution.pci.parcours.application.vue.ValeurAxeVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.CodeSource;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteClinique;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ProfilAdmission;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/**
 * Contrat du port publié {@link VentilationSejours} (ST-16 b, ADR 0027), exécuté contre la doublure et contre l'adaptateur sur PostgreSQL
 * et SQL Server (LSP) : valeur de l'axe des seuls séjours qui en portent une, patients-jours bornés à la période et à l'installation, autre tenant.
 */
public interface VentilationSejoursContrat {

    InstallationRef HULL = new InstallationRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000b1"));
    PeriodePresenceVue MARS = new PeriodePresenceVue(HULL.valeur(), LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));

    SejourRepository sejours();

    VentilationSejours ventilation();

    /** Séjour ajouté au dépôt, admis au moment donné dans l'installation, avec le contexte clinique reçu. */
    default Sejour sejour(LocataireId locataire, InstallationRef installation, String admission, ContexteClinique clinique) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire, new ContexteSejour(new PatientRef(UUID.randomUUID()),
                installation, new NumeroVisite(UUID.randomUUID().toString().substring(0, 30))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        sejours().ajouter(sejour);
        sejour.completerContexte(clinique);
        sejours().mettreAJour(sejour);
        return sejour;
    }

    /** Séjour ajouté au dépôt, admis au moment donné à l'âge donné (vide : âge inconnu), sans contexte clinique (ST-36 b). */
    default Sejour sejourAge(LocataireId locataire, String admission, Optional<Integer> age) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire, new ContexteSejour(new PatientRef(UUID.randomUUID()),
                HULL, new NumeroVisite(UUID.randomUUID().toString().substring(0, 30))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        sejour.fixerProfil(new ProfilAdmission(Optional.empty(), age));
        sejours().ajouter(sejour);
        return sejour;
    }

    default void sortir(Sejour sejour, String moment) {
        sejour.sortir(LocalDateTime.parse(moment));
        sejours().mettreAJour(sejour);
    }

    static ContexteClinique specialite(String code) {
        return new ContexteClinique(Optional.empty(), Optional.of(new CodeSource("CLINIBASE", code)), Optional.empty(), Optional.empty(),
                Optional.empty());
    }

    static ContexteClinique medecin(String code, String nom) {
        return new ContexteClinique(Optional.of(new ContexteClinique.Medecin(new CodeSource("CLINIBASE", code), nom)), Optional.empty(),
                Optional.empty(), Optional.empty(), Optional.empty());
    }

    @Test
    default void doitRendreLaValeurDeLAxeDesSeulsSejoursQuiEnPortentUne() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour tremblay = sejour(locataire, HULL, "2026-03-10T09:00", medecin("M1", "Tremblay"));
        Sejour sansMedecin = sejour(locataire, HULL, "2026-03-11T09:00", specialite("MED"));

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation().valeurs(locataire, AxeSejourVue.MEDECIN, Set.of(tremblay.id().valeur(),
                sansMedecin.id().valeur(), UUID.randomUUID()));

        // Assert
        assertThat(valeurs).containsExactly(Map.entry(tremblay.id().valeur(),
                new ValeurAxeVue("CLINIBASE|M1", "M1", Optional.of("Tremblay"), Map.of())));
    }

    @Test
    default void doitLireLesValeursDePlusDeMilleSejoursDemandesEnUneFois() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour medecine = sejour(locataire, HULL, "2026-03-10T09:00", specialite("MED"));
        Set<UUID> demandes = Stream.concat(Stream.of(medecine.id().valeur()), Stream.generate(UUID::randomUUID).limit(2500))
                .collect(Collectors.toSet());

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation().valeurs(locataire, AxeSejourVue.SPECIALITE, demandes);

        // Assert
        assertThat(valeurs).containsOnlyKeys(medecine.id().valeur());
    }

    @Test
    default void doitTaireLesSejoursDUnAutreTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour sejour = sejour(locataire, HULL, "2026-03-10T09:00", specialite("MED"));
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation().valeurs(autre, AxeSejourVue.SPECIALITE, Set.of(sejour.id().valeur()));

        // Assert
        assertThat(valeurs).isEmpty();
        assertThat(ventilation().patientsJours(autre, AxeSejourVue.SPECIALITE, MARS)).isEmpty();
    }

    @Test
    default void doitRendreUneTableVidePourAucunSejourDemande() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sejour(locataire, HULL, "2026-03-10T09:00", specialite("MED"));

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation().valeurs(locataire, AxeSejourVue.SPECIALITE, Set.of());

        // Assert
        assertThat(valeurs).isEmpty();
    }

    @Test
    default void doitCompterLesPatientsJoursParSpecialite() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sortir(sejour(locataire, HULL, "2026-03-10T09:00", specialite("MED")), "2026-03-13T07:00");
        sejour(locataire, HULL, "2026-03-30T22:00", specialite("MED"));
        sejour(locataire, HULL, "2026-03-20T22:00", specialite("CHIR"));
        sejour(locataire, HULL, "2026-03-20T22:00", ContexteClinique.VIDE);

        // Act
        List<PresenceAxeVue> presences = ventilation().patientsJours(locataire, AxeSejourVue.SPECIALITE, MARS);

        // Assert
        assertThat(presences).extracting(presence -> presence.valeur().cle(), PresenceAxeVue::patientsJours)
                .containsExactlyInAnyOrder(tuple("CLINIBASE|MED", 3L + 2L), tuple("CLINIBASE|CHIR", 12L));
        assertThat(presences).allSatisfy(presence -> assertThat(presence.valeur().nom()).isEmpty());
    }

    @Test
    default void doitBornerLesPatientsJoursALaPeriodeEtALInstallation() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sortir(sejour(locataire, HULL, "2026-02-25T09:00", medecin("M2", "Roy")), "2026-03-03T10:00");
        sortir(sejour(locataire, HULL, "2026-02-10T09:00", medecin("M2", "Roy")), "2026-02-28T10:00");
        sejour(locataire, HULL, "2026-04-01T09:00", medecin("M2", "Roy"));
        sejour(locataire, new InstallationRef(UUID.randomUUID()), "2026-03-05T09:00", medecin("M2", "Roy"));

        // Act
        List<PresenceAxeVue> presences = ventilation().patientsJours(locataire, AxeSejourVue.MEDECIN, MARS);

        // Assert
        assertThat(presences).containsExactly(new PresenceAxeVue(new ValeurAxeVue("CLINIBASE|M2", "M2", Optional.of("Roy"), Map.of()), 2L));
    }

    @Test
    default void doitRendreLAgeALAdmissionCommeValeurDeLAxe() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour enfant = sejourAge(locataire, "2026-03-10T09:00", Optional.of(4));
        Sejour inconnu = sejourAge(locataire, "2026-03-10T09:00", Optional.empty());

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation().valeurs(locataire, AxeSejourVue.AGE, Set.of(enfant.id().valeur(),
                inconnu.id().valeur()));

        // Assert
        assertThat(valeurs).containsExactly(Map.entry(enfant.id().valeur(), new ValeurAxeVue("AGE|4", "4", Optional.empty(), Map.of())));
    }

    @Test
    default void doitCompterLesPatientsJoursParAgeALAdmission() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sortir(sejourAge(locataire, "2026-03-10T09:00", Optional.of(70)), "2026-03-13T07:00");
        sejourAge(locataire, "2026-03-30T22:00", Optional.of(70));
        sejourAge(locataire, "2026-03-20T22:00", Optional.of(0));
        sejourAge(locataire, "2026-03-20T22:00", Optional.empty());

        // Act
        List<PresenceAxeVue> presences = ventilation().patientsJours(locataire, AxeSejourVue.AGE, MARS);

        // Assert
        assertThat(presences).extracting(presence -> presence.valeur().cle(), PresenceAxeVue::patientsJours)
                .containsExactlyInAnyOrder(tuple("AGE|70", 3L + 2L), tuple("AGE|0", 12L));
    }
}
