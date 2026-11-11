package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Patient transmis (PID) ; renseignements personnels et valeurs d'identifiant jamais affichés. */
public record PatientTransmis(String nom, String prenom, Optional<LocalDate> naissance, List<Identifiant> identifiants) {

    /** Identifiant transmis (PID-3) : valeur et code HL7 du type (MR, JHN…). */
    public record Identifiant(String valeur, String codeHl7) {

        @Override
        public String toString() {
            return "Identifiant[codeHl7=" + codeHl7 + ", valeur=***]";
        }
    }

    public PatientTransmis {
        identifiants = List.copyOf(identifiants);
    }

    @Override
    public String toString() {
        return "PatientTransmis[identifiants=" + identifiants + "]";
    }
}
