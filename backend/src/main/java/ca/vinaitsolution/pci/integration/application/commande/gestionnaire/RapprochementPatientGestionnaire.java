package ca.vinaitsolution.pci.integration.application.commande.gestionnaire;

import ca.vinaitsolution.pci.integration.domaine.entite.Connecteur;
import ca.vinaitsolution.pci.integration.domaine.exception.IdentifiantAbsent;
import ca.vinaitsolution.pci.integration.domaine.exception.IdentiteAmbigue;
import ca.vinaitsolution.pci.integration.domaine.valeur.ParametresConnecteur;
import ca.vinaitsolution.pci.integration.domaine.valeur.PatientTransmis;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.patient.application.vue.PatientSourceVue;

import java.util.List;
import java.util.Optional;

/**
 * Rapprochement d'identité commun aux messages ADT et ORU (ST-01, règle 4) : par le dossier, puis par l'identifiant provincial
 * (types configurés sur le connecteur) ; inscription si aucun patient ne correspond ; une ambiguïté n'est jamais tranchée.
 */
public class RapprochementPatientGestionnaire {

    private final RepertoirePatients patients;

    public RapprochementPatientGestionnaire(RepertoirePatients patients) {
        this.patients = patients;
    }

    /** Identifiant du patient rapproché ou inscrit. */
    public String rapprocher(Connecteur connecteur, PatientTransmis transmis) {
        ParametresConnecteur parametres = connecteur.parametres();
        List<PatientSourceVue.Identifiant> identifiants = identifiants(parametres, transmis.identifiants());
        return trouver(connecteur, identifiants).orElseGet(() -> patients.inscrire(connecteur.locataire(),
                new PatientSourceVue(transmis.nom(), transmis.prenom(), transmis.naissance().orElse(null), identifiants,
                        transmis.sexe().map(code -> new PatientSourceVue.Sexe(parametres.systemeSource(), code)))));
    }

    /** Patient connu sous l'un de ces identifiants transmis, sans jamais en inscrire un (ST-38 : dossier absorbé d'un A40). */
    public Optional<String> retrouver(Connecteur connecteur, List<PatientTransmis.Identifiant> transmis) {
        return trouver(connecteur, identifiants(connecteur.parametres(), transmis));
    }

    /** Identifiants dont le type HL7 est connu du connecteur ; aucun : le message ne désigne personne. */
    private static List<PatientSourceVue.Identifiant> identifiants(ParametresConnecteur parametres,
                                                                  List<PatientTransmis.Identifiant> transmis) {
        List<PatientSourceVue.Identifiant> identifiants = transmis.stream()
                .flatMap(identifiant -> parametres.typeDe(identifiant.codeHl7()).stream()
                        .map(type -> new PatientSourceVue.Identifiant(type, Optional.of(parametres.installation().toString())
                                .filter(installation -> type.equals(parametres.typeDossier())), identifiant.valeur())))
                .toList();
        if (identifiants.isEmpty()) {
            throw new IdentifiantAbsent();
        }
        return identifiants;
    }

    private Optional<String> trouver(Connecteur connecteur, List<PatientSourceVue.Identifiant> identifiants) {
        for (PatientSourceVue.Identifiant identifiant : identifiants) {
            List<String> trouves = patients.rapprocher(connecteur.locataire(), identifiant.codeType(), identifiant.valeur());
            if (trouves.size() > 1) {
                throw new IdentiteAmbigue();
            }
            if (trouves.size() == 1) {
                return Optional.of(trouves.getFirst());
            }
        }
        return Optional.empty();
    }
}
