package ca.vinaitsolution.pci.evenement.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.evenement.application.commande.DesignerAlertesComplicationCommande;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;

import java.util.stream.Collectors;

/** Désigne les formulaires d'alerte du tenant (ST-23, règle 1, H-6) : chacun publié dans le tenant, au plus vingt. */
public class DesignerAlertesComplicationGestionnaire {

    static final String FORMULAIRE_INCONNU = "evenement.alertes.formulaire-inconnu";

    private final AlertesComplicationRepository alertes;
    private final RepertoireFormulaires formulaires;

    public DesignerAlertesComplicationGestionnaire(AlertesComplicationRepository alertes, RepertoireFormulaires formulaires) {
        this.alertes = alertes;
        this.formulaires = formulaires;
    }

    @ModificationConfiguration(domaine = "evenement.alertes.designer")
    public void traiter(DesignerAlertesComplicationCommande commande) {
        AlertesComplication designation = new AlertesComplication(commande.locataire(), commande.formulaires().stream()
                .map(FormulaireId::new).collect(Collectors.toSet()));
        boolean estInconnu = designation.formulaires().stream()
                .anyMatch(formulaire -> formulaires.publie(commande.locataire(), formulaire.valeur().toString()).isEmpty());
        if (estInconnu) {
            throw ValidationEchouee.surLeChamp("formulaires", FORMULAIRE_INCONNU);
        }
        alertes.enregistrer(designation);
    }
}
