package ca.vinaitsolution.pci.analytique.domaine.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

/**
 * Pseudonyme d'un patient dans un export dé-identifié (CA-2) : propre à l'export (un même patient porte deux pseudonymes dans
 * deux exports), non réversible sans l'identifiant interne de l'export, qui n'est jamais remis.
 */
public final class Pseudonymes {

    private Pseudonymes() {
    }

    public static String de(UUID export, UUID patient) {
        String empreinte = UUID.nameUUIDFromBytes((export + ":" + patient).getBytes(StandardCharsets.UTF_8)).toString();
        return "P-" + empreinte.substring(0, 8).toUpperCase(Locale.ROOT);
    }
}
