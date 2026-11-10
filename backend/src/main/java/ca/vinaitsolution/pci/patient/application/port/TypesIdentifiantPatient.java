package ca.vinaitsolution.pci.patient.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.vue.TypeIdentifiantPatientVue;
import ca.vinaitsolution.pci.patient.application.vue.VerificationIdentifiantVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.TypeIdentifiantRef;

import java.util.Optional;

/** Types d'identifiant configurés par le tenant (module referentiel), vus par le module patient. */
public interface TypesIdentifiantPatient {

    /** Vide si le code ne désigne aucun type actif du tenant. */
    Optional<VerificationIdentifiantVue> verifier(LocataireId locataire, String codeType, String valeurSaisie);

    Optional<TypeIdentifiantPatientVue> type(LocataireId locataire, TypeIdentifiantRef type);
}
