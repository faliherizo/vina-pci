package ca.vinaitsolution.pci.laboratoire.api.dto;

import java.util.List;
import java.util.UUID;

/** Résultat et toutes ses versions ; la dernière est la version courante ; {@code patientId} : dossier d'origine (ST-38 b). */
public record ResultatReponse(UUID id, UUID patientId, String systemeSource, String identifiantSource, List<VersionResultatReponse> versions) {
}
