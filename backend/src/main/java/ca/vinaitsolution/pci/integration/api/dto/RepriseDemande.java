package ca.vinaitsolution.pci.integration.api.dto;

/**
 * Reprise d'une nature du système maison (portages ST-47, précautions ST-48, cas ST-49, éclosions ST-50) : contenu du fichier (jamais
 * journalisé ni conservé), code du type d'identifiant du patient (sans objet et ignoré pour les éclosions, qui ne désignent aucun
 * patient), système source des codes et, pour un fichier qui ne suit pas le gabarit, sa description.
 */
public record RepriseDemande(String contenu, String typeIdentifiant, String systemeSource, DescriptionRepriseDemande description) {

    @Override
    public String toString() {
        return "RepriseDemande[typeIdentifiant=" + typeIdentifiant + ", description=" + (description != null) + ", contenu=***]";
    }
}
