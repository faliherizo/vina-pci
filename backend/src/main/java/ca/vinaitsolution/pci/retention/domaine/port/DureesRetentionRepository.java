package ca.vinaitsolution.pci.retention.domaine.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.entite.DureesRetention;

/** Politique de rétention du tenant : une par tenant, aucune durée par défaut. */
public interface DureesRetentionRepository {

    DureesRetention charger(LocataireId locataire);

    void enregistrer(DureesRetention politique);
}
