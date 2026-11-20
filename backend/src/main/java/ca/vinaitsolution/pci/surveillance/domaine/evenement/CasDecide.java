package ca.vinaitsolution.pci.surveillance.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Un cas vient d'être décidé (ST-07 a) : publié dans la transaction de la décision. Types neutres seulement : le patient n'y figure que
 * par son identifiant interne (ST-07 c), ses données étant lues par le destinataire au moment de l'envoi (minimisation, règle 4).
 */
public record CasDecide(LocataireId locataire, UUID cas, UUID patient, Constat constat, UUID etat, Instant decideLe)
        implements EvenementDomaine {

    /** Programme, installation (absente hors séjour) et date de début du cas. */
    public record Constat(UUID programme, Optional<UUID> installation, LocalDate debut) {

        public Constat {
            Objects.requireNonNull(programme, "programme");
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(debut, "debut");
        }
    }

    public CasDecide {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(cas, "cas");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(constat, "constat");
        Objects.requireNonNull(etat, "etat");
        Objects.requireNonNull(decideLe, "decideLe");
    }
}
