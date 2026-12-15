package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * ST-77 : une transaction victime d'un interblocage est rejouée à sa frontière, dans la portée du tenant, au plus
 * {@value TransactionDuTenant#TENTATIVES} fois ; toute autre erreur, ou une transaction imbriquée, ne l'est jamais.
 */
class TransactionDuTenantTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());

    private final List<String> declarations = new ArrayList<>();
    private final List<Long> attentes = new ArrayList<>();
    private final PorteeLocataire portee = new PorteeLocataire((variable, valeur) -> declarations.add(valeur));
    private final TransactionDuTenant transaction = new TransactionDuTenant(new TransactionsFactices(), portee, attentes::add);

    @Test
    void doitRejouerLaVictimeDUnInterblocageDansLaPorteeDuTenant() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        String resultat = transaction.obtenir(LOCATAIRE, () -> victimeUneFois(essais));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(declarations).containsExactly(LOCATAIRE.valeur().toString(), LOCATAIRE.valeur().toString());
    }

    @Test
    void doitAbandonnerApresLeNombreDeTentatives() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> transaction.executer(LOCATAIRE, () -> {
            essais.incrementAndGet();
            throw interblocage();
        }));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(TransactionDuTenant.TENTATIVES);
        assertThat(attentes).containsExactly(200L, 400L, 600L, 800L);
    }

    @Test
    void doitAttendreReellementPuisSInterrompreSansPerdreLaDemande() {
        // Arrange
        TransactionDuTenant reelle = new TransactionDuTenant(new TransactionsFactices(), portee);
        Thread.currentThread().interrupt();

        // Act
        Throwable erreur = catchThrowable(() -> reelle.executer(LOCATAIRE, () -> {
            throw interblocage();
        }));

        // Assert
        assertThat(erreur).isInstanceOf(IllegalStateException.class).hasCauseInstanceOf(InterruptedException.class);
        assertThat(Thread.interrupted()).isTrue();
    }

    @Test
    void doitPropagerUneAutreErreurSansLaRejouer() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> transaction.executer(LOCATAIRE, () -> {
            essais.incrementAndGet();
            throw new IllegalArgumentException("refus métier");
        }));

        // Assert
        assertThat(erreur).isInstanceOf(IllegalArgumentException.class);
        assertThat(essais).hasValue(1);
    }

    @Test
    void doitLaisserLaTransactionAppelanteRejouerUnGesteImbrique() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        Throwable erreur = catchThrowable(() -> transaction.executer(LOCATAIRE, () -> transaction.executer(LOCATAIRE, () -> {
            essais.incrementAndGet();
            throw interblocage();
        })));

        // Assert
        assertThat(erreur).hasRootCauseInstanceOf(SQLException.class);
        assertThat(essais).hasValue(TransactionDuTenant.TENTATIVES);
    }

    private static String victimeUneFois(AtomicInteger essais) {
        if (essais.incrementAndGet() == 1) {
            throw interblocage();
        }
        return "fait";
    }

    private static RuntimeException interblocage() {
        return new IllegalStateException("procédure", new SQLException("deadlock victim", "40001", 1205));
    }

    /** Gestionnaire sans base : ouvre une transaction réelle au sens des synchronisations, ce qu'exige la portée du tenant. */
    private static final class TransactionsFactices extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {
            // Aucune ressource : seules comptent les synchronisations ouvertes par le gestionnaire abstrait.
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
