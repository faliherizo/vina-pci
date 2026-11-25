package ca.vinaitsolution.pci.mortalite.api.dto;

import java.time.LocalDate;
import java.util.UUID;

/** Déclaration d'un décès ; tout champ manquant est signalé par une erreur de champ (RFC 9457). */
public record DecesDemande(UUID installationId, LocalDate date, String cause, String imputabilite) {

    @Override
    public String toString() {
        return "DecesDemande[***]";
    }
}
