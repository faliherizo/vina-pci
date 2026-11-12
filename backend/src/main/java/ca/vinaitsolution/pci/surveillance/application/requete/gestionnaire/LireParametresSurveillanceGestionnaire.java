package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.exposition.application.port.RepertoireExpositions;
import ca.vinaitsolution.pci.laboratoire.application.port.CataloguesLaboratoire;
import ca.vinaitsolution.pci.surveillance.application.requete.LireParametresSurveillanceRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.DecisionCasVue;
import ca.vinaitsolution.pci.surveillance.application.vue.ParametresSurveillanceVue;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.WorkflowCas;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.referentiel.application.port.ValeursCatalogue;
import ca.vinaitsolution.pci.referentiel.application.vue.ValeurCatalogueVue;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Paramètres de surveillance et valeurs proposées : programmes, organismes, spécimens, états, motifs et types d'exposition
 * (référentiels bornés).
 */
public class LireParametresSurveillanceGestionnaire {

    private final ParametresSurveillanceRepository parametres;
    private final ValeursCatalogue catalogues;
    private final CataloguesLaboratoire laboratoire;
    private final RepertoireExpositions expositions;

    public LireParametresSurveillanceGestionnaire(ParametresSurveillanceRepository parametres, ValeursCatalogue catalogues,
                                                  CataloguesLaboratoire laboratoire, RepertoireExpositions expositions) {
        this.parametres = parametres;
        this.catalogues = catalogues;
        this.laboratoire = laboratoire;
        this.expositions = expositions;
    }

    @ReferentielBorne
    public ParametresSurveillanceVue traiter(LireParametresSurveillanceRequete requete) {
        LocataireId locataire = requete.locataire();
        ParametresSurveillance courants = parametres.charger(locataire);
        WorkflowCas workflow = courants.workflow();
        return new ParametresSurveillanceVue(courants.programmes().map(CatalogueRef::valeur), vue(workflow),
                catalogues.catalogues(locataire), new ParametresSurveillanceVue.Valeurs(valeurs(locataire, texte(courants.programmes())),
                new ParametresSurveillanceVue.Laboratoire(valeurs(locataire, laboratoire.catalogueOrganismes(locataire)),
                        valeurs(locataire, laboratoire.catalogueSpecimens(locataire))),
                new ParametresSurveillanceVue.Workflow(valeurs(locataire, texte(workflow.etats())),
                        valeurs(locataire, texte(workflow.motifs()))), valeurs(locataire, expositions.catalogueTypes(locataire))));
    }

    private static ParametresSurveillanceVue.WorkflowVue vue(WorkflowCas workflow) {
        return new ParametresSurveillanceVue.WorkflowVue(workflow.etats().map(CatalogueRef::valeur),
                workflow.motifs().map(CatalogueRef::valeur), workflow.regles().map(regles -> regles.etatInitial().valeur()),
                workflow.regles().map(regles -> regles.transitions().stream()
                        .map(transition -> new DecisionCasVue.Transition(transition.depart().valeur(), transition.arrivee().valeur()))
                        .sorted(Comparator.comparing(DecisionCasVue.Transition::departId)
                                .thenComparing(DecisionCasVue.Transition::arriveeId)).toList()).orElse(List.of()));
    }

    private static Optional<String> texte(Optional<CatalogueRef> catalogue) {
        return catalogue.map(designe -> designe.valeur().toString());
    }

    private List<ValeurCatalogueVue> valeurs(LocataireId locataire, Optional<String> catalogue) {
        return catalogue.map(id -> catalogues.valeurs(locataire, id)).orElse(List.of());
    }
}
