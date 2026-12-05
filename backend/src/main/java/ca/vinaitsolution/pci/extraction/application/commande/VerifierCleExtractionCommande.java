package ca.vinaitsolution.pci.extraction.application.commande;

import java.util.Objects;

/** Clé présentée par Excel ou Power BI ; jamais écrite dans une trace. */
public record VerifierCleExtractionCommande(String cle) {

    public VerifierCleExtractionCommande {
        Objects.requireNonNull(cle, "cle");
    }

    @Override
    public String toString() {
        return "VerifierCleExtractionCommande[***]";
    }
}
