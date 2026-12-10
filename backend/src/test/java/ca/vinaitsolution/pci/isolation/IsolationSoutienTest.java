package ca.vinaitsolution.pci.isolation;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteePlateforme;
import ca.vinaitsolution.pci.support.IntegrationPostgres;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

/**
 * RLS des billets de soutien sous le rôle applicatif réel (ADR 0060) : un tenant ne voit ni ne modifie le billet d'un autre ; la
 * portée plateforme lit et met à jour le suivi, mais n'ouvre jamais un billet dans un tenant ni n'écrit une capture.
 */
class IsolationSoutienTest extends IntegrationPostgres {

    private static final String INSERTION = "INSERT INTO soutien.billet (locataire_id, id, demandeur, titre, description, ecran, "
            + "a_capture, cree_le, priorite, statut, echeance_prise_en_charge, echeance_resolution) VALUES (:locataire, :id, 'sujet', "
            + "'Titre', 'Description', '/', false, now(), 'P3', 'NOUVEAU', now(), now())";
    private final UUID proprietaire = UUID.randomUUID();
    private final UUID billet = UUID.randomUUID();

    @Autowired
    private PorteeLocataire porteeLocataire;

    @Autowired
    private PorteePlateforme porteePlateforme;

    @Autowired
    private JdbcClient jdbc;

    @Autowired
    private TransactionTemplate transaction;

    @BeforeEach
    void ouvrirUnBillet() {
        proprietaire().sql(INSERTION).param("locataire", proprietaire).param("id", billet).update();
    }

    @Test
    void doitCacherLeBilletAUnAutreTenant() {
        // Act
        Long visibles = sousTenant(UUID.randomUUID(), "SELECT count(*) FROM soutien.billet WHERE id = :id");

        // Assert
        assertThat(visibles).isZero();
    }

    @Test
    void doitEmpecherUnAutreTenantDeModifierLeSuivi() {
        // Act
        Long modifies = sousTenant(UUID.randomUUID(), "UPDATE soutien.billet SET statut = 'FERME' WHERE id = :id");

        // Assert
        assertThat(modifies).isZero();
    }

    @Test
    void doitMontrerEtLaisserSuivreLeBilletEnPorteePlateforme() {
        // Act
        Long modifies = transaction.execute(statut -> {
            porteePlateforme.appliquer();
            return (long) jdbc.sql("UPDATE soutien.billet SET statut = 'PRIS_EN_CHARGE' WHERE id = :id").param("id", billet).update();
        });

        // Assert
        assertThat(modifies).isOne();
    }

    @Test
    void doitInterdireALaPorteePlateformeDOuvrirUnBilletDansUnTenant() {
        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class).isThrownBy(() -> transaction.executeWithoutResult(statut -> {
            porteePlateforme.appliquer();
            jdbc.sql(INSERTION).param("locataire", proprietaire).param("id", UUID.randomUUID()).update();
        }));
    }

    @Test
    void doitInterdireALaPorteePlateformeDEcrireUneCapture() {
        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class).isThrownBy(() -> transaction.executeWithoutResult(statut -> {
            porteePlateforme.appliquer();
            jdbc.sql("INSERT INTO soutien.capture_billet (locataire_id, billet_id, type_capture, contenu) VALUES (:locataire, :id, "
                    + "'PNG', '\\x00'::bytea)").param("locataire", proprietaire).param("id", billet).update();
        }));
    }

    @Test
    void doitInterdireAuTenantDeConsignerUneConsultation() {
        // Act & Assert
        assertThatExceptionOfType(DataAccessException.class).isThrownBy(() -> transaction.executeWithoutResult(statut -> {
            porteeLocataire.appliquer(new LocataireId(proprietaire));
            jdbc.sql("INSERT INTO soutien.consultation_capture (locataire_id, id, billet_id, operateur, consultee_le) VALUES "
                    + "(:locataire, :id, :billet, 'faux', now())").param("locataire", proprietaire).param("id", UUID.randomUUID())
                    .param("billet", billet).update();
        }));
    }

    private Long sousTenant(UUID locataire, String sql) {
        return transaction.execute(statut -> {
            porteeLocataire.appliquer(new LocataireId(locataire));
            return sql.startsWith("SELECT") ? jdbc.sql(sql).param("id", billet).query(Long.class).single()
                    : (long) jdbc.sql(sql).param("id", billet).update();
        });
    }
}
