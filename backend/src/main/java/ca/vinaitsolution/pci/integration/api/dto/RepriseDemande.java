package ca.vinaitsolution.pci.integration.api.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * Reprise d'une nature du système maison (portages ST-47, précautions ST-48, cas ST-49, éclosions ST-50) : contenu du fichier (jamais
 * journalisé ni conservé), code du type d'identifiant du patient (sans objet et ignoré pour les éclosions, qui ne désignent aucun
 * patient), système source des codes, pour un fichier qui ne suit pas le gabarit, sa description, et la portée (ST-52) : date
 * {@code depuis} (facultative : 2 ans avant le jour) et codes d'agent retenus {@code agents} (facultatifs ; portages seulement, ignorés
 * pour les autres natures).
 */
public record RepriseDemande(String contenu, String typeIdentifiant, String systemeSource, DescriptionRepriseDemande description,
                             LocalDate depuis, List<String> agents) {

    @Override
    public String toString() {
        return "RepriseDemande[typeIdentifiant=" + typeIdentifiant + ", description=" + (description != null) + ", depuis=" + depuis
                + ", agents=" + agents + ", contenu=***]";
    }
}
