package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.application.port.ResolutionPermissions;
import ca.vinaitsolution.pci.commun.application.vue.PermissionsEffectivesVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Autorités = permissions élémentaires (ADR 0007), jamais des rôles.
 * <ul>
 *   <li>Jeton de tenant : permissions <b>résolues côté serveur</b> (rôles et attributions du tenant, MT-07) ; la revendication
 *   {@code permissions} du jeton est ignorée — une révocation prend effet à la requête suivante. La portée par installation
 *   est jointe aux détails de l'authentification ({@link PermissionsEffectivesVue}).</li>
 *   <li>Les permissions des modules désactivés pour le tenant sont retirées (MT-10 a, ADR 0019).</li>
 *   <li>Jeton de plateforme : seules ses permissions {@code plateforme.*} (ADR 0011).</li>
 *   <li>Clé d'extraction (ST-45, ADR 0049) : permissions résolues de la personne, réduites à celles de {@link PorteeExtraction}, et
 *   aucune si la personne n'a plus la permission des clés.</li>
 * </ul>
 */
public class ConvertisseurJeton implements Converter<Jwt, AbstractAuthenticationToken> {

    private final ResolutionPermissions resolution;
    private final FiltreModules filtre;

    public ConvertisseurJeton(ResolutionPermissions resolution, FiltreModules filtre) {
        this.resolution = resolution;
        this.filtre = filtre;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jeton) {
        return ValidateurLocataire.estPlateforme(jeton) ? plateforme(jeton) : tenant(jeton);
    }

    private static AbstractAuthenticationToken plateforme(Jwt jeton) {
        List<SimpleGrantedAuthority> permissions = Optional.ofNullable(
                        jeton.getClaimAsStringList(RevendicationsJeton.PERMISSIONS))
                .orElse(List.of()).stream()
                .filter(permission -> permission.startsWith(RevendicationsJeton.PREFIXE_PLATEFORME))
                .map(SimpleGrantedAuthority::new)
                .toList();
        JwtAuthenticationToken authentification = new JwtAuthenticationToken(jeton, permissions, jeton.getSubject());
        authentification.setDetails(PermissionsEffectivesVue.aucune());
        return authentification;
    }

    private AbstractAuthenticationToken tenant(Jwt jeton) {
        LocataireId locataire = new LocataireId(UUID.fromString(jeton.getClaimAsString(RevendicationsJeton.LOCATAIRE)));
        PermissionsEffectivesVue resolues = filtre.restreindre(locataire, resolution.permissions(locataire, jeton.getSubject()));
        PermissionsEffectivesVue effectives = PorteeExtraction.estExtraction(jeton) ? extraction(resolues) : resolues;
        List<SimpleGrantedAuthority> permissions = effectives.toutesPortees().stream()
                .filter(permission -> !permission.startsWith(RevendicationsJeton.PREFIXE_PLATEFORME))
                .sorted().map(SimpleGrantedAuthority::new).toList();
        JwtAuthenticationToken authentification = new JwtAuthenticationToken(jeton, permissions, jeton.getSubject());
        authentification.setDetails(effectives);
        return authentification;
    }

    /** Sans la permission des clés (retirée, ou module désactivé), une clé n'exerce plus aucune permission. */
    private static PermissionsEffectivesVue extraction(PermissionsEffectivesVue resolues) {
        boolean estPermise = resolues.toutesPortees().contains(PorteeExtraction.PERMISSION_CLE);
        return resolues.sans(permission -> !estPermise || !PorteeExtraction.PERMISSIONS.contains(permission));
    }
}
