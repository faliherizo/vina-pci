package ca.vinaitsolution.pci.precaution.doublure;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.port.RepriseDePrecautions;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Contrat du port publié {@link RepriseDePrecautions} (ST-48, LSP), exécuté contre le cas d'utilisation sur doublures et contre
 * l'adaptateur transactionnel sur PostgreSQL réel. Chaque implémentation prépare un tenant où le système source {@value #SYSTEME}
 * fait correspondre {@value #TYPE}, {@value #MOTIF} et {@value #LEVEE} aux catalogues désignés, avec l'installation active
 * {@value #ACTIVE} et l'installation fermée {@value #FERMEE}. L'isolation se vérifie entre deux tenants complets : le patient de
 * l'un n'est jamais repris dans l'autre (API1).
 */
public interface RepriseDePrecautionsContrat {

    String SYSTEME = "SPI";
    String TYPE = "ISO-CONTACT";
    String MOTIF = "SARM";
    String LEVEE = "NEG";
    String ACTIVE = "HULL";
    String FERMEE = "ANCIEN";
    LocalDateTime DEBUT = LocalDateTime.parse("2025-03-14T08:30");

    /** Tenant préparé et patient de ce tenant. */
    record Tenant(LocataireId locataire, UUID patient) {
    }

    RepriseDePrecautions reprise();

    /** Prépare un tenant neuf (catalogues désignés, correspondances, installations, patient). */
    Tenant preparer();

    /** Nombre de précautions du patient dans le tenant. */
    long nombre(Tenant tenant);

    private static PrecautionReprisVue precaution(Tenant tenant, String installation, Optional<PrecautionReprisVue.Levee> levee) {
        return new PrecautionReprisVue(tenant.patient(), new PrecautionReprisVue.Source(SYSTEME, installation, TYPE, MOTIF), DEBUT, levee);
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    default void doitReprendreUnePrecautionEnCours() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueReprisePrecautionVue issue = reprise().reprendre(tenant.locataire(), precaution(tenant, ACTIVE, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePrecautionVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitReprendreUnePrecautionLeveeDansUneInstallationFermeeDepuis() {
        // Arrange
        Tenant tenant = preparer();
        PrecautionReprisVue levee = precaution(tenant, FERMEE, Optional.of(new PrecautionReprisVue.Levee(DEBUT.plusDays(7), LEVEE)));

        // Act
        IssueReprisePrecautionVue issue = reprise().reprendre(tenant.locataire(), levee);

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePrecautionVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitCompterCommeDoublonLaMemePrecautionReprise() {
        // Arrange
        Tenant tenant = preparer();
        reprise().reprendre(tenant.locataire(), precaution(tenant, ACTIVE, Optional.empty()));

        // Act
        IssueReprisePrecautionVue issue = reprise().reprendre(tenant.locataire(), precaution(tenant, ACTIVE, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePrecautionVue.DOUBLON);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitRefuserUnePrecautionEnCoursDansUneInstallationFermee() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), precaution(tenant, FERMEE, Optional.empty())));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("installationId", "precaution.reprise.installation-inactive"));
        assertThat(nombre(tenant)).isZero();
    }

    @Test
    default void doitRefuserUneFinAnterieureAuDebutParLInvariantDuDomaine() {
        // Arrange
        Tenant tenant = preparer();
        PrecautionReprisVue anterieure = precaution(tenant, ACTIVE, Optional.of(new PrecautionReprisVue.Levee(DEBUT.minusHours(1), LEVEE)));

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), anterieure));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("fin", "precaution.periode-invalide"));
        assertThat(nombre(tenant)).isZero();
    }

    @Test
    default void doitRefuserDansUnTenantLePatientDUnAutreTenant() {
        // Arrange
        Tenant tenantA = preparer();
        Tenant tenantB = preparer();
        PrecautionReprisVue patientDeA = precaution(tenantA, ACTIVE, Optional.empty());

        // Act
        Throwable refus = catchThrowable(() -> reprise().reprendre(tenantB.locataire(), patientDeA));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(ExceptionMetier.class,
                metier -> assertThat(metier.code()).isEqualTo("precaution.patient-introuvable"));
        assertThat(nombre(new Tenant(tenantB.locataire(), tenantA.patient()))).isZero();
        assertThat(nombre(tenantB)).isZero();
        assertThat(nombre(tenantA)).isZero();
    }
}
