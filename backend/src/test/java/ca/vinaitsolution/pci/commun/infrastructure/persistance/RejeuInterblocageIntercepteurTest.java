package ca.vinaitsolution.pci.commun.infrastructure.persistance;

import ca.vinaitsolution.pci.commun.application.commande.gestionnaire.EssaiRejeuGestionnaire;
import ca.vinaitsolution.pci.commun.application.vue.PermissionsEffectivesVue;
import ca.vinaitsolution.pci.commun.infrastructure.securite.CatalogueModules;
import ca.vinaitsolution.pci.commun.infrastructure.securite.ConvertisseurJeton;
import ca.vinaitsolution.pci.commun.infrastructure.securite.DecodeurControle;
import ca.vinaitsolution.pci.commun.infrastructure.securite.FiltreModules;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

/**
 * ADR 0068 : l'intercepteur de rejeu enveloppe tout gestionnaire, et il est le plus extérieur. Un aspect transactionnel, comme
 * celui du journal de configuration, s'exécute dedans : sinon la victime serait imbriquée dans une transaction ouverte et ne
 * serait jamais rejouée.
 */
class RejeuInterblocageIntercepteurTest {

    private final AnnotationConfigApplicationContext contexte = new AnnotationConfigApplicationContext(Montage.class);
    private final EssaiRejeuGestionnaire gestionnaire = contexte.getBean(EssaiRejeuGestionnaire.class);
    private final Victime victime = contexte.getBean(Victime.class);

    @AfterEach
    void fermer() {
        contexte.close();
    }

    @Test
    void doitRejouerLeGestionnaireEnveloppantLaTransactionDUnAspectSansOrdre() throws Throwable {
        // Arrange
        gestionnaire.echouerAvec(new CannotAcquireLockException("victime", new SQLException("deadlock", "40001", 1205)));

        // Act
        String resultat = gestionnaire.traiter("commande");

        // Assert
        assertThat(resultat).isEqualTo("commande");
        assertThat(gestionnaire.appels()).isEqualTo(2);
    }

    @Test
    void doitConvertirUneExceptionVerifieeInattendueSansLaRejouer() {
        // Arrange
        gestionnaire.echouerAvec(new IOException("inattendue"));

        // Act
        Throwable erreur = catchThrowable(() -> gestionnaire.traiter("commande"));

        // Assert
        assertThat(erreur).isInstanceOf(IllegalStateException.class).hasCauseInstanceOf(IOException.class);
        assertThat(gestionnaire.appels()).isEqualTo(1);
    }

    @Test
    void doitPropagerUneErreurTelleQuelle() {
        // Arrange
        gestionnaire.echouerAvec(new AssertionError("erreur"));

        // Act
        Throwable erreur = catchThrowable(() -> gestionnaire.traiter("commande"));

        // Assert
        assertThat(erreur).isInstanceOf(AssertionError.class);
        assertThat(gestionnaire.appels()).isEqualTo(1);
    }

    /** Le décodage du jeton lit le registre des tenants et les clés d'extraction, hors de tout gestionnaire. */
    @Test
    void doitRejouerLeDecodageDuJetonVictimeDUnInterblocage() {
        // Arrange
        DecodeurControle decodeur = contexte.getBean(DecodeurControle.class);

        // Act
        Jwt jeton = decodeur.decode("jeton");

        // Assert
        assertThat(jeton).isSameAs(JETON);
        assertThat(victime.appels()).isEqualTo(2);
    }

    /** La conversion du jeton résout les permissions et lit les modules inactifs du tenant, hors de tout gestionnaire. */
    @Test
    void doitRejouerLaConversionDuJetonVictimeDUnInterblocage() {
        // Arrange
        ConvertisseurJeton convertisseur = contexte.getBean(ConvertisseurJeton.class);

        // Act
        AbstractAuthenticationToken authentification = convertisseur.convert(JETON);

        // Assert
        assertThat(authentification.getDetails()).isEqualTo(RESOLUES);
        assertThat(victime.appels()).isEqualTo(2);
    }

    private static final Jwt JETON = Jwt.withTokenValue("jeton").header("alg", "HS256").subject("sujet")
            .claim("locataire", "0f3c2b1a-0000-4000-8000-00000000d3a0").issuedAt(Instant.EPOCH).build();
    private static final PermissionsEffectivesVue RESOLUES = new PermissionsEffectivesVue(Set.of("patient.lire"), Map.of());

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    static class Montage {

        @Bean
        RejeuInterblocage rejeuInterblocage() {
            return new RejeuInterblocage(attente -> { });
        }

        @Bean
        RejeuInterblocageIntercepteur rejeuInterblocageIntercepteur(RejeuInterblocage rejeu) {
            return new RejeuInterblocageIntercepteur(rejeu);
        }

        @Bean
        PlatformTransactionManager transactions(RejeuInterblocage rejeu) {
            TransactionsFactices transactions = new TransactionsFactices();
            transactions.addListener(rejeu);
            return transactions;
        }

        @Bean
        TransactionEnveloppante transactionEnveloppante(PlatformTransactionManager transactions) {
            return new TransactionEnveloppante(new TransactionTemplate(transactions));
        }

        @Bean
        EssaiRejeuGestionnaire essaiRejeuGestionnaire() {
            return new EssaiRejeuGestionnaire();
        }

        @Bean
        Victime victime() {
            return new Victime();
        }

        @Bean
        DecodeurControle decodeurControle(Victime victime) {
            return new DecodeurControle(jeton -> victime.lire(JETON));
        }

        @Bean
        ConvertisseurJeton convertisseurJeton(Victime victime) {
            return new ConvertisseurJeton((locataire, sujet) -> victime.lire(RESOLUES),
                    new FiltreModules(new CatalogueModules(List.of()), locataire -> Set.of()));
        }
    }

    /** Lecture en base choisie comme victime d'un interblocage à son premier essai. */
    static final class Victime {

        private int appels;

        <T> T lire(T valeur) {
            appels++;
            if (appels == 1) {
                throw new CannotAcquireLockException("victime", new SQLException("deadlock", "40001", 1205));
            }
            return valeur;
        }

        int appels() {
            return appels;
        }
    }

    /**
     * Aspect qui ouvre une transaction autour du gestionnaire, comme le journal de configuration (MT-05). Il se place juste après le
     * rejeu, avant tout autre : le rejeu doit rester strictement le premier, quel que soit l'ordre d'enregistrement des aspects.
     */
    @Aspect
    @Order(Ordered.HIGHEST_PRECEDENCE + 1)
    static class TransactionEnveloppante {

        private final TransactionTemplate transaction;

        TransactionEnveloppante(TransactionTemplate transaction) {
            this.transaction = transaction;
        }

        @Around("execution(public * ca.vinaitsolution.pci..application.*.gestionnaire.*Gestionnaire.traiter(..))")
        public Object envelopper(ProceedingJoinPoint point) {
            return transaction.execute(statut -> RejeuInterblocageIntercepteur.poursuivre(point));
        }
    }

    /** Gestionnaire sans base : ouvre une transaction réelle au sens des synchronisations. */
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
