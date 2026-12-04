package ca.vinaitsolution.pci.patient.api.dto;

import java.time.LocalDate;

/**
 * Corps de {@code POST /api/v1/patients/recherches}. Les critères sont dans le corps, jamais dans l'URL : une valeur
 * d'identifiant (NAS, NAM) ne doit apparaître ni dans les journaux d'accès ni dans l'historique du navigateur.
 */
public record RecherchePatientsDemande(String nom, LocalDate dateNaissance, IdentifiantRecherche identifiant,
                                       Integer page, Integer taille, String tri) {

    /** Le nom recherché est un renseignement personnel : jamais dans une trace (normes §3.4). */
    @Override
    public String toString() {
        return "RecherchePatientsDemande[nom=***, dateNaissance=***, identifiant=" + identifiant + ", page=" + page + ", taille="
                + taille + ", tri=" + tri + "]";
    }

    /** Identifiant recherché par valeur exacte. */
    public record IdentifiantRecherche(String codeType, String valeur) {

        @Override
        public String toString() {
            return "IdentifiantRecherche[codeType=" + codeType + ", valeur=***]";
        }
    }
}
