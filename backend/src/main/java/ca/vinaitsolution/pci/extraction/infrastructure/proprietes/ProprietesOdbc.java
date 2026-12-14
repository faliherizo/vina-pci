package ca.vinaitsolution.pci.extraction.infrastructure.proprietes;

import ca.vinaitsolution.pci.extraction.application.vue.PointAccesOdbcVue;
import org.springframework.boot.context.properties.ConfigurationProperties;

/** Point d'accès ODBC publié aux pilotes (ST-74) : hôte et port exposés aux postes, base de production. */
@ConfigurationProperties("pci.extraction.odbc")
public record ProprietesOdbc(String hote, int port, String base) {

    public PointAccesOdbcVue pointAcces() {
        return new PointAccesOdbcVue(hote, port, base);
    }
}
