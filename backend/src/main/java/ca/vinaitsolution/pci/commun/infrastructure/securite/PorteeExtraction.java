package ca.vinaitsolution.pci.commun.infrastructure.securite;

import ca.vinaitsolution.pci.commun.infrastructure.jeton.RevendicationsJeton;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Set;

/**
 * Ce qu'ouvre une clé d'extraction (ST-45, ADR 0049) : la lecture des flux d'extraction, avec au plus la permission de lecture de
 * l'analytique, et seulement si la personne la détient encore. Les flux ne sont jamais nominatifs.
 */
public final class PorteeExtraction {

    /** Préfixe des clés d'extraction : distingue une clé d'un jeton signé avant tout décodage. */
    public static final String PREFIXE_CLE = "pci_ext_";
    /** Seules routes ouvertes à une clé d'extraction, en lecture. */
    public static final String RACINE_FLUX = "/api/v1/analytique/flux/";
    /** Permissions qu'une clé peut exercer, à l'intersection de celles de la personne. */
    public static final Set<String> PERMISSIONS = Set.of("analytique.lire");
    /**
     * Permission qui ouvre le droit aux clés (module extraction) : résolue à chaque requête, son retrait — ou la désactivation du
     * module pour le tenant (MT-10 a) — coupe aussitôt toutes les clés de la personne (MT-07, ADR 0007).
     */
    public static final String PERMISSION_CLE = "extraction.utiliser";

    private PorteeExtraction() {
    }

    public static boolean estCle(String jeton) {
        return jeton.startsWith(PREFIXE_CLE);
    }

    public static boolean estExtraction(Jwt jeton) {
        return RevendicationsJeton.PORTEE_EXTRACTION.equals(jeton.getClaimAsString(RevendicationsJeton.PORTEE));
    }

    /** Route admise pour une session ouverte par une clé : lecture d'un flux d'extraction. */
    public static boolean admet(String methode, String chemin) {
        return HttpMethod.GET.matches(methode) && chemin.startsWith(RACINE_FLUX);
    }
}
