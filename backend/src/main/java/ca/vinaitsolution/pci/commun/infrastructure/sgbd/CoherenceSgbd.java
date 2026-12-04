package ca.vinaitsolution.pci.commun.infrastructure.sgbd;

import ca.vinaitsolution.pci.commun.infrastructure.proprietes.ProprietesSgbd;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Refuse de démarrer si le moteur déclaré ({@code pci.sgbd.moteur}) ne correspond pas à l'URL de connexion : un dialecte appliqué
 * au mauvais moteur produirait des erreurs SQL à l'exécution, ou pire une isolation des tenants inopérante (ADR 0039).
 */
@Component
public class CoherenceSgbd {

    public CoherenceSgbd(ProprietesSgbd proprietes, @Value("${spring.datasource.url}") String urlJdbc) {
        if (!proprietes.moteur().designe(urlJdbc)) {
            throw new IllegalStateException("Le moteur déclaré " + proprietes.moteur()
                    + " ne correspond pas à l'URL de connexion (pci.sgbd.moteur, ADR 0039)");
        }
    }
}
