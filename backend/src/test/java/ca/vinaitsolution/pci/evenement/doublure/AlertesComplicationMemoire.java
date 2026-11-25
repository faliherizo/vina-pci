package ca.vinaitsolution.pci.evenement.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;
import ca.vinaitsolution.pci.evenement.domaine.port.AlertesComplicationRepository;

import java.util.HashMap;
import java.util.Map;

/** Désignations en mémoire, même contrat que l'adaptateur JPA. */
public final class AlertesComplicationMemoire implements AlertesComplicationRepository {

    private final Map<LocataireId, AlertesComplication> parTenant = new HashMap<>();

    @Override
    public AlertesComplication charger(LocataireId locataire) {
        return parTenant.getOrDefault(locataire, AlertesComplication.aucune(locataire));
    }

    @Override
    public void enregistrer(AlertesComplication alertes) {
        parTenant.put(alertes.locataire(), alertes);
    }
}
