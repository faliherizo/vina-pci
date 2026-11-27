package ca.vinaitsolution.pci.transmission.application.vue;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/** Transmission telle que lue : destination, élément visé (nature et identifiant), état d'envoi, moment de la préparation. */
public record TransmissionVue(UUID id, String destination, Objet objet, Etat etat, Instant prepareeLe) {

    /** Nature (décision de cas ou portage, ST-28) et identifiant de l'élément visé. */
    public record Objet(String nature, UUID id) {
    }

    /** Statut, tentatives, prochain essai, motif du dernier écart. */
    public record Etat(String statut, int tentatives, Instant prochainEssai, Optional<String> motif) {
    }
}
