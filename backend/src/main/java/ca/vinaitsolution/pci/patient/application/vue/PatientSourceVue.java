package ca.vinaitsolution.pci.patient.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Patient tel que transmis par un système source (ST-01) : démographie et identifiants (valeurs jamais affichées). */
public record PatientSourceVue(String nom, String prenom, LocalDate dateNaissance, List<Identifiant> identifiants) {

    public PatientSourceVue {
        identifiants = List.copyOf(identifiants);
    }

    /** Identifiant transmis : code du type du tenant, installation émettrice éventuelle (UUID textuel), valeur. */
    public record Identifiant(String codeType, Optional<String> installationId, String valeur) {

        @Override
        public String toString() {
            return "Identifiant[codeType=" + codeType + ", valeur=***]";
        }
    }

    @Override
    public String toString() {
        return "PatientSourceVue[identifiants=" + identifiants + "]";
    }
}
