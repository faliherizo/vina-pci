package ca.vinaitsolution.pci.integration.api.dto;

import java.util.Map;

/**
 * Description d'un CSV d'admissions (ST-29) : séparateur (un caractère, virgule par défaut), colonne de chaque champ (EVENEMENT, MOMENT,
 * DOSSIER, VISITE obligatoires ; NAM, NOM, PRENOM, NAISSANCE, SEXE, UNITE, TYPE_ADMISSION, CONTROLE facultatifs), valeur du fichier pour chaque
 * événement HL7 (A01, A02, A03, A08, A12, A13), formats du moment ({@code yyyy-MM-dd HH:mm} par défaut) et de la naissance
 * ({@code yyyy-MM-dd} par défaut).
 */
public record DescriptionCsvDemande(String separateur, Map<String, String> colonnes, Map<String, String> evenements, String formatMoment,
                                    String formatNaissance) {
}
