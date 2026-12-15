package ca.vinaitsolution.pci.locataire.infrastructure.sqlserver;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.port.EffacementTenant;
import ca.vinaitsolution.pci.locataire.domaine.entite.Locataire;
import ca.vinaitsolution.pci.locataire.domaine.port.LocataireRepository;
import ca.vinaitsolution.pci.locataire.domaine.valeur.MotifSuspension;
import ca.vinaitsolution.pci.support.IntegrationSqlServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * Procédure {@code locataire.detruire_tenant} (ADR 0017) appelée par l'adaptateur sur SQL Server (ST-70 d, lot 14) : appel de routine
 * portable, décompte JSON relu, lignes du tenant suspendu détruites, autre tenant intact ; tenant actif refusé.
 */
class EffacementTenantSqlServerTest extends IntegrationSqlServer {

    @Autowired
    private EffacementTenant effacement;

    @Autowired
    private LocataireRepository registre;

    @Test
    void doitDetruireLesLignesDuTenantSuspenduEtEpargnerLesAutres() {
        // Arrange
        LocataireId detruit = InscriptionSqlServer.inscrire(registre);
        LocataireId epargne = InscriptionSqlServer.inscrire(registre);
        creerRole(detruit.valeur(), "DETRUIT");
        creerRole(epargne.valeur(), "EPARGNE");
        suspendre(detruit);

        // Act
        Map<String, Long> decompte = effacement.effacer(detruit);

        // Assert
        assertThat(decompte).containsEntry("identite.role", 1L).doesNotContainKey("locataire.locataire");
        assertThat(compterRoles(detruit.valeur())).isZero();
        assertThat(compterRoles(epargne.valeur())).isEqualTo(1);
        assertThat(registre.charger(detruit).flatMap(Locataire::suspension)).contains(new MotifSuspension("Données détruites (MT-09 b)"));
    }

    @Test
    void doitRefuserLaDestructionDUnTenantActif() {
        // Arrange
        LocataireId actif = InscriptionSqlServer.inscrire(registre);

        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class).isThrownBy(() -> effacement.effacer(actif));
    }

    private void suspendre(LocataireId id) {
        Locataire locataire = registre.charger(id).orElseThrow();
        locataire.suspendre(new MotifSuspension("Fin du contrat signé"));
        registre.mettreAJour(locataire);
    }

    private static void creerRole(UUID locataire, String code) {
        enTenant(locataire, jdbc -> jdbc.sql("INSERT INTO identite.role (locataire_id, id, code, nom) VALUES (:l, NEWID(), :c, :c)")
                .param("l", locataire).param("c", code).update());
    }

    private static long compterRoles(UUID locataire) {
        return enTenant(locataire, jdbc -> jdbc.sql("SELECT COUNT(*) FROM identite.role").query(Long.class).single());
    }
}
