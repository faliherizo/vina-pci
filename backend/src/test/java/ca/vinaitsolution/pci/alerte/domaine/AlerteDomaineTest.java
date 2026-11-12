package ca.vinaitsolution.pci.alerte.domaine;

import ca.vinaitsolution.pci.alerte.domaine.entite.Alerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.ParametresAlerte;
import ca.vinaitsolution.pci.alerte.domaine.entite.Portage;
import ca.vinaitsolution.pci.alerte.domaine.exception.AlerteDejaAccusee;
import ca.vinaitsolution.pci.alerte.domaine.exception.PortageDejaLeve;
import ca.vinaitsolution.pci.alerte.domaine.valeur.AlerteId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CasRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.LeveePortage;
import ca.vinaitsolution.pci.alerte.domaine.valeur.MouvementRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PatientRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PermissionAlerte;
import ca.vinaitsolution.pci.alerte.domaine.valeur.PortageId;
import ca.vinaitsolution.pci.alerte.domaine.valeur.SejourRef;
import ca.vinaitsolution.pci.alerte.domaine.valeur.Signature;
import ca.vinaitsolution.pci.alerte.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.alerte.doublure.AlerteFabrique;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

/** Portage et alerte (ST-05, règles 1, 2, 4, 6, 7 ; CA-2, CA-3). */
class AlerteDomaineTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());
    private static final PatientRef PATIENT = new PatientRef(UUID.randomUUID());

    @ParameterizedTest
    @CsvSource({"2026-09-30, false", "2026-10-01, true", "2026-11-30, true"})
    void doitEtreActifDepuisSonDebutTantQuIlNestPasLeve(LocalDate jour, boolean attendu) {
        // Arrange
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);

        // Act
        boolean estActif = portage.estActifLe(jour);

        // Assert
        assertThat(estActif).isEqualTo(attendu);
    }

    @ParameterizedTest
    @CsvSource({"2026-10-15, true", "2026-10-16, false"})
    void doitCesserLeLendemainDeSaFin(LocalDate jour, boolean attendu) {
        // Arrange
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);
        portage.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-15")));

        // Act
        boolean estActif = portage.estActifLe(jour);

        // Assert
        assertThat(estActif).isEqualTo(attendu);
    }

    @Test
    void doitRefuserDeLeverDeuxFois() {
        // Arrange
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);
        portage.lever(AlerteFabrique.levee(LocalDate.parse("2026-10-15")));
        LeveePortage seconde = AlerteFabrique.levee(LocalDate.parse("2026-10-20"));

        // Act & Assert
        assertThatExceptionOfType(PortageDejaLeve.class).isThrownBy(() -> portage.lever(seconde));
    }

    @Test
    void doitRefuserUneFinAvantLeDebut() {
        // Arrange
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);
        LeveePortage anterieure = AlerteFabrique.levee(LocalDate.parse("2026-09-30"));

        // Act & Assert
        assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(() -> portage.lever(anterieure));
    }

    @Test
    void doitEmettreUneAlerteEnAttenteSurLeMouvement() {
        // Arrange
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);
        MouvementRef mouvement = AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30"));

        // Act
        Alerte alerte = AlerteFabrique.alerte(portage, mouvement);

        // Assert
        assertThat(alerte.origine()).isEqualTo(new Alerte.Origine(portage.id(), PATIENT, AlerteFabrique.EPC));
        assertThat(alerte.mouvement()).isEqualTo(mouvement);
        assertThat(alerte.emiseLe()).isEqualTo(AlerteFabrique.MAINTENANT);
        assertThat(alerte.accuse()).isEmpty();
    }

    @Test
    void doitAccuserUneSeuleFois() {
        // Arrange
        Alerte alerte = AlerteFabrique.alerte(AlerteFabrique.portage(LOCATAIRE, PATIENT),
                AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30")));
        alerte.accuser(AlerteFabrique.CONSEILLERE);

        // Act & Assert
        assertThatExceptionOfType(AlerteDejaAccusee.class).isThrownBy(() -> alerte.accuser(AlerteFabrique.CONSEILLERE));
    }

    @Test
    void doitRemplacerLaDesignation() {
        // Arrange
        ParametresAlerte parametres = ParametresAlerte.initiaux(LOCATAIRE);
        ParametresAlerte.Designation nouvelle = new ParametresAlerte.Designation(Optional.of(new CatalogueRef(UUID.randomUUID())),
                Optional.of(new CatalogueRef(UUID.randomUUID())));

        // Act
        parametres.designer(nouvelle);

        // Assert
        assertThat(parametres.designation()).isEqualTo(nouvelle);
        assertThat(parametres.locataire()).isEqualTo(LOCATAIRE);
    }

    @Test
    void doitNommerChaquePermission() {
        // Act
        String[] codes = Arrays.stream(PermissionAlerte.values()).map(PermissionAlerte::code).toArray(String[]::new);

        // Assert
        assertThat(codes).containsExactly("alerte.lire", "alerte.accuser", "alerte.gerer", "alerte.administrer");
    }

    @ParameterizedTest
    @MethodSource({"nullitesValeurs", "nullitesEntites"})
    void doitRefuserUneValeurObligatoireAbsente(ThrowingCallable construction) {
        // Act & Assert
        assertThatNullPointerException().isThrownBy(construction);
    }

    static Stream<ThrowingCallable> nullitesValeurs() {
        Signature signature = AlerteFabrique.CONSEILLERE;
        MouvementRef mouvement = AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30"));
        ValeurRef agent = AlerteFabrique.EPC;
        LocalDate jour = LocalDate.parse("2026-10-01");
        return Stream.of(() -> new PortageId(null), () -> new AlerteId(null), () -> new PatientRef(null),
                () -> new InstallationRef(null), () -> new SejourRef(null), () -> new ValeurRef(null), () -> new CatalogueRef(null),
                () -> new CasRef(null), () -> new Signature(null, AlerteFabrique.MAINTENANT), () -> new Signature(signature.auteur(), null),
                () -> new LeveePortage(null, agent, signature), () -> new LeveePortage(jour, null, signature),
                () -> new LeveePortage(jour, agent, null),
                () -> new MouvementRef(null, AlerteFabrique.HULL, "A", mouvement.moment()),
                () -> new MouvementRef(mouvement.sejour(), null, "A", mouvement.moment()),
                () -> new MouvementRef(mouvement.sejour(), AlerteFabrique.HULL, null, mouvement.moment()),
                () -> new MouvementRef(mouvement.sejour(), AlerteFabrique.HULL, "A", null));
    }

    static Stream<ThrowingCallable> nullitesEntites() {
        Portage portage = AlerteFabrique.portage(LOCATAIRE, PATIENT);
        Portage.Declaration declaration = portage.declaration();
        Signature signature = AlerteFabrique.CONSEILLERE;
        MouvementRef mouvement = AlerteFabrique.mouvement(LocalDateTime.parse("2026-11-02T08:30"));
        Alerte alerte = AlerteFabrique.alerte(portage, mouvement);
        Alerte.Emission emission = new Alerte.Emission(alerte.id(), LOCATAIRE, AlerteFabrique.MAINTENANT);
        ValeurRef agent = AlerteFabrique.EPC;
        LocalDate jour = LocalDate.parse("2026-10-01");
        return Stream.of(() -> new Portage.Declaration(null, agent, jour, Optional.empty(), signature),
                () -> new Portage.Declaration(PATIENT, null, jour, Optional.empty(), signature),
                () -> new Portage.Declaration(PATIENT, agent, null, Optional.empty(), signature),
                () -> new Portage.Declaration(PATIENT, agent, jour, null, signature),
                () -> new Portage.Declaration(PATIENT, agent, jour, Optional.empty(), null),
                () -> new Portage(null, LOCATAIRE, declaration, Optional.empty()),
                () -> new Portage(portage.id(), null, declaration, Optional.empty()),
                () -> new Portage(portage.id(), LOCATAIRE, null, Optional.empty()),
                () -> new Portage(portage.id(), LOCATAIRE, declaration, null),
                () -> new Alerte.Origine(null, PATIENT, agent), () -> new Alerte.Origine(portage.id(), null, agent),
                () -> new Alerte.Origine(portage.id(), PATIENT, null),
                () -> new Alerte.Emission(null, LOCATAIRE, AlerteFabrique.MAINTENANT),
                () -> new Alerte.Emission(alerte.id(), null, AlerteFabrique.MAINTENANT),
                () -> new Alerte.Emission(alerte.id(), LOCATAIRE, null),
                () -> new Alerte(null, alerte.origine(), mouvement, Optional.empty()),
                () -> new Alerte(emission, null, mouvement, Optional.empty()),
                () -> new Alerte(emission, alerte.origine(), null, Optional.empty()),
                () -> new Alerte(emission, alerte.origine(), mouvement, null),
                () -> AlerteFabrique.alerte(portage, mouvement).accuser(null),
                () -> new ParametresAlerte.Designation(null, Optional.empty()),
                () -> new ParametresAlerte.Designation(Optional.empty(), null),
                () -> new ParametresAlerte(null, ParametresAlerte.Designation.AUCUNE),
                () -> new ParametresAlerte(LOCATAIRE, null), () -> ParametresAlerte.initiaux(LOCATAIRE).designer(null));
    }
}
