package ca.vinaitsolution.pci.parcours.infrastructure;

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
import ca.vinaitsolution.pci.parcours.domaine.valeur.SejourId;
import ca.vinaitsolution.pci.parcours.domaine.valeur.UniteRef;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

/** Ventilation des séjours (ST-16 b) sur PostgreSQL réel : valeur de l'axe par séjour, patients-jours par valeur, isolation du tenant. */
class VentilationSejoursAdaptateurTest extends IntegrationPostgres {

    private static final InstallationRef HULL = new InstallationRef(UUID.randomUUID());
    private static final PeriodePresenceVue MARS = new PeriodePresenceVue(HULL.valeur(), LocalDate.parse("2026-03-01"),
            LocalDate.parse("2026-03-31"));

    @Autowired
    private SejourRepository sejours;

    @Autowired
    private VentilationSejours ventilation;

    private final LocataireId locataire = new LocataireId(UUID.randomUUID());

    @Test
    void doitRendreLaValeurDeLAxeDesSeulsSejoursQuiEnPortentUne() {
        // Arrange
        Sejour tremblay = sejour(locataire, "2026-03-10T09:00", Optional.of(new ContexteClinique.Medecin(new CodeSource("CLINIBASE", "M1"),
                "Tremblay")));
        Sejour sansMedecin = sejour(locataire, "2026-03-11T09:00", Optional.empty());

        // Act
        Map<UUID, ValeurAxeVue> valeurs = ventilation.valeurs(locataire, AxeSejourVue.MEDECIN, Set.of(tremblay.id().valeur(),
                sansMedecin.id().valeur(), UUID.randomUUID()));

        // Assert
        assertThat(valeurs).containsOnlyKeys(tremblay.id().valeur());
        assertThat(valeurs.get(tremblay.id().valeur())).isEqualTo(new ValeurAxeVue("CLINIBASE|M1", "M1", Optional.of("Tremblay"), Map.of()));
        assertThat(ventilation.valeurs(new LocataireId(UUID.randomUUID()), AxeSejourVue.MEDECIN, Set.of(tremblay.id().valeur()))).isEmpty();
        assertThat(ventilation.valeurs(locataire, AxeSejourVue.MEDECIN, Set.of())).isEmpty();
    }

    @Test
    void doitCompterLesPatientsJoursParSpecialite() {
        // Arrange
        Sejour medecine = sejour(locataire, "2026-03-10T09:00", Optional.empty());
        completer(medecine, "MED");
        medecine.sortir(LocalDateTime.parse("2026-03-13T07:00"));
        sejours.mettreAJour(medecine);
        completer(sejour(locataire, "2026-03-30T22:00", Optional.empty()), "MED");
        completer(sejour(locataire, "2026-03-20T22:00", Optional.empty()), "CHIR");
        sejour(locataire, "2026-03-20T22:00", Optional.empty());

        // Act
        List<PresenceAxeVue> presences = ventilation.patientsJours(locataire, AxeSejourVue.SPECIALITE, MARS);

        // Assert
        assertThat(presences).extracting(presence -> presence.valeur().cle(), PresenceAxeVue::patientsJours)
                .containsExactlyInAnyOrder(tuple("CLINIBASE|MED", 3L + 2L),
                        tuple("CLINIBASE|CHIR", 12L));
        assertThat(presences).allSatisfy(presence -> assertThat(presence.valeur().libelles()).isEmpty());
        assertThat(ventilation.patientsJours(new LocataireId(UUID.randomUUID()), AxeSejourVue.SPECIALITE, MARS)).isEmpty();
    }

    private void completer(Sejour sejour, String specialite) {
        sejour.completerContexte(new ContexteClinique(Optional.empty(), Optional.of(new CodeSource("CLINIBASE", specialite)),
                Optional.empty(), Optional.empty()));
        sejours.mettreAJour(sejour);
    }

    private Sejour sejour(LocataireId tenant, String admission, Optional<ContexteClinique.Medecin> medecin) {
        Sejour sejour = Sejour.admettre(new SejourId(UUID.randomUUID()), tenant, new ContexteSejour(new PatientRef(UUID.randomUUID()), HULL,
                new NumeroVisite("V-" + UUID.randomUUID().toString().substring(0, 8))),
                new Mouvement(new UniteRef(UUID.randomUUID()), LocalDateTime.parse(admission), NatureMouvement.ADMISSION));
        sejours.ajouter(sejour);
        medecin.ifPresent(present -> {
            sejour.completerContexte(new ContexteClinique(Optional.of(present), Optional.empty(), Optional.empty(), Optional.empty()));
            sejours.mettreAJour(sejour);
        });
        return sejour;
    }
}
