package ca.vinaitsolution.pci.identiteoidc.domaine.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Empreinte d'un texte UTF-8, rendue en hexadécimal minuscule ; comparaison à temps constant. */
public final class FonctionEmpreinte {

    /** Algorithme du défi, partagé avec le script de résolution du thème. */
    public static final String SHA_256 = "SHA-256";

    private final String algorithme;

    /** Vérifie dès la construction que l'algorithme existe : une faute de configuration se voit au démarrage. */
    public FonctionEmpreinte(String algorithme) {
        this.algorithme = algorithme;
        nouveauCalcul();
    }

    public static FonctionEmpreinte sha256() {
        return new FonctionEmpreinte(SHA_256);
    }

    public String algorithme() {
        return algorithme;
    }

    public String calculer(String texte) {
        return HexFormat.of().formatHex(nouveauCalcul().digest(texte.getBytes(StandardCharsets.UTF_8)));
    }

    /** Compare deux empreintes hexadécimales sans fuite de durée. */
    public static boolean egales(String une, String autre) {
        return MessageDigest.isEqual(une.getBytes(StandardCharsets.US_ASCII), autre.getBytes(StandardCharsets.US_ASCII));
    }

    private MessageDigest nouveauCalcul() {
        try {
            return MessageDigest.getInstance(algorithme);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algorithme d'empreinte indisponible : " + algorithme, e);
        }
    }
}
