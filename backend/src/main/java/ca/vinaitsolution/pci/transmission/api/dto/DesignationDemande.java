package ca.vinaitsolution.pci.transmission.api.dto;

import java.util.List;

/** État déclencheur (null ou vide : aucun) et programmes déclarables (identifiants de valeurs de catalogue). */
public record DesignationDemande(String etatDeclencheur, List<String> programmes) {
}
