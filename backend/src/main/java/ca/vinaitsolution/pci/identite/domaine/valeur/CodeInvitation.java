package ca.vinaitsolution.pci.identite.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * Code d'invitation à usage unique : secret remis à la personne. Seule son empreinte est conservée ; ce n'est pas un record, pour
 * qu'aucune sérialisation (journal de configuration) ne le divulgue.
 */
public final class CodeInvitation {

    static final String INVALIDE = "identite.invitation.invalide";
    private static final Pattern FORMAT = Pattern.compile("[A-Za-z0-9_-]{43}");

    private final String secret;

    public CodeInvitation(String secret) {
        if (secret == null || !FORMAT.matcher(secret).matches()) {
            throw ValidationEchouee.surLeChamp("code", INVALIDE);
        }
        this.secret = secret;
    }

    public String empreinte() {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(secret.getBytes(StandardCharsets.US_ASCII)));
        } catch (NoSuchAlgorithmException absent) {
            throw new IllegalStateException(absent);
        }
    }

    /** À ne rendre qu'une fois, à la personne qui émet l'invitation. */
    public String reveler() {
        return secret;
    }

    @Override
    public String toString() {
        return "CodeInvitation[***]";
    }
}
