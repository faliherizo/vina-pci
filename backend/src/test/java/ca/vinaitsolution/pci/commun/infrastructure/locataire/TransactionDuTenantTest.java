package ca.vinaitsolution.pci.commun.infrastructure.locataire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.persistance.RejeuInterblocage;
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
 * ST-77, ADR 0068 : une transaction victime d'un interblocage est rejouée à sa frontière, dans la portée du tenant ; imbriquée, elle
 * laisse la transaction appelante rejouer l'ensemble ; toute autre erreur ne l'est jamais. Le décompte des tentatives et les attentes
 * relèvent de {@code RejeuInterblocageTest}.
 */
class TransactionDuTenantTest {

    private static final LocataireId LOCATAIRE = new LocataireId(UUID.randomUUID());

    private final List<String> declarations = new ArrayList<>();
    private final List<Long> attentes = new ArrayList<>();
    private final PorteeLocataire portee = new PorteeLocataire((variable, valeur) -> declarations.add(valeur));
    private final RejeuInterblocage rejeu = new RejeuInterblocage(attentes::add);
    private final TransactionDuTenant transaction = new TransactionDuTenant(new TransactionsFactices(), portee, rejeu);

    @Test
    void doitRejouerLaVictimeDUnInterblocageDansLaPorteeDuTenant() {
        // Arrange
        AtomicInteger essais = new AtomicInteger();

        // Act
        String resultat = transaction.obtenir(LOCATAIRE, () -> victimeUneFois(essais));

        // Assert
        assertThat(resultat).isEqualTo("fait");
        assertThat(declarations).containsExactly(LOCATAIRE.valeur().toString(), LOCATAIRE.valeur().toString());
        assertThat(attentes).containsExactly(200L);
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
        assertThat(essais).hasValue(5);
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
