package ca.vinaitsolution.pci.surveillance.doublure;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.RepriseDeCas;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Contrat du port publié {@link RepriseDeCas} (ST-49, LSP), exécuté contre le cas d'utilisation sur doublures et contre l'adaptateur
 * transactionnel sur PostgreSQL réel. Chaque implémentation prépare un tenant où le système source {@value #SYSTEME} fait
 * correspondre {@value #PROGRAMME} au catalogue des programmes et {@value #ETAT} au catalogue des états désignés, avec l'installation
 * {@value #OUVERTE} ouverte depuis 2020 et l'installation {@value #FERMEE} ouverte du 1er janvier 2020 au 1er janvier 2021 (exclu).
 * L'isolation se vérifie entre deux tenants complets : le patient de l'un n'est jamais repris dans l'autre (API1).
 */
public interface RepriseDeCasContrat {

    String SYSTEME = "SPI";
    String PROGRAMME = "BACTERIEMIE";
    String ETAT = "CONFIRME";
    String OUVERTE = "HULL";
    String FERMEE = "ANCIEN";
    String PILOTE = "pilote-1";
    LocalDate DEBUT = LocalDate.parse("2025-03-14");

    /** Tenant préparé et patient de ce tenant. */
    record Tenant(LocataireId locataire, UUID patient) {
    }

    RepriseDeCas reprise();

    /** Prépare un tenant neuf (catalogues désignés, correspondances, installations, patient). */
    Tenant preparer();

    /** Nombre de cas du patient dans le tenant. */
    long nombre(Tenant tenant);

    private static CasReprisVue cas(Tenant tenant, String installation, LocalDate debut) {
        return new CasReprisVue(tenant.patient(), new CasReprisVue.Source(SYSTEME, installation, PROGRAMME, ETAT), debut, PILOTE);
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    default void doitReprendreUnCasDansSonEtatHistorique() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueRepriseCasVue issue = reprise().reprendre(tenant.locataire(), cas(tenant, OUVERTE, DEBUT));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitReprendreUnCasDansUneInstallationFermeeDepuis() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueRepriseCasVue issue = reprise().reprendre(tenant.locataire(), cas(tenant, FERMEE, LocalDate.parse("2020-06-01")));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitCompterCommeDoublonLeMemeCasRepris() {
        // Arrange
        Tenant tenant = preparer();
        reprise().reprendre(tenant.locataire(), cas(tenant, OUVERTE, DEBUT));

        // Act
        IssueRepriseCasVue issue = reprise().reprendre(tenant.locataire(), cas(tenant, OUVERTE, DEBUT));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseCasVue.DOUBLON);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitRefuserUnCasDebuteApresLaFermetureDeLInstallation() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), cas(tenant, FERMEE, LocalDate.parse("2021-01-01"))));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("installationId", "surveillance.reprise.installation-fermee"));
        assertThat(nombre(tenant)).isZero();
    }

    /** Le port borne lui-même le système source qu'il conserve (30 caractères), quelle que soit l'implémentation (revue, mineur 2). */
    @Test
    default void doitRefuserUnSystemeSourceTropLong() {
        // Arrange
        Tenant tenant = preparer();
        CasReprisVue trop = new CasReprisVue(tenant.patient(), new CasReprisVue.Source("SPI-0123456789-0123456789-ABCDE", OUVERTE,
                PROGRAMME, ETAT), DEBUT, PILOTE);

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), trop));

        // Assert
        assertThat(refus).contains(new ErreurChamp("systemeSource", "surveillance.reprise.systeme-source-invalide"));
        assertThat(nombre(tenant)).isZero();
    }

    @Test
    default void doitRefuserDansUnTenantLePatientDUnAutreTenant() {
        // Arrange
        Tenant tenantA = preparer();
        Tenant tenantB = preparer();
        CasReprisVue patientDeA = cas(tenantA, OUVERTE, DEBUT);

        // Act
        Throwable refus = catchThrowable(() -> reprise().reprendre(tenantB.locataire(), patientDeA));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(ExceptionMetier.class,
                metier -> assertThat(metier.code()).isEqualTo("surveillance.patient.introuvable"));
        assertThat(nombre(new Tenant(tenantB.locataire(), tenantA.patient()))).isZero();
        assertThat(nombre(tenantB)).isZero();
        assertThat(nombre(tenantA)).isZero();
    }
}
