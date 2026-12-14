package ca.vinaitsolution.pci.patient.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantMasqueVue;
import ca.vinaitsolution.pci.patient.application.vue.IdentifiantProtegeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.PatientVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurChiffree;
import ca.vinaitsolution.pci.patient.domaine.valeur.ValeurMasquee;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.IdentifiantPatientJpa;
import ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa.PatientJpa;

import java.util.Base64;
import java.util.List;
import java.util.Optional;

/** Lignes JPA → vues du module patient, noms déchiffrés (ADR 0040), identifiants masqués (ADR 0006). */
public final class PatientVueMappeur {

    private PatientVueMappeur() {
    }

    public static PatientResumeVue resume(PatientJpa ligne, LocataireId locataire, ChiffrementNoms noms) {
        NomPatient nom = nom(ligne, locataire, noms);
        return new PatientResumeVue(ligne.id(), nom.nom(), nom.prenom(), ligne.dateNaissance(), ligne.etatIdentite());
    }

    public static PatientVue fiche(PatientJpa ligne, LocataireId locataire, ChiffrementNoms noms, List<IdentifiantMasqueVue> identifiants) {
        PatientResumeVue patient = resume(ligne, locataire, noms);
        return new PatientVue(patient.id(), patient.nom(), patient.prenom(), patient.dateNaissance(), patient.etatIdentite(), identifiants,
                Optional.ofNullable(ligne.sexeId()));
    }

    public static IdentifiantMasqueVue identifiant(IdentifiantPatientJpa ligne) {
        IdentifiantPatientJpa.Masque masque = ligne.masque();
        return new IdentifiantMasqueVue(ligne.id(), ligne.typeIdentifiantId(), Optional.ofNullable(ligne.installationId()),
                new ValeurMasquee(masque.longueur(), masque.suffixeVisible()).afficher());
    }

    /**
     * Nom déchiffré (ADR 0040). Une ligne écrite avant le chiffrement garde son nom en clair jusqu'au passage de la migration
     * planifiée ({@code ChiffrementNomsPlanifieAdaptateur}) : elle est lue telle quelle d'ici là.
     */
    public static NomPatient nom(PatientJpa ligne, LocataireId locataire, ChiffrementNoms noms) {
        byte[] nomChiffre = ligne.nomChiffre();
        if (nomChiffre == null) {
            return new NomPatient(ligne.nom(), ligne.prenom());
        }
        return noms.devoiler(locataire, new PatientId(ligne.id()), chiffree(nomChiffre), chiffree(ligne.prenomChiffre()));
    }

    public static IdentifiantProtegeVue protege(IdentifiantPatientJpa ligne) {
        return new IdentifiantProtegeVue(new TypeIdentifiantRef(ligne.typeIdentifiantId()), chiffree(ligne.valeurChiffree()));
    }

    public static ValeurChiffree chiffree(byte[] octets) {
        return new ValeurChiffree(Base64.getEncoder().encodeToString(octets));
    }
}
