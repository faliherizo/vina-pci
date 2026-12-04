package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomProtege;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;

/**
 * Protection du nom du patient avec les clés du tenant (ADR 0040). Le tenant et le patient entrent dans les données authentifiées :
 * un nom copié vers un autre patient ou un autre tenant ne se déchiffre pas. L'empreinte porte sur le nom normalisé (sans accents,
 * en majuscules) : la recherche est exacte, jamais par fragment.
 */
public interface ChiffrementNoms {

    NomProtege proteger(LocataireId locataire, PatientId patient, NomPatient nom);

    NomPatient devoiler(LocataireId locataire, PatientId patient, ValeurChiffree nom, ValeurChiffree prenom);

    Empreinte empreinteNom(LocataireId locataire, String nom);
}
