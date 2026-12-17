package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ADR 0069 : Hibernate incrémente {@code version_ligne} à chaque mise à jour d'une entité versionnée. Une table dont le rôle
 * applicatif ne peut modifier que certaines colonnes (droit par colonne, comme le nom d'un rôle) doit donc aussi lui permettre de
 * modifier sa version, sinon toute modification échoue en production. Contrat exécuté sous le rôle applicatif de chaque moteur.
 */
public interface DroitsVersionLigneContrat {

    /** Connexion du rôle applicatif, celui de l'API. */
    JdbcClient application();

    /** Tables versionnées dont le rôle applicatif modifie au moins une colonne, mais pas {@code version_ligne}. */
    String requeteTablesModifiablesSansVersion();

    @Test
    default void doitPermettreAuRoleApplicatifDeModifierLaVersionDeChaqueTableQuIlModifie() {
        // Act
        List<String> tables = application().sql(requeteTablesModifiablesSansVersion()).query(String.class).list();

        // Assert
        assertThat(tables).isEmpty();
    }
}
