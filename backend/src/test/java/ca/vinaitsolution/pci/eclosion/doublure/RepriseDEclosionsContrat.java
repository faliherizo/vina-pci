package ca.vinaitsolution.pci.eclosion.doublure;

import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.eclosion.application.port.RepriseDEclosions;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionReprisVue;
import ca.vinaitsolution.pci.eclosion.application.vue.IssueRepriseEclosionVue;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Contrat du port publié {@link RepriseDEclosions} (ST-50, LSP), exécuté contre le cas d'utilisation sur doublures et contre
 * l'adaptateur transactionnel sur PostgreSQL réel. Chaque implémentation prépare un tenant où le système source {@value #SYSTEME} fait
 * correspondre {@value #CATEGORIE} au catalogue des catégories, {@value #AGENT} au catalogue des agents et {@value #MESURE} au
 * catalogue des mesures désignés, avec l'installation {@value #OUVERTE} ouverte depuis 2020, l'installation {@value #FERMEE} ouverte
 * du 1er janvier 2020 au 1er janvier 2021 (exclu) et une installation propre au tenant, de code unique. L'isolation se vérifie entre
 * deux tenants complets : l'installation de l'un n'est jamais reconnue dans l'autre (API1).
 */
public interface RepriseDEclosionsContrat {

    String SYSTEME = "SPI";
    String CATEGORIE = "COURTE";
    String AGENT = "NORO";
    String MESURE = "ISOL";
    String OUVERTE = "HULL";
    String FERMEE = "ANCIEN";
    String PILOTE = "pilote-1";
    LocalDate DEBUT = LocalDate.parse("2025-03-14");

    /** Tenant préparé et code de l'installation qui n'existe que dans ce tenant. */
    record Tenant(LocataireId locataire, String installationPropre) {
    }

    RepriseDEclosions reprise();

    /** Prépare un tenant neuf (catalogues désignés, correspondances, installations). */
    Tenant preparer();

    /** Nombre d'éclosions du tenant. */
    long nombre(Tenant tenant);

    private static EclosionReprisVue eclosion(String numero, List<String> installations, LocalDate debut, Optional<LocalDate> cloture) {
        return new EclosionReprisVue(numero, new EclosionReprisVue.Source(SYSTEME, installations, CATEGORIE, Optional.of(AGENT),
                List.of(MESURE)), new EclosionReprisVue.Periode(debut, cloture), PILOTE);
    }

    private static List<ErreurChamp> erreurs(Runnable action) {
        return assertThatExceptionOfType(ValidationEchouee.class).isThrownBy(action::run).actual().erreurs();
    }

    @Test
    default void doitReprendreUneEclosionClotureeDansSonEtatHistorique() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueRepriseEclosionVue issue = reprise().reprendre(tenant.locataire(), eclosion("SPI-001", List.of(OUVERTE), DEBUT,
                Optional.of(DEBUT.plusDays(20))));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitReprendreUneEclosionOuverteSurPlusieursInstallations() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueRepriseEclosionVue issue = reprise().reprendre(tenant.locataire(), eclosion("SPI-002",
                List.of(OUVERTE, tenant.installationPropre()), DEBUT, Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitReprendreUneEclosionDansUneInstallationFermeeDepuis() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueRepriseEclosionVue issue = reprise().reprendre(tenant.locataire(), eclosion("SPI-003", List.of(FERMEE),
                LocalDate.parse("2020-06-01"), Optional.of(LocalDate.parse("2020-06-30"))));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitRefuserUneEclosionPosterieureALaFermetureDeLInstallation() {
        // Arrange
        Tenant tenant = preparer();
        EclosionReprisVue apres = eclosion("SPI-004", List.of(FERMEE), LocalDate.parse("2021-01-01"), Optional.empty());

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), apres));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("lieux", "eclosion.reprise.installation-fermee"));
        assertThat(nombre(tenant)).isZero();
    }

    @Test
    default void doitCompterCommeDoublonLaMemeEclosionReprise() {
        // Arrange
        Tenant tenant = preparer();
        reprise().reprendre(tenant.locataire(), eclosion("SPI-005", List.of(OUVERTE), DEBUT, Optional.empty()));

        // Act
        IssueRepriseEclosionVue issue = reprise().reprendre(tenant.locataire(), eclosion("SPI-005", List.of(OUVERTE), DEBUT,
                Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.DOUBLON);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    /** R-7 : la plateforme ne renumérote pas ; un numéro pris par une éclosion d'un autre début rejette la ligne. */
    @Test
    default void doitRefuserUnNumeroDejaPrisParUneAutreEclosion() {
        // Arrange
        Tenant tenant = preparer();
        reprise().reprendre(tenant.locataire(), eclosion("SPI-006", List.of(OUVERTE), DEBUT, Optional.empty()));
        EclosionReprisVue homonyme = eclosion("SPI-006", List.of(OUVERTE), DEBUT.plusDays(1), Optional.empty());

        // Act
        Throwable refus = catchThrowable(() -> reprise().reprendre(tenant.locataire(), homonyme));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(ExceptionMetier.class,
                metier -> assertThat(metier.code()).isEqualTo("eclosion.numero.deja-utilise"));
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    /** Le port borne lui-même le système source qu'il conserve (30 caractères), quelle que soit l'implémentation. */
    @Test
    default void doitRefuserUnSystemeSourceTropLong() {
        // Arrange
        Tenant tenant = preparer();
        EclosionReprisVue trop = new EclosionReprisVue("SPI-007", new EclosionReprisVue.Source("SPI-0123456789-0123456789-ABCDE",
                List.of(OUVERTE), CATEGORIE, Optional.empty(), List.of()), new EclosionReprisVue.Periode(DEBUT, Optional.empty()), PILOTE);

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenant.locataire(), trop));

        // Assert
        assertThat(refus).contains(new ErreurChamp("systemeSource", "eclosion.reprise.systeme-source-invalide"));
        assertThat(nombre(tenant)).isZero();
    }

    @Test
    default void doitRefuserDansUnTenantLInstallationDUnAutreTenant() {
        // Arrange
        Tenant tenantA = preparer();
        Tenant tenantB = preparer();
        EclosionReprisVue installationDeA = eclosion("SPI-008", List.of(tenantA.installationPropre()), DEBUT, Optional.empty());

        // Act
        List<ErreurChamp> refus = erreurs(() -> reprise().reprendre(tenantB.locataire(), installationDeA));

        // Assert
        assertThat(refus).containsExactly(new ErreurChamp("lieux", "eclosion.reprise.installation-inconnue"));
        assertThat(nombre(tenantB)).isZero();
        assertThat(nombre(tenantA)).isZero();
    }

    @Test
    default void doitDistinguerLesNumerosDeDeuxTenants() {
        // Arrange
        Tenant tenantA = preparer();
        Tenant tenantB = preparer();
        reprise().reprendre(tenantA.locataire(), eclosion("SPI-009", List.of(OUVERTE), DEBUT, Optional.empty()));

        // Act
        IssueRepriseEclosionVue issue = reprise().reprendre(tenantB.locataire(), eclosion("SPI-009", List.of(OUVERTE), DEBUT,
                Optional.empty()));

        // Assert
        assertThat(issue).isEqualTo(IssueRepriseEclosionVue.REPRISE);
        assertThat(nombre(tenantA)).isEqualTo(1);
        assertThat(nombre(tenantB)).isEqualTo(1);
    }

    /** Identifiant unique d'un code d'installation propre à un tenant. */
    static String codePropre() {
        return "P" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
