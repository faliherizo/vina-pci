package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.util.Objects;

/** Élément d'un lot (ST-10, ST-29) : un message HL7 à rejouer, ou une ligne de CSV rejetée avant la réception, repérée par {@code ligne-N}. */
public sealed interface LigneLot permits LigneLot.Convertie, LigneLot.Refusee {

    /** Message ADT produit par la ligne. */
    record Convertie(MessageLot message) implements LigneLot {

        public Convertie {
            Objects.requireNonNull(message, "message");
        }
    }

    /** Ligne rejetée avant la réception : repère et motif stable. */
    record Refusee(String controle, String motif) implements LigneLot {

        public Refusee {
            Objects.requireNonNull(controle, "controle");
            Objects.requireNonNull(motif, "motif");
        }
    }
}
