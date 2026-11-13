package ca.vinaitsolution.pci.transmission.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;

/** Déclencheur désigné par le tenant ; aucune désignation : aucune transmission. */
public interface DesignationRepository {

    Designation charger(LocataireId locataire);

    void enregistrer(Designation designation);
}
