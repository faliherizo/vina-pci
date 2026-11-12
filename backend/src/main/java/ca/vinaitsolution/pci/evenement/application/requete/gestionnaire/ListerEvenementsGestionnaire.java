package ca.vinaitsolution.pci.evenement.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.configuration.application.vue.ChampVue;
import ca.vinaitsolution.pci.configuration.application.vue.FormulairePublieVue;
import ca.vinaitsolution.pci.evenement.application.port.EvenementLecture;
import ca.vinaitsolution.pci.evenement.application.requete.ListerEvenementsRequete;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementAfficheVue;
import ca.vinaitsolution.pci.evenement.application.vue.EvenementVue;
import ca.vinaitsolution.pci.evenement.application.vue.OptionVue;
import ca.vinaitsolution.pci.evenement.domaine.exception.PatientInconnu;
import ca.vinaitsolution.pci.patient.application.port.RepertoirePatients;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Événements d'un patient (MT-06 b, règle 5, CA-4), chacun avec la version **de sa saisie** et le libellé de ses valeurs de liste,
 * même échues ; patient d'un autre tenant : 404.
 */
public class ListerEvenementsGestionnaire {

    private final EvenementLecture lecture;
    private final RepertoirePatients patients;
    private final RepertoireFormulaires formulaires;
    private final ValeursCatalogue catalogues;

    public ListerEvenementsGestionnaire(EvenementLecture lecture, RepertoirePatients patients, RepertoireFormulaires formulaires,
                                        ValeursCatalogue catalogues) {
        this.lecture = lecture;
        this.patients = patients;
        this.formulaires = formulaires;
        this.catalogues = catalogues;
    }

    public Page<EvenementAfficheVue> traiter(ListerEvenementsRequete requete) {
        LocataireId locataire = requete.locataire();
        if (!patients.existe(locataire, requete.patient().toString())) {
            throw new PatientInconnu();
        }
        return lecture.duPatient(locataire, requete.patient().toString(), requete.pagination()).convertir(evenement -> afficher(locataire, evenement));
    }

    private EvenementAfficheVue afficher(LocataireId locataire, EvenementVue evenement) {
        Optional<FormulairePublieVue> formulaire = formulaires.version(locataire, evenement.formulaireId().toString(), evenement.version());
        Map<String, OptionVue> valeursDeListe = formulaire.map(publie -> publie.champs().stream().filter(champ -> "LISTE".equals(champ.type()))
                .flatMap(champ -> options(locataire, champ).values().stream()).collect(Collectors.toMap(option -> option.id().toString(),
                        Function.identity(), (premiere, seconde) -> premiere))).orElse(Map.of());
        return new EvenementAfficheVue(evenement, formulaire, valeursDeListe.entrySet().stream()
                .filter(entree -> evenement.valeurs().containsValue(entree.getKey())).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
    }

    private Map<String, OptionVue> options(LocataireId locataire, ChampVue champ) {
        return champ.catalogue().map(catalogue -> catalogues.valeurs(locataire, catalogue.toString())).orElseThrow().stream()
                .collect(Collectors.toMap(valeur -> valeur.id().toString(), valeur -> new OptionVue(valeur.id(), valeur.code(), valeur.libelles())));
    }
}
