package ca.vinaitsolution.pci.evenement.api.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/** Rapport des événements (ST-19) : total, répartition par valeur (valeur nulle : non renseignée) et page du détail. */
public record RapportEvenementsReponse(long total, List<Compte> repartition, List<Ligne> elements, int page, int taille, long totalPages) {

    /** Nombre d'événements pour une valeur du champ (identifiant de la valeur du catalogue). */
    public record Compte(String valeur, long nombre) {
    }

    /** Un événement : moment, installation, valeur du champ, patient par son identifiant technique ; aucun nom. */
    public record Ligne(UUID evenement, UUID patientId, UUID installationId, LocalDateTime moment, String valeur) {
    }
}
