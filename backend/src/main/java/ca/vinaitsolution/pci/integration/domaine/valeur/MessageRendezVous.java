package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Contenu utile d'un message de rendez-vous HL7 v2 (ST-51, {@code SIU^S12} à {@code S15}, réponse D-101) : le patient (PID), le
 * rendez-vous chez la source (SCH) et son lieu (AIL-3 : clinique, établissement). Ni motif, ni intervenant, ni note : rien d'autre
 * n'est lu (minimisation). Jamais conservé tel quel (ENF-021).
 */
public record MessageRendezVous(String evenement, String controle, PatientTransmis patient, RendezVousTransmis rendezVous)
        implements MessageHl7 {

    public MessageRendezVous {
        Objects.requireNonNull(evenement, "evenement");
        Objects.requireNonNull(controle, "controle");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(rendezVous, "rendezVous");
    }

    /**
     * Rendez-vous transmis : identifiant chez la source (SCH-2.1, à défaut SCH-1.1), début (SCH-11.4, à défaut AIS-4), clinique
     * (AIL-3.1) et établissement (AIL-3.4, flux consolidé), tous deux facultatifs.
     */
    public record RendezVousTransmis(String identifiant, LocalDateTime debut, Optional<String> clinique, Optional<String> etablissement) {

        public RendezVousTransmis {
            Objects.requireNonNull(identifiant, "identifiant");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(clinique, "clinique");
            Objects.requireNonNull(etablissement, "etablissement");
        }
    }
}
