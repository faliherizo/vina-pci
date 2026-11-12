package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.surveillance.application.commande.DefinirReglesWorkflowCommande;
import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EtatsNonDesignes;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ReglesWorkflow;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Transition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Définit l'état initial et les transitions du workflow des cas (ST-02, règle 6, CA-7) : toutes des valeurs en vigueur du
 * catalogue des états désigné.
 */
public class DefinirReglesWorkflowGestionnaire {

    static final String ETAT_INITIAL_REQUIS = "surveillance.workflow.etat-initial-requis";
    static final String ETAT_INITIAL_INCONNU = "surveillance.workflow.etat-initial-inconnu";
    static final String TRANSITIONS_INVALIDES = "surveillance.workflow.transitions-invalides";

    private final ParametresSurveillanceRepository parametres;
    private final ValeursDesigneesGestionnaire valeurs;

    public DefinirReglesWorkflowGestionnaire(ParametresSurveillanceRepository parametres, ValeursDesigneesGestionnaire valeurs) {
        this.parametres = parametres;
        this.valeurs = valeurs;
    }

    @ModificationConfiguration(domaine = "surveillance.parametres.workflow-regles")
    public void traiter(DefinirReglesWorkflowCommande commande) {
        ParametresSurveillance courants = parametres.charger(commande.locataire());
        if (courants.workflow().etats().isEmpty()) {
            throw new EtatsNonDesignes();
        }
        UUID initial = commande.etatInitial()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("etatInitialId", ETAT_INITIAL_REQUIS));
        Set<UUID> etats = valeurs.enVigueur(commande.locataire(), courants.workflow().etats());
        if (!etats.contains(initial)) {
            throw ValidationEchouee.surLeChamp("etatInitialId", ETAT_INITIAL_INCONNU);
        }
        boolean sontAdmises = commande.transitions().stream()
                .allMatch(transition -> estAdmis(etats, transition.depart()) && estAdmis(etats, transition.arrivee()));
        if (!sontAdmises) {
            throw ValidationEchouee.surLeChamp("transitions", TRANSITIONS_INVALIDES);
        }
        courants.configurer(courants.workflow().avecRegles(new ReglesWorkflow(new ValeurRef(initial), commande.transitions().stream()
                .map(transition -> new Transition(new ValeurRef(transition.depart()), new ValeurRef(transition.arrivee())))
                .collect(Collectors.toSet()))));
        parametres.enregistrer(courants);
    }

    private static boolean estAdmis(Set<UUID> etats, UUID etat) {
        return etat != null && etats.contains(etat);
    }
}
