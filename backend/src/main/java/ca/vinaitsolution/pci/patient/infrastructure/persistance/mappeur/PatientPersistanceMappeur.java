package ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.patient.domaine.entite.IdentifiantPatient;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.SexeRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurProtegee;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.enregistrement.IdentifiantPatientEnregistrement;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.enregistrement.PatientEnregistrement;

import java.util.Base64;

/** Agrégat → enregistrements (le module ne relit pas l'agrégat dans le squelette : aucune modification n'existe encore). */
public final class PatientPersistanceMappeur {

    private PatientPersistanceMappeur() {
    }

    /** Le nom n'est persisté que protégé (ADR 0040). */
    public static PatientEnregistrement patient(Patient patient, NomProtege nom) {
        Base64.Decoder base64 = Base64.getDecoder();
        return new PatientEnregistrement(patient.locataire().valeur(), patient.id().valeur(),
                base64.decode(nom.nom().encodee()), base64.decode(nom.prenom().encodee()),
                base64.decode(nom.empreinteNom().encodee()), patient.etatCivil().dateNaissance().valeur(),
                patient.etat().name(), patient.etatCivil().sexe().map(SexeRef::valeur).orElse(null));
    }

    public static IdentifiantPatientEnregistrement identifiant(IdentifiantPatient identifiant) {
        ValeurProtegee valeur = identifiant.protege().valeur();
        IdentifiantPatientEnregistrement.Protection protection = new IdentifiantPatientEnregistrement.Protection(
                Base64.getDecoder().decode(valeur.chiffree().encodee()),
                Base64.getDecoder().decode(valeur.empreinte().encodee()), valeur.masque().longueur(),
                valeur.masque().suffixe());
        return new IdentifiantPatientEnregistrement(identifiant.id().valeur(),
                identifiant.protege().type().valeur(),
                identifiant.protege().installation().map(InstallationRef::valeur).orElse(null), protection,
                identifiant.protege().estUnique());
    }
}
