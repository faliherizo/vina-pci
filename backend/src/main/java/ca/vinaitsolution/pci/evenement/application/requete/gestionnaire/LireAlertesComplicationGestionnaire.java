package ca.vinaitsolution.pci.evenement.application.requete.gestionnaire;

import ca.vinaitsolution.pci.configuration.application.port.RepertoireFormulaires;
import ca.vinaitsolution.pci.evenement.application.requete.LireAlertesComplicationRequete;
import ca.vinaitsolution.pci.evenement.application.vue.AlertesComplicationVue;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;
import ca.vinaitsolution.pci.evenement.domaine.valeur.FormulaireId;

import java.util.Comparator;
import java.util.Optional;

/** Formulaires publiés du tenant, triés par code, avec leur désignation (ST-23, règle 2). */
public class LireAlertesComplicationGestionnaire {

    private final AlertesComplicationRepository alertes;
    private final RepertoireFormulaires formulaires;

    public LireAlertesComplicationGestionnaire(AlertesComplicationRepository alertes, RepertoireFormulaires formulaires) {
        this.alertes = alertes;
        this.formulaires = formulaires;
    }

    public Optional<AlertesComplicationVue> traiter(LireAlertesComplicationRequete requete) {
        AlertesComplication designation = alertes.charger(requete.locataire());
        return Optional.of(new AlertesComplicationVue(formulaires.publies(requete.locataire()).stream()
                .sorted(Comparator.comparing(publie -> publie.code()))
                .map(publie -> new AlertesComplicationVue.Formulaire(publie.id(), publie.code(), publie.libelles(),
                        designation.declenche(new FormulaireId(publie.id())))).toList()));
    }
}
