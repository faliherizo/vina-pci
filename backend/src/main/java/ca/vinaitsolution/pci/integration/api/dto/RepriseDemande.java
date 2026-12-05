package ca.vinaitsolution.pci.integration.api.dto;

/**
 * Reprise des portages du système maison (ST-47) : contenu du fichier (jamais journalisé ni conservé), code du type d'identifiant du
 * patient, système source des codes et, pour un fichier qui ne suit pas le gabarit, sa description.
 */
public record RepriseDemande(String contenu, String typeIdentifiant, String systemeSource, DescriptionRepriseDemande description) {

    @Override
    public String toString() {
        return "RepriseDemande[typeIdentifiant=" + typeIdentifiant + ", description=" + (description != null) + ", contenu=***]";
    }
}
