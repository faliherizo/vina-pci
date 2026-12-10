package ca.vinaitsolution.pci.soutien.infrastructure.chiffrement.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.port.ChiffrementCapture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.domaine.valeur.Capture;
import ca.vinaitsolution.pci.soutien.domaine.valeur.CaptureChiffree;
import ca.vinaitsolution.pci.soutien.infrastructure.proprietes.ProprietesChiffrementSoutien;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.UUID;

/**
 * AES-256-GCM des captures (ADR 0060) : clé propre au tenant et à l'usage, dérivée par HKDF-SHA-256 de la clé maîtresse ; tenant
 * et billet authentifiés, si bien qu'une capture déplacée vers un autre billet ou un autre tenant échoue au déchiffrement.
 */
@Component
public class ChiffrementCaptureAdaptateur implements ChiffrementCapture {

    static final String CONTEXTE = "pci/capture-soutien/v1";
    private static final String HMAC = "HmacSHA256";
    private static final String AES_GCM = "AES/GCM/NoPadding";
    private static final int OCTETS_VECTEUR = 12;
    private static final int BITS_ETIQUETTE = 128;

    private final byte[] cleMaitresse;
    private final SecureRandom aleatoire = new SecureRandom();

    public ChiffrementCaptureAdaptateur(ProprietesChiffrementSoutien proprietes) {
        this.cleMaitresse = proprietes.octetsCleMaitresse();
    }

    @Override
    public CaptureChiffree chiffrer(LocataireId locataire, BilletId billet, Capture capture) {
        byte[] vecteur = new byte[OCTETS_VECTEUR];
        aleatoire.nextBytes(vecteur);
        byte[] chiffre = executer(Cipher.ENCRYPT_MODE, new Liaison(locataire, billet), vecteur, capture.octets());
        return new CaptureChiffree(ByteBuffer.allocate(vecteur.length + chiffre.length).put(vecteur).put(chiffre).array(),
                capture.type());
    }

    @Override
    public Capture dechiffrer(LocataireId locataire, BilletId billet, CaptureChiffree capture) {
        byte[] octets = capture.contenu();
        byte[] vecteur = Arrays.copyOfRange(octets, 0, OCTETS_VECTEUR);
        byte[] chiffre = Arrays.copyOfRange(octets, OCTETS_VECTEUR, octets.length);
        return new Capture(executer(Cipher.DECRYPT_MODE, new Liaison(locataire, billet), vecteur, chiffre), capture.type());
    }

    private byte[] executer(int mode, Liaison liaison, byte[] vecteur, byte[] donnees) {
        return cryptographie(() -> {
            Cipher chiffreur = Cipher.getInstance(AES_GCM);
            chiffreur.init(mode, new SecretKeySpec(deriver(liaison.locataire()), "AES"),
                    new GCMParameterSpec(BITS_ETIQUETTE, vecteur));
            chiffreur.updateAAD(ByteBuffer.allocate(Long.BYTES * 4).put(octets(liaison.locataire().valeur()))
                    .put(octets(liaison.billet().valeur())).array());
            return chiffreur.doFinal(donnees);
        });
    }

    /** HKDF-SHA-256 : extraction avec le tenant pour sel, expansion avec le contexte d'usage. */
    private byte[] deriver(LocataireId locataire) {
        byte[] pseudoAleatoire = hmac(octets(locataire.valeur()), cleMaitresse);
        return hmac(pseudoAleatoire, (CONTEXTE + '\u0001').getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] hmac(byte[] cle, byte[] message) {
        return cryptographie(() -> {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(cle, HMAC));
            return mac.doFinal(message);
        });
    }

    private static byte[] cryptographie(Operation operation) {
        try {
            return operation.executer();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Échec cryptographique sur une capture de billet", exception);
        }
    }

    private static byte[] octets(UUID uuid) {
        return ByteBuffer.allocate(Long.BYTES * 2).putLong(uuid.getMostSignificantBits()).putLong(uuid.getLeastSignificantBits())
                .array();
    }

    /** Tenant et billet auxquels la capture est liée : données authentifiées du chiffrement. */
    private record Liaison(LocataireId locataire, BilletId billet) {
    }

    /** Opération JCA qui peut échouer. */
    @FunctionalInterface
    private interface Operation {
        byte[] executer() throws GeneralSecurityException;
    }
}
