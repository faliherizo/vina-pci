package ca.vinaitsolution.pci.alerte.doublure;

import ca.vinaitsolution.pci.alerte.application.port.RepriseDePortages;
import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.domaine.exception.ExceptionMetier;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * Contrat du port publié {@link RepriseDePortages} (ST-47, LSP), exécuté contre le cas d'utilisation sur doublures et contre
 * l'adaptateur transactionnel sur PostgreSQL réel. Chaque implémentation prépare un tenant complet où le système source
 * {@value #SYSTEME} fait correspondre {@value #AGENT} au catalogue des agents désigné, avec un patient de ce tenant. L'isolation se
 * vérifie entre deux tenants complets : le patient de l'un n'est jamais repris dans l'autre (API1).
 */
public interface RepriseDePortagesContrat {

    String SYSTEME = "SPI";
    String AGENT = "SARM";
    LocalDate DEBUT = LocalDate.parse("2025-03-14");

    /** Tenant préparé et patient de ce tenant. */
    record Tenant(LocataireId locataire, UUID patient) {
    }

    RepriseDePortages reprise();

    /** Prépare un tenant neuf (catalogue des agents désigné, correspondance, patient). */
    Tenant preparer();

    /** Nombre de portages de ce patient dans ce tenant. */
    long nombre(Tenant tenant);

    private static PortageReprisVue portage(Tenant tenant) {
        return new PortageReprisVue(tenant.patient(), new PortageReprisVue.Source(SYSTEME, AGENT), DEBUT, Optional.empty(),
                new Acteur("pilote-contrat"), PortageReprisVue.Origine.AUCUNE);
    }

    @Test
    default void doitReprendreUnPortageActif() {
        // Arrange
        Tenant tenant = preparer();

        // Act
        IssueReprisePortageVue issue = reprise().reprendre(tenant.locataire(), portage(tenant));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.REPRIS);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitCompterCommeDoublonLeMemePortageRepris() {
        // Arrange
        Tenant tenant = preparer();
        reprise().reprendre(tenant.locataire(), portage(tenant));

        // Act
        IssueReprisePortageVue issue = reprise().reprendre(tenant.locataire(), portage(tenant));

        // Assert
        assertThat(issue).isEqualTo(IssueReprisePortageVue.DOUBLON);
        assertThat(nombre(tenant)).isEqualTo(1);
    }

    @Test
    default void doitRefuserDansUnTenantLePatientDUnAutreTenant() {
        // Arrange
        Tenant tenantA = preparer();
        Tenant tenantB = preparer();
        PortageReprisVue patientDeA = portage(tenantA);

        // Act
        Throwable refus = catchThrowable(() -> reprise().reprendre(tenantB.locataire(), patientDeA));

        // Assert
        assertThat(refus).isInstanceOfSatisfying(ExceptionMetier.class,
                metier -> assertThat(metier.code()).isEqualTo("alerte.patient.introuvable"));
        assertThat(nombre(new Tenant(tenantB.locataire(), tenantA.patient()))).isZero();
        assertThat(nombre(tenantB)).isZero();
        assertThat(nombre(tenantA)).isZero();
    }
}
