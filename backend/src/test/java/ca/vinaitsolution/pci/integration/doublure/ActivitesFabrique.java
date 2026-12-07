package ca.vinaitsolution.pci.integration.doublure;

import ca.vinaitsolution.pci.alerte.doublure.AlerteMemoire;
import ca.vinaitsolution.pci.alerte.infrastructure.persistance.adaptateur.StatutPorteurAdaptateur;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.RapprochementPatientGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementActesGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementMessageGestionnaire;
import ca.vinaitsolution.pci.integration.application.commande.gestionnaire.TraitementRendezVousGestionnaire;
import ca.vinaitsolution.pci.patient.doublure.HorlogeFixePatient;
import ca.vinaitsolution.pci.precaution.doublure.PrecautionMemoire;

import java.time.Instant;

/**
 * Traitements des actes (ST-46) et des rendez-vous (ST-51) branchés sur les doublures des modules voisins ; les statuts de porteur
 * et de précautions viennent des doublures en mémoire des modules alerte et precaution (mêmes contrats que leurs adaptateurs).
 */
public final class ActivitesFabrique {

    /** Moment de réception des tests : le 2 novembre 2026. */
    public static final Instant RECEPTION = Instant.parse("2026-11-02T13:31:00Z");

    private ActivitesFabrique() {
    }

    public static TraitementMessageGestionnaire.Activites activites(PortsVoisinsFixes voisins) {
        return activites(voisins, new AlerteMemoire(), new PrecautionMemoire());
    }

    public static TraitementMessageGestionnaire.Activites activites(PortsVoisinsFixes voisins, AlerteMemoire portages,
                                                                    PrecautionMemoire precautions) {
        RapprochementPatientGestionnaire rapprochement = new RapprochementPatientGestionnaire(voisins);
        return new TraitementMessageGestionnaire.Activites(new TraitementActesGestionnaire(voisins, rapprochement, voisins),
                new TraitementRendezVousGestionnaire(voisins, rapprochement, new TraitementRendezVousGestionnaire.Statuts(
                        new StatutPorteurAdaptateur(portages), precautions, new HorlogeFixePatient(RECEPTION)), voisins));
    }
}
