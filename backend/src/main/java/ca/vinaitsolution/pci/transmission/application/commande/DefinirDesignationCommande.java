package ca.vinaitsolution.pci.transmission.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;

/**
 * État déclencheur (vide : aucun) et programmes déclarables, identifiants de valeurs de catalogue ; renvoi du statut de porteur au
 * système d'admission (ST-28) ; déclarations SI-SPIN saisies à la main (ST-76).
 */
public record DefinirDesignationCommande(LocataireId locataire, String etatDeclencheur, List<String> programmes, boolean portagesVersAdmission,
                                         boolean declarationsManuelles) {
}
