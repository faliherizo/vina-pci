package ca.vinaitsolution.pci.patient.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.GenerateurIdentifiant;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.CreerPatientCommande;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.validator.CreationPatientValidee;
import ca.vinaitsolution.pci.patient.application.validator.CreerPatientValidator;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.port.PatientRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantPatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentifiantProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.IdentitePatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurMasquee;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurProtegee;

/** Crée un patient (ST-13) : valide, protège chaque identifiant (chiffrement, empreinte, masque), enregistre. */
public class CreerPatientGestionnaire {

    private final CreerPatientValidator validator;
    private final ChiffrementIdentifiants chiffrement;
    private final PatientRepository patients;
    private final GenerateurIdentifiant generateur;

    public CreerPatientGestionnaire(CreerPatientValidator validator, ChiffrementIdentifiants chiffrement,
                                    PatientRepository patients, GenerateurIdentifiant generateur) {
        this.validator = validator;
        this.chiffrement = chiffrement;
        this.patients = patients;
        this.generateur = generateur;
    }

    public PatientId traiter(CreerPatientCommande commande) {
        CreationPatientValidee demande = validator.valider(commande);
        IdentitePatient identite = new IdentitePatient(new PatientId(generateur.nouveau()), commande.locataire());
        Patient patient = Patient.creer(identite, demande.etatCivil());
        demande.identifiants().forEach(identifiant -> patient.ajouterIdentifiant(
                new IdentifiantPatientId(generateur.nouveau()), proteger(commande.locataire(), identifiant)));
        patients.ajouter(patient);
        return patient.id();
    }

    private IdentifiantProtege proteger(LocataireId locataire, CreationPatientValidee.Identifiant identifiant) {
        TypeIdentifiantRef type = identifiant.type().ref();
        String valeur = identifiant.valeurNormalisee();
        ValeurProtegee protegee = new ValeurProtegee(chiffrement.chiffrer(locataire, type, valeur),
                chiffrement.empreinte(locataire, type, valeur),
                ValeurMasquee.de(valeur, identifiant.type().caracteresVisibles()));
        return new IdentifiantProtege(type, identifiant.installation(), protegee, identifiant.type().estUnique());
    }
}
