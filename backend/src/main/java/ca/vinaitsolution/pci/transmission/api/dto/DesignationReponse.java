package ca.vinaitsolution.pci.transmission.api.dto;

import java.util.List;

/** Déclencheur désigné : état (ou null) et programmes déclarables. */
public record DesignationReponse(String etatDeclencheur, List<String> programmes) {
}
