package ca.vinaitsolution.pci.parcours.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.OccupationUnites;
import ca.vinaitsolution.pci.parcours.application.vue.PeriodePresenceVue;
import ca.vinaitsolution.pci.parcours.application.vue.PresenceUniteVue;
import ca.vinaitsolution.pci.parcours.application.vue.SejourJourVue;
import ca.vinaitsolution.pci.parcours.domaine.entite.Sejour;
import ca.vinaitsolution.pci.parcours.domaine.port.SejourRepository;
import ca.vinaitsolution.pci.parcours.domaine.valeur.ContexteSejour;
import ca.vinaitsolution.pci.parcours.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.Mouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NatureMouvement;
import ca.vinaitsolution.pci.parcours.domaine.valeur.NumeroVisite;
import ca.vinaitsolution.pci.parcours.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Contrat du port publié {@link OccupationUnites} (ST-36 b), exécuté contre la doublure et contre l'adaptateur JPA sur PostgreSQL
 * (LSP) : unité occupée au jour demandé, transfert annulé ignoré, patients-jours par unité bornés à la période et à l'installation,
 * autre tenant.
 */
public interface OccupationUnitesContrat {

    InstallationRef HULL = new InstallationRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000b2"));
    UniteRef URGENCE = new UniteRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000c1"));
    UniteRef MEDECINE = new UniteRef(UUID.fromString("5d1c0000-0000-4000-8000-0000000000c2"));
    PeriodePresenceVue MARS = new PeriodePresenceVue(HULL.valeur(), LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-31"));

    SejourRepository sejours();

    OccupationUnites occupation();

    /** Séjour ajouté au dépôt, admis au moment donné dans l'unité de l'installation. */
    default Sejour sejour(LocataireId locataire, InstallationRef installation, UniteRef unite, String admission) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), locataire, new ContexteSejour(new PatientRef(UUID.randomUUID()),
                installation, new NumeroVisite(UUID.randomUUID().toString().substring(0, 30))),
                new Mouvement(unite, LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        sejours().ajouter(sejour);
        return sejour;
    }

    /** Transfert puis sortie éventuelle (vide : séjour en cours), enregistrés. */
    default Sejour transferer(Sejour sejour, UniteRef unite, String moment, String sortie) {
        sejour.transferer(unite, LocalDateTime.parse(moment));
        if (!sortie.isEmpty()) {
            sejour.sortir(LocalDateTime.parse(sortie));
        }
        sejours().mettreAJour(sejour);
        return sejour;
    }

    @Test
    default void doitRendreLUniteOccupeeAuJourDemande() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour sejour = transferer(sejour(locataire, HULL, URGENCE, "2026-03-10T09:00"), MEDECINE, "2026-03-12T14:00",
                "2026-03-20T10:00");
        UUID id = sejour.id().valeur();
        Set<SejourJourVue> demandes = Set.of(new SejourJourVue(id, LocalDate.parse("2026-03-09")),
                new SejourJourVue(id, LocalDate.parse("2026-03-11")), new SejourJourVue(id, LocalDate.parse("2026-03-12")),
                new SejourJourVue(id, LocalDate.parse("2026-03-25")), new SejourJourVue(UUID.randomUUID(), LocalDate.parse("2026-03-11")));

        // Act
        Map<SejourJourVue, UUID> unites = occupation().unites(locataire, demandes);

        // Assert
        assertThat(unites).containsOnly(Map.entry(new SejourJourVue(id, LocalDate.parse("2026-03-09")), URGENCE.valeur()),
                Map.entry(new SejourJourVue(id, LocalDate.parse("2026-03-11")), URGENCE.valeur()),
                Map.entry(new SejourJourVue(id, LocalDate.parse("2026-03-12")), MEDECINE.valeur()),
                Map.entry(new SejourJourVue(id, LocalDate.parse("2026-03-25")), MEDECINE.valeur()));
    }

    @Test
    default void doitIgnorerUnTransfertAnnule() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour sejour = transferer(sejour(locataire, HULL, URGENCE, "2026-03-10T09:00"), MEDECINE, "2026-03-12T14:00", "");
        sejour.annuler(NatureMouvement.TRANSFERT, LocalDateTime.parse("2026-03-12T15:00"));
        sejours().mettreAJour(sejour);
        SejourJourVue demande = new SejourJourVue(sejour.id().valeur(), LocalDate.parse("2026-03-15"));

        // Act
        Map<SejourJourVue, UUID> unites = occupation().unites(locataire, Set.of(demande));

        // Assert
        assertThat(unites).containsExactly(Map.entry(demande, URGENCE.valeur()));
        assertThat(occupation().patientsJours(locataire, MARS)).containsExactly(new PresenceUniteVue(URGENCE.valeur(), 22));
    }

    @Test
    default void doitCompterLesPatientsJoursParUniteSurLaPeriodeEtLInstallation() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        transferer(sejour(locataire, HULL, URGENCE, "2026-03-10T09:00"), MEDECINE, "2026-03-12T14:00", "2026-03-20T10:00");
        transferer(sejour(locataire, HULL, URGENCE, "2026-02-25T09:00"), MEDECINE, "2026-02-27T09:00", "2026-03-03T10:00");
        sejour(locataire, HULL, URGENCE, "2026-03-30T22:00");
        sejour(locataire, HULL, URGENCE, "2026-04-01T09:00");
        sejour(locataire, new InstallationRef(UUID.randomUUID()), URGENCE, "2026-03-05T09:00");

        // Act
        List<PresenceUniteVue> presences = occupation().patientsJours(locataire, MARS);

        // Assert
        assertThat(presences).containsExactlyInAnyOrder(new PresenceUniteVue(URGENCE.valeur(), 2L + 2L),
                new PresenceUniteVue(MEDECINE.valeur(), 8L + 2L));
    }

    @Test
    default void doitTaireLesSejoursDUnAutreTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        Sejour sejour = sejour(locataire, HULL, URGENCE, "2026-03-10T09:00");
        LocataireId autre = new LocataireId(UUID.randomUUID());

        // Act
        Map<SejourJourVue, UUID> unites = occupation().unites(autre, Set.of(new SejourJourVue(sejour.id().valeur(),
                LocalDate.parse("2026-03-11"))));

        // Assert
        assertThat(unites).isEmpty();
        assertThat(occupation().patientsJours(autre, MARS)).isEmpty();
    }

    @Test
    default void doitRendreUneTableVidePourAucuneDemande() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        sejour(locataire, HULL, URGENCE, "2026-03-10T09:00");

        // Act
        Map<SejourJourVue, UUID> unites = occupation().unites(locataire, Set.of());

        // Assert
        assertThat(unites).isEmpty();
    }
}
