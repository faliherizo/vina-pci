package ca.vinaitsolution.pci.integration.api.dto;

/**
 * Lot de migration : contenu du fichier (jamais journalisé ni conservé), format ({@code HL7} par défaut, ST-10 ; {@code CSV}, ST-29) et,
 * pour un CSV, sa description.
 */
public record LotMigrationDemande(String contenu, String format, DescriptionCsvDemande description) {

    @Override
    public String toString() {
        return "LotMigrationDemande[format=" + format + ", contenu=***]";
    }
}
