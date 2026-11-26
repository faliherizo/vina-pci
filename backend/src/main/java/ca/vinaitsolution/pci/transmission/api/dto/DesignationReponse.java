package ca.vinaitsolution.pci.transmission.api.dto;

import java.util.List;

/** Déclencheur désigné : état (ou null), programmes déclarables et renvoi du statut de porteur (ST-28). */
public record DesignationReponse(String etatDeclencheur, List<String> programmes, boolean portagesVersAdmission) {
}
