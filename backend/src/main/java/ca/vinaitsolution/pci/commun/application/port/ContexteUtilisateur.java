package ca.vinaitsolution.pci.commun.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

/** Personne authentifiée de la requête en cours. */
public interface ContexteUtilisateur {

    /** @throws IllegalStateException hors d'une requête authentifiée */
    Acteur acteur();
}
