package ca.vinaitsolution.pci.evenement.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.evenement.domaine.entite.AlertesComplication;

/** Désignation des formulaires d'alerte du tenant (ST-23) ; aucune désignation enregistrée vaut « aucun formulaire ». */
public interface AlertesComplicationRepository {

    AlertesComplication charger(LocataireId locataire);

    void enregistrer(AlertesComplication alertes);
}
