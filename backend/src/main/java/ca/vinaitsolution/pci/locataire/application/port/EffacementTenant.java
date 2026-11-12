package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Map;

/** Destruction de toutes les lignes d'un tenant suspendu (ADR 0017) : rend le nombre de lignes détruites par table. */
public interface EffacementTenant {

    Map<String, Long> effacer(LocataireId locataire);
}
