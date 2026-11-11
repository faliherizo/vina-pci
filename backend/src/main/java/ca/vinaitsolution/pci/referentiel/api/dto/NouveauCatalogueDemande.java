package ca.vinaitsolution.pci.referentiel.api.dto;

import java.util.Map;

public record NouveauCatalogueDemande(String code, Map<String, String> libelles) {
}
