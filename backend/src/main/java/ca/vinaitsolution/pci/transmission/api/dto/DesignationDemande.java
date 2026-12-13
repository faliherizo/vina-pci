package ca.vinaitsolution.pci.transmission.api.dto;

import java.util.List;

/**
 * État déclencheur (null ou vide : aucun) et programmes déclarables (identifiants de valeurs de catalogue) ; renvoi du statut de
 * porteur au système d'admission (ST-28, absent : non) ; déclarations SI-SPIN saisies à la main (ST-76, absent : non).
 */
public record DesignationDemande(String etatDeclencheur, List<String> programmes, Boolean portagesVersAdmission, Boolean declarationsManuelles) {
}
