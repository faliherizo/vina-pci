package ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.patient.domaine.entite.IdentifiantPatient;
import ca.vinaitsolution.pci.patient.domaine.entite.Patient;
import ca.vinaitsolution.pci.patient.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.SexeRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurProtegee;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.IdentifiantPatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;

import java.util.Base64;

/** Agrégat → lignes JPA (le module ne relit pas l'agrégat : aucune modification n'existe encore). */
public final class PatientPersistanceMappeur {

    private PatientPersistanceMappeur() {
    }

    /** Le nom n'est persisté que protégé (ADR 0040). */
    public static PatientJpa patient(Patient patient, NomProtege nom) {
        Base64.Decoder base64 = Base64.getDecoder();
        return new PatientJpa(new PatientJpa.Cle(patient.locataire().valeur(), patient.id().valeur()),
                new PatientJpa.FormeProtegee(base64.decode(nom.nom().encodee()), base64.decode(nom.prenom().encodee()),
                        base64.decode(nom.empreinteNom().encodee())),
                new PatientJpa.Fiche(patient.etatCivil().dateNaissance().valeur(), patient.etat().name(),
                        patient.etatCivil().sexe().map(SexeRef::valeur).orElse(null)));
    }

    public static IdentifiantPatientJpa identifiant(Patient patient, IdentifiantPatient identifiant) {
        ValeurProtegee valeur = identifiant.protege().valeur();
        Base64.Decoder base64 = Base64.getDecoder();
        return new IdentifiantPatientJpa(new PatientJpa.Cle(patient.locataire().valeur(), identifiant.id().valeur()),
                new IdentifiantPatientJpa.Rattachement(patient.id().valeur(), identifiant.protege().type().valeur(),
                        identifiant.protege().installation().map(InstallationRef::valeur).orElse(null)),
                new IdentifiantPatientJpa.Protection(base64.decode(valeur.chiffree().encodee()), base64.decode(valeur.empreinte().encodee()),
                        new IdentifiantPatientJpa.Masque(valeur.masque().longueur(), valeur.masque().suffixe()),
                        identifiant.protege().estUnique()));
    }
}
