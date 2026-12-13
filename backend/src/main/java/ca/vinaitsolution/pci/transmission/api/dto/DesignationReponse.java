package ca.vinaitsolution.pci.transmission.api.dto;

import java.util.List;

/**
 * Déclencheur désigné : état (ou null), programmes déclarables, renvoi du statut de porteur (ST-28) et déclarations SI-SPIN saisies à
 * la main (ST-76).
 */
public record DesignationReponse(String etatDeclencheur, List<String> programmes, boolean portagesVersAdmission, boolean declarationsManuelles) {
}
