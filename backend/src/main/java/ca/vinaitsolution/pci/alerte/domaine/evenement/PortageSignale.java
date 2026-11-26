package ca.vinaitsolution.pci.alerte.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Un portage vient de commencer ou de finir (ST-28, A.4.3) : types neutres seulement (identifiants internes, date, mouvement). Le
 * patient n'y figure que par son identifiant ; ses données sont lues par le destinataire au moment de l'envoi.
 */
public record PortageSignale(LocataireId locataire, UUID portage, UUID patient, UUID agent, Mouvement mouvement, LocalDate date,
                             Instant survenuLe) implements EvenementDomaine {

    /** Début (déclaration) ou fin (levée) du portage. */
    public enum Mouvement {
        DEBUT,
        FIN
    }

    public PortageSignale {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(portage, "portage");
        Objects.requireNonNull(patient, "patient");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(mouvement, "mouvement");
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(survenuLe, "survenuLe");
    }
}
