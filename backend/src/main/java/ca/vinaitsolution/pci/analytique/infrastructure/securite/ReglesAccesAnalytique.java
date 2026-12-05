package ca.vinaitsolution.pci.analytique.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.securite.ReglesAcces;
import ca.vinaitsolution.pci.analytique.domaine.valeur.PermissionAnalytique;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.AndRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;

/**
 * Matrice route × permission du module analytique (ST-08) : consulter et exporter (lire), administrer les indicateurs ;
 * l'export nominatif est décidé par le gestionnaire selon {@code analytique.exporter-nominatif} (sinon dé-identifié, CA-2) ; taux ventilés
 * et calendrier financier (ST-16 b), l'axe médecin exigeant {@code analytique.ventiler-medecin} ; tranches d'âge (ST-36 b) : lues avec
 * {@code analytique.lire}, définies avec {@code analytique.administrer} ; comparaison de courbes (ST-35) en lecture ; flux d'extraction
 * dé-identifiés pour Excel et Power BI (ST-45) en lecture.
 */
@Component
public class ReglesAccesAnalytique implements ReglesAcces {

    public static final String LIRE = PermissionAnalytique.LIRE.code();
    public static final String ADMINISTRER = PermissionAnalytique.ADMINISTRER.code();
    public static final String EXPORTER_NOMINATIF = PermissionAnalytique.EXPORTER_NOMINATIF.code();
    public static final String VENTILER_MEDECIN = PermissionAnalytique.VENTILER_MEDECIN.code();
    static final String RACINE = "/api/v1/analytique";
    static final String VENTILATION = RACINE + "/indicateurs/*/resultat/ventilation";
    static final String VENTILATION_PAR_PERIODE = VENTILATION + "/periodes";
    static final String EXERCICES = RACINE + "/exercices";
    static final String TRANCHES_AGE = RACINE + "/tranches-age";
    /**
     * Flux d'extraction (ST-45, ADR 0049) : seules routes ouvertes à une clé d'extraction ; {@code PorteeExtraction} en garde une copie
     * égale, vérifiée par test.
     */
    public static final String FLUX = RACINE + "/flux";

    /** Axes nommant une personne : médecin du séjour (ST-16 b) et chirurgien de l'intervention (ST-37, ADR 0046). */
    private static final Set<String> AXES_NOMINATIFS = Set.of("MEDECIN", "CHIRURGIEN");

    /**
     * Taux ventilé par médecin (ST-16 b, règle 13) ou par chirurgien (ST-37), seul ou croisé avec les périodes (ST-27) : mêmes routes,
     * mais un taux nominatif exige sa propre permission, dès la couche HTTP comme dans le gestionnaire.
     */
    private static final RequestMatcher VENTILATION_PAR_MEDECIN = new AndRequestMatcher(
            new OrRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, VENTILATION),
                    PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, VENTILATION_PAR_PERIODE)),
            requete -> AXES_NOMINATIFS.contains(Objects.requireNonNullElse(requete.getParameter("axe"), "")));

    @Override
    public Set<String> permissions() {
        return Set.of(LIRE, ADMINISTRER, EXPORTER_NOMINATIF, VENTILER_MEDECIN);
    }

    @Override
    public void appliquer(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry autorisations) {
        autorisations.requestMatchers(VENTILATION_PAR_MEDECIN).hasAllAuthorities(LIRE, VENTILER_MEDECIN)
                .requestMatchers(HttpMethod.GET, RACINE + "/indicateurs", RACINE + "/indicateurs/*/resultat",
                        RACINE + "/indicateurs/*/resultat/export", RACINE + "/courbe", RACINE + "/courbe/comparaison", RACINE + "/parametres", VENTILATION,
                        VENTILATION_PAR_PERIODE, EXERCICES, TRANCHES_AGE, FLUX + "/cas", FLUX + "/indicateurs/*")
                .hasAuthority(LIRE)
                .requestMatchers(HttpMethod.GET, EXERCICES + "/generation").hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, EXERCICES, TRANCHES_AGE).hasAuthority(ADMINISTRER)
                .requestMatchers(HttpMethod.POST, RACINE + "/exports/cas").hasAuthority(LIRE)
                .requestMatchers(HttpMethod.POST, RACINE + "/indicateurs", RACINE + "/indicateurs/*/revision").hasAuthority(ADMINISTRER);
    }
}
