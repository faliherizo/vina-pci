package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Contenu utile d'un message ADT HL7 v2 (ST-01) ; jamais conservé tel quel (ENF-021). Les valeurs d'identifiant ne figurent dans
 * aucun {@code toString()}. Décès transmis (PID-29, PID-30, PV1-36, PDA-1) : ST-34.
 */
public record MessageAdt(String evenement, String controle, PatientTransmis patient, Visite visite, DecesTransmis deces)
        implements MessageHl7 {

    public MessageAdt {
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(controle, "controle");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(visite, "visite");
        Objects.requireNonNull(deces, "deces");
    }

    /**
     * Visite (PV1) : numéro, unité éventuelle (PV1-3.1), moment de l'événement, contexte clinique (ST-16 a), établissement du lieu
     * assigné (PV1-3.4, ST-30).
     */
    public record Visite(String numero, Optional<String> unite, LocalDateTime moment, ContexteCliniqueTransmis contexte,
                         Optional<String> etablissement) {

        public Visite {
            Objects.requireNonNull(contexte, "contexte");
            Objects.requireNonNull(etablissement, "etablissement");
        }
    }
}
