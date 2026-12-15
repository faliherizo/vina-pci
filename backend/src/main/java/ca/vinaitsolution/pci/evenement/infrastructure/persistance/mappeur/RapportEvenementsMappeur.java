package ca.vinaitsolution.pci.evenement.infrastructure.persistance.mappeur;

import ca.vinaitsolution.pci.evenement.application.vue.EvenementRapporteVue;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/** Lignes du rapport des événements (ST-19) → vues ; une valeur absente du document JSON reste absente (champ non renseigné). */
public final class RapportEvenementsMappeur {

    private RapportEvenementsMappeur() {
    }

    /** Ligne [identifiant, patient, installation, moment, document] et valeur du champ lue dans le document. */
    public static EvenementRapporteVue evenement(Object[] ligne, Optional<String> valeur) {
        return new EvenementRapporteVue((UUID) ligne[0], (UUID) ligne[1], (UUID) ligne[2], (LocalDateTime) ligne[3], valeur);
    }
}
