package ca.vinaitsolution.pci.patient.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.critere.CriteresLecturePatients;
import ca.vinaitsolution.pci.patient.application.critere.CriteresRecherchePatients;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementIdentifiants;
import ca.vinaitsolution.pci.patient.application.port.ChiffrementNoms;
import ca.vinaitsolution.pci.patient.application.port.PatientLecture;
import ca.vinaitsolution.pci.patient.application.port.TypesIdentifiantPatient;
import ca.vinaitsolution.pci.patient.application.requete.RechercherPatientsRequete;
import ca.vinaitsolution.pci.patient.application.vue.PatientResumeVue;
import ca.vinaitsolution.pci.patient.application.vue.VerificationIdentifiantVue;
import ca.vinaitsolution.pci.patient.domaine.valeur.Empreinte;
import ca.vinaitsolution.pci.patient.domaine.valeur.NomPatient;

import java.util.List;
import java.util.Optional;

/**
 * Recherche de patients (EF-025). Le nom (complet) et l'identifiant recherchés sont réduits à leur empreinte : la valeur saisie
 * n'est jamais comparée en clair (ADR 0006, ADR 0040). Une valeur invalide pour son type ne peut correspondre à personne : page vide.
 */
public class RechercherPatientsGestionnaire {

    static final int LONGUEUR_MINIMALE = 2;
    static final String NOM_TROP_COURT = "patient.recherche.nom-trop-court";

    private final PatientLecture patients;
    private final TypesIdentifiantPatient types;
    private final ChiffrementIdentifiants chiffrement;
    private final ChiffrementNoms noms;

    public RechercherPatientsGestionnaire(PatientLecture patients, TypesIdentifiantPatient types,
                                          ChiffrementIdentifiants chiffrement, ChiffrementNoms noms) {
        this.patients = patients;
        this.types = types;
        this.chiffrement = chiffrement;
        this.noms = noms;
    }

    public Page<PatientResumeVue> traiter(RechercherPatientsRequete requete) {
        CriteresRecherchePatients criteres = requete.criteres();
        if (criteres.nom().map(NomPatient::normaliser).filter(texte -> texte.length() < LONGUEUR_MINIMALE).isPresent()) {
            throw ValidationEchouee.surLeChamp("nom", NOM_TROP_COURT);
        }
        Optional<Empreinte> nom = criteres.nom().map(saisi -> noms.empreinteNom(requete.locataire(), saisi));
        if (criteres.identifiant().isEmpty()) {
            return patients.rechercher(requete.locataire(), new CriteresLecturePatients(nom,
                    criteres.dateNaissance(), Optional.empty(), criteres.page()));
        }
        return empreinte(requete.locataire(), criteres.identifiant().get())
                .map(empreinte -> patients.rechercher(requete.locataire(), new CriteresLecturePatients(nom,
                        criteres.dateNaissance(), Optional.of(empreinte), criteres.page())))
                .orElseGet(() -> pageVide(criteres.page()));
    }

    private Optional<CriteresLecturePatients.Empreintes> empreinte(LocataireId locataire,
                                                                   CriteresRecherchePatients.Identifiant identifiant) {
        return types.verifier(locataire, identifiant.codeType(), identifiant.valeur())
                .filter(VerificationIdentifiantVue::estValide)
                .map(verification -> new CriteresLecturePatients.Empreintes(verification.type().ref(),
                        chiffrement.empreinte(locataire, verification.type().ref(), verification.valeurNormalisee())));
    }

    private static Page<PatientResumeVue> pageVide(CriteresRecherchePatients.Page page) {
        return new Page<>(List.of(), page.pagination().page(), page.pagination().taille(), 0);
    }
}
