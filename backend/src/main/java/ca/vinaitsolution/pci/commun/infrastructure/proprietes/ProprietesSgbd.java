package ca.vinaitsolution.pci.commun.infrastructure.proprietes;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Objects;

/** Moteur de base de données de l'installation (ADR 0039) ; PostgreSQL par défaut. */
@ConfigurationProperties("pci.sgbd")
public record ProprietesSgbd(Moteur moteur) {

    public ProprietesSgbd {
        moteur = Objects.requireNonNullElse(moteur, Moteur.POSTGRESQL);
    }

    /**
     * Moteurs que la plateforme sait viser. PostgreSQL est livré ; SQL Server et Oracle sont les SGBD préconisés par Santé Québec
     * (addenda 03, réponse 54), à réaliser par un adaptateur de dialecte avant leur mise en service.
     */
    public enum Moteur {
        POSTGRESQL("jdbc:postgresql:"),
        SQLSERVER("jdbc:sqlserver:"),
        ORACLE("jdbc:oracle:");

        private final String prefixeUrl;

        Moteur(String prefixeUrl) {
            this.prefixeUrl = prefixeUrl;
        }

        /** Vrai si l'URL JDBC désigne ce moteur : un moteur qui ne correspond pas à la connexion est une erreur de configuration. */
        public boolean designe(String urlJdbc) {
            return urlJdbc != null && urlJdbc.startsWith(prefixeUrl);
        }
    }
}
