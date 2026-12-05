package ca.vinaitsolution.pci.integration.domaine.valeur;

/**
 * Donnée d'une nature de reprise du système maison (ST-47, ST-48, ADR 0050) : son code (nom de la constante), si elle est obligatoire
 * et la longueur maximale de sa valeur. Chaque nature en donne l'énumération ; la lecture CSV leur est commune.
 */
public interface ChampRepris {

    String name();

    boolean estRequis();

    int longueurMaximale();
}
