package ca.vinaitsolution.pci.commun.infrastructure.sgbd.sqlserver;

import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * Seconde défense de l'isolation sur SQL Server (ST-70 b, ADR 0067) : toute source de données de l'API efface le contexte de session
 * à chaque emprunt d'une connexion. {@link ContexteSessionSqlServer} l'efface déjà avant la fin de chaque transaction, mais Spring
 * journalise sans la propager une exception levée à cet instant ; une connexion rendue au pool garderait alors le tenant précédent.
 * L'effacement à l'emprunt ferme cette brèche au prix d'un aller-retour par emprunt.
 */
@Component
@ConditionalOnProperty(name = "pci.sgbd.moteur", havingValue = "sqlserver")
public class ContexteEffaceALEmprunt implements BeanPostProcessor {

    @Override
    public Object postProcessAfterInitialization(Object bean, String nom) {
        if (bean instanceof DataSource source && !(bean instanceof SourceEffacantLeContexte)) {
            return new SourceEffacantLeContexte(source);
        }
        return bean;
    }
}
