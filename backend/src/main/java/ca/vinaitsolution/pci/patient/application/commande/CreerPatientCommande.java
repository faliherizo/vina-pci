package ca.vinaitsolution.pci.patient.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Intention de créer un patient avec ses identifiants saisis (valeurs brutes, validées par le référentiel du tenant). */
public record CreerPatientCommande(LocataireId locataire, String nom, String prenom, LocalDate dateNaissance,
                                   List<Identifiant> identifiants) {

    public CreerPatientCommande {
        identifiants = List.copyOf(identifiants);
    }

    /** Identifiant saisi : code du type, installation émettrice éventuelle, valeur. */
    public record Identifiant(String codeType, Optional<UUID> installation, String valeur) {

        @Override
        public String toString() {
            return "Identifiant[codeType=" + codeType + ", valeur=***]";
        }
    }
}
