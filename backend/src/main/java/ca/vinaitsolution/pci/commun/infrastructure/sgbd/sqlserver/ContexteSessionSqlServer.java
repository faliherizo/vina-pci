package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import ca.vinaitsolution.pci.commun.infrastructure.locataire.ContexteSession;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.VariableSession;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.orm.jpa.EntityManagerHolder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.EnumMap;
import java.util.Map;

/**
 * Contexte de session SQL Server ({@code sp_set_session_context}), lu par les prédicats de sécurité ({@code SESSION_CONTEXT}) ;
 * ADR 0063. Contrairement à {@code set_config(..., true)} de PostgreSQL, le contexte vit autant que la <em>connexion</em> : rendue
 * au pool, elle le garderait pour la requête suivante, peut-être d'un autre tenant. Les deux clés sont donc effacées avant la fin de
 * la transaction (validation comme annulation), sur la connexion de la transaction ; déclarer sans transaction réelle est refusé
 * (sous {@code SUPPORTS}, la connexion serait rendue au pool avant l'effacement).
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
public class ContexteSessionSqlServer implements ContexteSession {

    private static final Map<VariableSession, String> CLES = cles();
    static final String EFFACER = "EXEC sp_set_session_context @key = N'app.locataire_id', @value = NULL; "
            + "EXEC sp_set_session_context @key = N'app.portee', @value = NULL";

    private final JdbcClient jdbc;

    public ContexteSessionSqlServer(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void declarer(VariableSession variable, String valeur) {
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException("Contexte de session SQL Server déclaré hors transaction : il survivrait à la requête");
        }
        jdbc.sql("EXEC sp_set_session_context @key = :cle, @value = :valeur").param("cle", CLES.get(variable)).param("valeur", valeur)
                .update();
        // Les synchronisations sont suspendues avec la transaction (REQUIRES_NEW) : chaque transaction réelle a son effacement.
        if (TransactionSynchronizationManager.getSynchronizations().stream().noneMatch(Effacement.class::isInstance)) {
            TransactionSynchronizationManager.registerSynchronization(new Effacement());
        }
    }

    private static Map<VariableSession, String> cles() {
        Map<VariableSession, String> cles = new EnumMap<>(VariableSession.class);
        cles.put(VariableSession.LOCATAIRE, "app.locataire_id");
        cles.put(VariableSession.PORTEE, "app.portee");
        return cles;
    }

    /**
     * Une seule par transaction, quel que soit le nombre de déclarations : efface les deux clés. À la validation, les écritures JPA
     * en attente partent d'abord : Hibernate ne les enverrait qu'à la validation elle-même, après l'effacement, et les prédicats de
     * sécurité leur masqueraient alors les lignes (ST-70 c). L'effacement se fait ensuite dans {@code beforeCommit}, dont une erreur
     * annule la transaction et remonte à l'appelant ; dans {@code beforeCompletion}, Spring la journaliserait sans la propager, et une
     * victime d'interblocage, que le moteur a déjà annulée, passerait pour validée (écriture perdue sans signal, ST-77).
     * {@code beforeCompletion} n'efface donc que sur le chemin de l'annulation.
     */
    private final class Effacement implements TransactionSynchronization {

        private boolean isEfface;

        @Override
        public void beforeCommit(boolean lectureSeule) {
            TransactionSynchronizationManager.getResourceMap().values().stream().filter(EntityManagerHolder.class::isInstance)
                    .map(EntityManagerHolder.class::cast).forEach(detenteur -> detenteur.getEntityManager().flush());
            effacer();
        }

        @Override
        public void beforeCompletion() {
            if (!isEfface) {
                effacer();
            }
        }

        private void effacer() {
            jdbc.sql(EFFACER).update();
            isEfface = true;
        }
    }
}
