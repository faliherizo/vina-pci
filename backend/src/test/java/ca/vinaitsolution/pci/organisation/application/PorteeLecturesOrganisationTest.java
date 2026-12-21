package ca.vinaitsolution.pci.organisation.application;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.requete.ListerInstallationsRequete;
import ca.vinaitsolution.pci.organisation.application.requete.ListerUnitesRequete;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerInstallationsGestionnaire;
import ca.vinaitsolution.pci.organisation.application.requete.gestionnaire.ListerUnitesGestionnaire;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.exception.InstallationIntrouvable;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/** Lectures de la structure (MT-07) : seules les installations de la portée de lecture sont listées ou ouvertes. */
class PorteeLecturesOrganisationTest {

    private static final LocalDate AUJOURDHUI = LocalDate.parse("2026-11-12");
    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final InstallationVue HULL = installation("HULL");
    private static final InstallationVue GATINEAU = installation("GATINEAU");
    private static final UniteVue URGENCE = new UniteVue(UUID.randomUUID(), HULL.id(), "URG", "Urgence", Optional.empty());

    private final StructureFixe structure = new StructureFixe();
    private final PorteeUtilisateur hullSeulement = permission -> Optional.of(Set.of(HULL.id()));

    @Test
    void doitListerLesSeulesInstallationsDeLaPortee() {
        // Act
        List<InstallationVue> listees = new ListerInstallationsGestionnaire(structure, new HorlogeFixe(), hullSeulement)
                .traiter(new ListerInstallationsRequete(LOCATAIRE));

        // Assert
        assertThat(listees).containsExactly(HULL);
    }

    @Test
    void doitListerLesUnitesDUneInstallationDeLaPortee() {
        // Act
        List<UniteVue> unites = new ListerUnitesGestionnaire(structure, new HorlogeFixe(), hullSeulement)
                .traiter(new ListerUnitesRequete(LOCATAIRE, new InstallationId(HULL.id())));

        // Assert
        assertThat(unites).containsExactly(URGENCE);
    }

    @Test
    void doitCacherLesUnitesDUneInstallationHorsDeLaPortee() {
        // Arrange
        ListerUnitesGestionnaire lecture = new ListerUnitesGestionnaire(structure, new HorlogeFixe(), hullSeulement);
        ListerUnitesRequete requete = new ListerUnitesRequete(LOCATAIRE, new InstallationId(GATINEAU.id()));

        // Act & Assert
        assertThatExceptionOfType(InstallationIntrouvable.class).isThrownBy(() -> lecture.traiter(requete));
    }

    private static InstallationVue installation(String code) {
        return new InstallationVue(UUID.randomUUID(), code, code, AUJOURDHUI, Optional.empty(), true, Optional.empty());
    }

    /** Structure fixe : deux installations, une unité à Hull. */
    private static final class StructureFixe implements InstallationLecture {

        @Override
        public List<InstallationVue> lister(LocataireId locataire, LocalDate aujourdhui) {
            return List.of(HULL, GATINEAU);
        }

        @Override
        public Optional<InstallationVue> parIdentifiant(LocataireId locataire, InstallationId id, LocalDate aujourdhui) {
            return lister(locataire, aujourdhui).stream().filter(installation -> installation.id().equals(id.valeur())).findFirst();
        }

        @Override
        public List<UniteVue> unites(LocataireId locataire, InstallationId installation) {
            return List.of(URGENCE);
        }

        @Override
        public List<UniteVue> unites(LocataireId locataire, InstallationVue installation) {
            return List.of(URGENCE);
        }
    }

    /** Horloge figée au jour de la lecture. */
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
