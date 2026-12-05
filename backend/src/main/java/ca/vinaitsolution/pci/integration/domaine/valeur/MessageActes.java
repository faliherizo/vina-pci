package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Contenu utile d'un message d'actes HL7 v2 (ST-46, {@code BAR^P12}) : le patient (PID), l'établissement du lieu (PV1-3.4, facultatif)
 * et un acte par segment {@code PR1} — intervention du bloc opératoire (GIC) ou séance d'hémodialyse (Renal insight). Les codes restent
 * ceux du système source : le module exposition les traduit par les correspondances du tenant. Jamais conservé tel quel (ENF-021).
 */
public record MessageActes(String evenement, String controle, PatientTransmis patient, Optional<String> etablissement,
                           List<Acte> actes) implements MessageHl7 {

    public MessageActes {
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(controle, "controle");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(etablissement, "etablissement");
        actes = List.copyOf(actes);
    }

    /** Segment PR1 : code de l'acte (PR1-3.1), moment (PR1-5), code du chirurgien chez la source (PR1-11.1, facultatif). */
    public record Acte(String code, LocalDateTime moment, Optional<String> chirurgien) {

        public Acte {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(moment, "moment");
            Objects.requireNonNull(chirurgien, "chirurgien");
        }
    }
}
