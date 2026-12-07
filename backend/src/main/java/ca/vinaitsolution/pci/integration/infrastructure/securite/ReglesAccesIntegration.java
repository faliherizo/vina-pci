package ca.vinaitsolution.pci.integration.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Matrice route × permission du module integration (ST-01). La réception est une permission distincte, à attribuer au seul
 * compte de service du moteur d'interface : il dépose des messages mais ne lit ni ne configure rien.
 */
@Component
public class ReglesAccesIntegration implements ReglesAcces {

    public static final String LIRE = "integration.lire";
    public static final String ADMINISTRER = "integration.administrer";
    public static final String RECEVOIR = "integration.recevoir";
    /**
     * Charger un lot de migration (ST-27) et reprendre le système maison (ST-47 à ST-50, ADR 0050) : crée des portages, données
     * cliniques qui déclenchent l'alerte à l'admission, sans {@code alerte.gerer}, des précautions additionnelles sans
     * {@code precaution.gerer}, des cas de surveillance historiques sans permission de déclaration (ADR 0053), et des éclosions
     * historiques sans {@code eclosion.gerer} ni portée d'installation (ST-50), et les dossiers des usagers absents sans
     * {@code patient.creer} (ST-53, ADR 0050). Le tenant ne la confie qu'au pilote de la reprise.
     */
    public static final String MIGRER = "integration.migrer";
    static final String CHEMIN = "/api/v1/integration";

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ADMINISTRER, RECEVOIR, MIGRER);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(HttpMethod.GET, CHEMIN + "/connecteurs", CHEMIN + "/exceptions", CHEMIN + "/ecouteurs").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, CHEMIN + "/connecteurs", CHEMIN + "/connecteurs/*/desactivation",
                        CHEMIN + "/connecteurs/*/reactivation").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, CHEMIN + "/connecteurs/*/messages").hasAuthority(RECEVOIR)
                .requestMatchers(HttpMethod.POST, CHEMIN + "/connecteurs/*/lots").hasAuthority(MIGRER)
                .requestMatchers(HttpMethod.GET, CHEMIN + "/lots", CHEMIN + "/reprises", CHEMIN + "/reprises/gabarit",
                        CHEMIN + "/reprises/precautions/gabarit", CHEMIN + "/reprises/cas/gabarit", CHEMIN + "/reprises/eclosions/gabarit",
                        CHEMIN + "/reprises/*/rejets")
                .hasAuthority(MIGRER)
                .requestMatchers(HttpMethod.POST, CHEMIN + "/reprises/portages", CHEMIN + "/reprises/precautions", CHEMIN + "/reprises/cas",
                        CHEMIN + "/reprises/eclosions")
                .hasAuthority(MIGRER);
    }
}
