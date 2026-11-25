package ca.vinaitsolution.pci.mortalite.api.dto;

import ca.vinaitsolution.pci.commun.api.dto.PageReponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Rapport de mortalité (A.4.6, A.4.8) : totaux de la période et lignes paginées, sans renseignement nominatif. */
public record RapportMortaliteReponse(TotauxReponse totaux, PageReponse<LigneReponse> lignes) {

    /** Décès, décès associés à une infection nosocomiale, décès attribuables. */
    public record TotauxReponse(long deces, long associes, long attribuables) {
    }

    /** Un décès, ses portages actifs et ses diagnostics des 30 jours. */
    public record LigneReponse(DecesReponse deces, List<PortageReponse> portages, List<DiagnosticReponse> diagnostics, boolean associe) {
    }

    /** Portage actif le jour du décès. */
    public record PortageReponse(UUID agentId, LocalDate debut) {
    }

    /** Cas du patient débuté dans les 30 jours précédant le décès. */
    public record DiagnosticReponse(UUID casId, UUID programmeId, LocalDate debut, boolean nosocomial) {
    }
}
