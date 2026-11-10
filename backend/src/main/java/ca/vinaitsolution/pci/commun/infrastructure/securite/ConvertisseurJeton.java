package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.List;
import java.util.Optional;

/**
 * Autorités = permissions élémentaires (ADR 0007), jamais des rôles : les rôles sont des données du tenant. Squelette : lues
 * dans le jeton ; le module identite les résoudra côté serveur sans changer les règles d'accès (MT-07).
 */
public class ConvertisseurJeton implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jeton) {
        List<SimpleGrantedAuthority> permissions = Optional.ofNullable(
                        jeton.getClaimAsStringList(RevendicationsJeton.PERMISSIONS))
                .orElse(List.of()).stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        return new JwtAuthenticationToken(jeton, permissions, jeton.getSubject());
    }
}
