package ca.vinaitsolution.pci.patient.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Protection réversible et déterministe des noms pour les tests applicatifs (la vraie est testée à part). */
public final class ChiffrementNomsFactice implements ChiffrementNoms {

    @Override
    public NomProtege proteger(LocataireId locataire, PatientId patient, NomPatient nom) {
        String prefixe = locataire.valeur() + "|" + patient.valeur() + "|";
        return new NomProtege(new ValeurChiffree(encoder(prefixe + nom.nom())),
                new ValeurChiffree(encoder(prefixe + nom.prenom())), empreinteNom(locataire, nom.nom()));
    }

    @Override
    public NomPatient devoiler(LocataireId locataire, PatientId patient, ValeurChiffree nom, ValeurChiffree prenom) {
        String prefixe = locataire.valeur() + "|" + patient.valeur() + "|";
        return new NomPatient(retirer(prefixe, nom), retirer(prefixe, prenom));
    }

    @Override
    public Empreinte empreinteNom(LocataireId locataire, String nom) {
        return new Empreinte(encoder(locataire.valeur() + "|" + NomPatient.normaliser(nom)));
    }

    /** Un autre tenant ou un autre patient ne retrouve pas son préfixe : refus, comme l'authentification AES-GCM. */
    private static String retirer(String prefixe, ValeurChiffree valeur) {
        String texte = new String(Base64.getDecoder().decode(valeur.encodee()), StandardCharsets.UTF_8);
        if (!texte.startsWith(prefixe)) {
            throw new IllegalStateException("Échec cryptographique sur une donnée patient protégée");
        }
        return texte.substring(prefixe.length());
    }

    private static String encoder(String texte) {
        return Base64.getEncoder().encodeToString(texte.getBytes(StandardCharsets.UTF_8));
    }
}
