package ca.vinaitsolution.pci.patient.infrastructure.chiffrement.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;
import ca.vinaitsolution.pci.patient.infrastructure.proprietes.ProprietesChiffrement;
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
import java.util.Base64;
import java.util.UUID;

/**
 * AES-256-GCM et HMAC-SHA-256 avec des clés propres à chaque tenant et à chaque usage (identifiant, nom), dérivées (HKDF,
 * RFC 5869) des clés maîtresses. Données authentifiées : tenant et type pour un identifiant (ADR 0006), tenant, patient et champ
 * pour le nom (ADR 0040) ; une valeur déplacée échoue au déchiffrement.
 * L'effacement cryptographique d'un seul tenant (ENF-029) exigera une clé maîtresse dédiée par tenant dans le coffre (MT-09).
 */
@Component
public class ChiffrementPatientAdaptateur implements ChiffrementIdentifiants, ChiffrementNoms {

    static final String CONTEXTE_CHIFFREMENT = "pci/identifiant-patient/chiffrement/v1";
    static final String CONTEXTE_EMPREINTE = "pci/identifiant-patient/empreinte/v1";
    static final String CONTEXTE_NOM_CHIFFREMENT = "pci/nom-patient/chiffrement/v1";
    static final String CONTEXTE_NOM_EMPREINTE = "pci/nom-patient/empreinte/v1";
    private static final byte CHAMP_NOM = 1;
    private static final byte CHAMP_PRENOM = 2;
    private static final String HMAC = "HmacSHA256";
    private static final String AES_GCM = "AES/GCM/NoPadding";
    private static final int OCTETS_VECTEUR = 12;
    private static final int BITS_ETIQUETTE = 128;

    private final byte[] cleMaitresse;
    private final byte[] cleEmpreinte;
    private final SecureRandom aleatoire = new SecureRandom();

    public ChiffrementPatientAdaptateur(ProprietesChiffrement proprietes) {
        this.cleMaitresse = proprietes.octetsCleMaitresse();
        this.cleEmpreinte = proprietes.octetsCleEmpreinte();
    }

    @Override
    public ValeurChiffree chiffrer(LocataireId locataire, TypeIdentifiantRef type, String valeurNormalisee) {
        return chiffrer(new Contexte(locataire, CONTEXTE_CHIFFREMENT, donneesAssociees(locataire, type)), valeurNormalisee);
    }

    @Override
    public Empreinte empreinte(LocataireId locataire, TypeIdentifiantRef type, String valeurNormalisee) {
        byte[] cle = deriver(cleEmpreinte, locataire, CONTEXTE_EMPREINTE);
        byte[] message = (type.valeur() + ":" + valeurNormalisee).getBytes(StandardCharsets.UTF_8);
        return new Empreinte(Base64.getEncoder().encodeToString(hmac(cle, message)));
    }

    @Override
    public String dechiffrer(LocataireId locataire, TypeIdentifiantRef type, ValeurChiffree valeur) {
        return dechiffrer(new Contexte(locataire, CONTEXTE_CHIFFREMENT, donneesAssociees(locataire, type)), valeur);
    }

    @Override
    public NomProtege proteger(LocataireId locataire, PatientId patient, NomPatient nom) {
        return new NomProtege(chiffrer(contexteNom(locataire, patient, CHAMP_NOM), nom.nom()),
                chiffrer(contexteNom(locataire, patient, CHAMP_PRENOM), nom.prenom()), empreinteNom(locataire, nom.nom()));
    }

    @Override
    public NomPatient devoiler(LocataireId locataire, PatientId patient, ValeurChiffree nom, ValeurChiffree prenom) {
        return new NomPatient(dechiffrer(contexteNom(locataire, patient, CHAMP_NOM), nom),
                dechiffrer(contexteNom(locataire, patient, CHAMP_PRENOM), prenom));
    }

    @Override
    public Empreinte empreinteNom(LocataireId locataire, String nom) {
        byte[] cle = deriver(cleEmpreinte, locataire, CONTEXTE_NOM_EMPREINTE);
        return new Empreinte(Base64.getEncoder().encodeToString(
                hmac(cle, NomPatient.normaliser(nom).getBytes(StandardCharsets.UTF_8))));
    }

    private ValeurChiffree chiffrer(Contexte contexte, String valeur) {
        byte[] vecteur = new byte[OCTETS_VECTEUR];
        aleatoire.nextBytes(vecteur);
        byte[] chiffre = executer(Cipher.ENCRYPT_MODE, contexte, vecteur, valeur.getBytes(StandardCharsets.UTF_8));
        byte[] resultat = ByteBuffer.allocate(vecteur.length + chiffre.length).put(vecteur).put(chiffre).array();
        return new ValeurChiffree(Base64.getEncoder().encodeToString(resultat));
    }

    private String dechiffrer(Contexte contexte, ValeurChiffree valeur) {
        byte[] octets = Base64.getDecoder().decode(valeur.encodee());
        byte[] vecteur = Arrays.copyOfRange(octets, 0, OCTETS_VECTEUR);
        byte[] chiffre = Arrays.copyOfRange(octets, OCTETS_VECTEUR, octets.length);
        return new String(executer(Cipher.DECRYPT_MODE, contexte, vecteur, chiffre), StandardCharsets.UTF_8);
    }

    private byte[] executer(int mode, Contexte contexte, byte[] vecteur, byte[] donnees) {
        return cryptographie(() -> {
            Cipher chiffreur = Cipher.getInstance(AES_GCM);
            chiffreur.init(mode, new SecretKeySpec(deriver(cleMaitresse, contexte.locataire(), contexte.usage()),
                    "AES"), new GCMParameterSpec(BITS_ETIQUETTE, vecteur));
            chiffreur.updateAAD(contexte.donneesAssociees());
            return chiffreur.doFinal(donnees);
        });
    }

    private static byte[] donneesAssociees(LocataireId locataire, TypeIdentifiantRef type) {
        return ByteBuffer.allocate(Long.BYTES * 4).put(octets(locataire.valeur())).put(octets(type.valeur())).array();
    }

    /** Le champ (nom ou prénom) entre dans les données authentifiées : un nom ne se déchiffre pas comme prénom. */
    private static Contexte contexteNom(LocataireId locataire, PatientId patient, byte champ) {
        byte[] associees = ByteBuffer.allocate(Long.BYTES * 4 + 1).put(octets(locataire.valeur())).put(octets(patient.valeur()))
                .put(champ).array();
        return new Contexte(locataire, CONTEXTE_NOM_CHIFFREMENT, associees);
    }

    /** HKDF-SHA-256 : extraction avec le tenant pour sel, expansion avec le contexte d'usage (une clé par usage). */
    private static byte[] deriver(byte[] cleMaitresse, LocataireId locataire, String contexte) {
        byte[] pseudoAleatoire = hmac(octets(locataire.valeur()), cleMaitresse);
        byte[] information = (contexte + '\u0001').getBytes(StandardCharsets.UTF_8);
        return hmac(pseudoAleatoire, information);
    }

    private static byte[] hmac(byte[] cle, byte[] message) {
        return cryptographie(() -> {
            Mac mac = Mac.getInstance(HMAC);
            mac.init(new SecretKeySpec(cle, HMAC));
            return mac.doFinal(message);
        });
    }

    /** Un seul point de traduction des erreurs cryptographiques (clé, étiquette d'authenticité, algorithme). */
    private static byte[] cryptographie(Operation operation) {
        try {
            return operation.executer();
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Échec cryptographique sur une donnée patient protégée", exception);
        }
    }

    private static byte[] octets(UUID uuid) {
        return ByteBuffer.allocate(Long.BYTES * 2).putLong(uuid.getMostSignificantBits())
                .putLong(uuid.getLeastSignificantBits()).array();
    }

    /** Opération JCA qui peut échouer. */
    @FunctionalInterface
    private interface Operation {
        byte[] executer() throws GeneralSecurityException;
    }

    /** Tenant, usage (clé dérivée) et données authentifiées d'une opération. */
    private record Contexte(LocataireId locataire, String usage, byte[] donneesAssociees) {
    }
}
