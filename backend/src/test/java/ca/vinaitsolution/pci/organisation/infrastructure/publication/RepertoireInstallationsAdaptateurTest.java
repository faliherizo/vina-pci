package ca.vinaitsolution.pci.organisation.infrastructure.publication;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.infrastructure.publication.adaptateur.RepertoireInstallationsAdaptateur;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

/** Port publié de la structure : installation par identifiant ou par code, unité par code, au jour de l'horloge de la plateforme. */
class RepertoireInstallationsAdaptateurTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-12");
    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final InstallationVue HULL = installation("HULL");
    private static final InstallationVue GATINEAU = installation("GATINEAU");
    private static final UniteVue URGENCE = new UniteVue(UUID.randomUUID(), HULL.id(), "URG", "Urgence", Optional.empty());
    private static final UniteVue SOINS = new UniteVue(UUID.randomUUID(), HULL.id(), "USI", "Soins intensifs", Optional.empty());

    private final AtomicReference<LocalDate> jourDemande = new AtomicReference<>();
    private final RepertoireInstallationsAdaptateur repertoire = new RepertoireInstallationsAdaptateur(new StructureFixe(),
            new HorlogeFixe());

    @Test
    void doitTrouverUneInstallationParSonIdentifiantAuJourDeLHorloge() {
        // Act
        Optional<InstallationVue> trouvee = repertoire.installation(LOCATAIRE, GATINEAU.id().toString());

        // Assert
        assertThat(trouvee).contains(GATINEAU);
        assertThat(jourDemande.get()).isEqualTo(AUJOURDHUI);
    }

    @Test
    void doitTrouverUneInstallationParSonCode() {
        // Act
        Optional<InstallationVue> trouvee = repertoire.installationDeCode(LOCATAIRE, "GATINEAU");

        // Assert
        assertThat(trouvee).contains(GATINEAU);
        assertThat(repertoire.installationDeCode(LOCATAIRE, "AYLMER")).isEmpty();
    }

    @Test
    void doitTrouverUneUniteParSonCode() {
        // Act
        Optional<UniteVue> trouvee = repertoire.unite(LOCATAIRE, HULL.id().toString(), "USI");

        // Assert
        assertThat(trouvee).contains(SOINS);
        assertThat(repertoire.unite(LOCATAIRE, HULL.id().toString(), "PED")).isEmpty();
    }

    private static InstallationVue installation(String code) {
        return new InstallationVue(UUID.randomUUID(), code, code, AUJOURDHUI, Optional.empty(), true, Optional.empty());
    }

    /** Structure fixe : deux installations, deux unités à Hull ; retient le jour demandé. */
    private final class StructureFixe implements InstallationLecture {

        @Override
        public List<InstallationVue> lister(LocataireId locataire, LocalDate aujourdhui) {
            return List.of(HULL, GATINEAU);
        }

        @Override
        public Optional<InstallationVue> parIdentifiant(LocataireId locataire, InstallationId id, LocalDate aujourdhui) {
            jourDemande.set(aujourdhui);
            return lister(locataire, aujourdhui).stream().filter(installation -> installation.id().equals(id.valeur())).findFirst();
        }

        @Override
        public List<UniteVue> unites(LocataireId locataire, InstallationId installation) {
            return HULL.id().equals(installation.valeur()) ? List.of(URGENCE, SOINS) : List.of();
        }

        @Override
        public List<UniteVue> unites(LocataireId locataire, InstallationVue installation) {
            return unites(locataire, new InstallationId(installation.id()));
        }
    }

    /** Horloge figée. */
    private static final class HorlogeFixe implements Horloge {

        @Override
        public Instant maintenant() {
            return Instant.parse("2026-11-12T12:00:00Z");
        }

        @Override
        public LocalDate aujourdhui() {
            return AUJOURDHUI;
        }
    }
}
