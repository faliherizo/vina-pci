package ca.vinaitsolution.pci.extraction.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraDejaRattachee;
import ca.vinaitsolution.pci.extraction.domaine.exception.IdentiteEntraIntrouvable;
import ca.vinaitsolution.pci.extraction.domaine.exception.ModeCompteOdbcNonOffert;
import ca.vinaitsolution.pci.extraction.domaine.valeur.CompteOdbc;
import ca.vinaitsolution.pci.extraction.domaine.valeur.IdentiteEntra;
import ca.vinaitsolution.pci.extraction.domaine.valeur.LibelleCle;
import jakarta.persistence.PersistenceException;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.TransactionDuTenant;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
import jakarta.persistence.EntityManager;
import jakarta.persistence.StoredProcedureQuery;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.sql.SQLException;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

/**
 * Traduction des erreurs de la procédure de rattachement en refus métier (ST-77), et refus constant du moteur sans Entra ID (CA-4). Le
 * passage réel par la procédure est éprouvé par {@code IdentitesEntraSqlServerTest}.
 */
class IdentitesEntraAdaptateurTest {

    @ParameterizedTest
    @ValueSource(ints = {2627, 2601})
    void doitTraduireUneViolationDUniciteEnIdentiteDejaRattachee(int code) {
        // Arrange
        PersistenceException erreur = new PersistenceException("échec", new SQLException("doublon", "23000", code));

        // Act
        RuntimeException traduite = IdentitesEntraAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isInstanceOf(IdentiteEntraDejaRattachee.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {33130, 37525})
    void doitTraduireUnPrincipalIrresoluEnIdentiteIntrouvable(int code) {
        // Arrange
        PersistenceException erreur = new PersistenceException("échec", new RuntimeException(new SQLException("Entra", "S0001", code)));

        // Act
        RuntimeException traduite = IdentitesEntraAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isInstanceOf(IdentiteEntraIntrouvable.class);
    }

    @Test
    void doitLaisserPasserUneAutreErreurDeLaBase() {
        // Arrange
        PersistenceException erreur = new PersistenceException("échec", new SQLException("tenant absent", "S0001", 50201));

        // Act
        RuntimeException traduite = IdentitesEntraAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isSameAs(erreur);
    }

    @Test
    void doitLaisserPasserUneErreurSansCauseSql() {
        // Arrange
        PersistenceException erreur = new PersistenceException("délai dépassé");

        // Act
        RuntimeException traduite = IdentitesEntraAdaptateur.traduire(erreur);

        // Assert
        assertThat(traduite).isSameAs(erreur);
    }

    @Test
    void doitToujoursRefuserLeRattachementSurUnMoteurSansEntra() {
        // Arrange
        CompteOdbc compte = new CompteOdbc(new IdentiteEntra("analyste@organisme.ca").nom(), new LibelleCle("Excel"), new Acteur("pilote"));

        // Act & Assert
        assertThatThrownBy(() -> new IdentitesEntraIndisponiblesAdaptateur().rattacher(new LocataireId(UUID.randomUUID()), compte))
                .isInstanceOf(ModeCompteOdbcNonOffert.class);
    }

    @Test
    void doitAppelerLaProcedureDeRattachementDansLaPorteeDuTenant() {
        // Arrange
        LocataireId locataire = new LocataireId(UUID.randomUUID());
        List<String> portees = new ArrayList<>();
        Map<Object, Object> parametres = new TreeMap<>();
        List<String> procedures = new ArrayList<>();
        TransactionDuTenant transaction = new TransactionDuTenant(new TransactionsFactices(),
                new PorteeLocataire((variable, valeur) -> portees.add(valeur)), new RejeuInterblocage());
        IdentitesEntraAdaptateur adaptateur = new IdentitesEntraAdaptateur(entites(procedures, parametres), transaction);
        CompteOdbc compte = new CompteOdbc(new IdentiteEntra("analyste@organisme.example").nom(), new LibelleCle("Excel"),
                new Acteur("pilote-1"));

        // Act
        adaptateur.rattacher(locataire, compte);

        // Assert
        assertThat(procedures).containsExactly("rapports_interne.rattacher_identite");
        assertThat(parametres).containsExactly(entry(1, "analyste@organisme.example"), entry(2, "Excel"), entry(3, "pilote-1"));
        assertThat(portees).containsExactly(locataire.valeur().toString());
    }

    /** Gestionnaire d'entités réduit à l'appel de procédure : consigne le nom et les paramètres, réussit l'exécution. */
    private static EntityManager entites(List<String> procedures, Map<Object, Object> parametres) {
        StoredProcedureQuery[] appel = new StoredProcedureQuery[1];
        appel[0] = (StoredProcedureQuery) Proxy.newProxyInstance(StoredProcedureQuery.class.getClassLoader(),
                new Class<?>[] {StoredProcedureQuery.class}, (proxy, methode, arguments) -> switch (methode.getName()) {
                    case "setParameter" -> {
                        parametres.put(arguments[0], arguments[1]);
                        yield appel[0];
                    }
                    case "execute" -> true;
                    default -> appel[0];
                });
        return (EntityManager) Proxy.newProxyInstance(EntityManager.class.getClassLoader(), new Class<?>[] {EntityManager.class},
                (proxy, methode, arguments) -> {
                    procedures.add((String) arguments[0]);
                    return appel[0];
                });
    }

    /** Gestionnaire sans base : ouvre une transaction réelle au sens des synchronisations, ce qu'exige la portée du tenant. */
    private static final class TransactionsFactices extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            // Aucune ressource.
        }

        @Override
        protected void doCommit(DefaultTransactionStatus statut) {
            // Rien à valider.
        }

        @Override
        protected void doRollback(DefaultTransactionStatus statut) {
            // Rien à annuler.
        }
    }
}
