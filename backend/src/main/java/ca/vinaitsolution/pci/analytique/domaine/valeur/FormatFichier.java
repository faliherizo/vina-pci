package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/** Formats d'export (règle 3, EF-009) : stratégies du code, chacune produite par son adaptateur. */
public enum FormatFichier {
    CSV,
    XLSX,
    DOCX,
    PPTX;

    public static Optional<FormatFichier> parNom(String nom) {
        return Arrays.stream(values()).filter(format -> format.name().equalsIgnoreCase(nom)).findFirst();
    }
}
