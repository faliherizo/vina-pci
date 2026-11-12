package ca.vinaitsolution.pci.analytique.application.vue;

import ca.vinaitsolution.pci.analytique.domaine.valeur.FormatFichier;

import java.util.Arrays;
import java.util.Objects;

/** Fichier produit : nom (sans renseignement personnel), format et contenu. */
public record FichierExportVue(String nom, FormatFichier format, byte[] contenu) {

    public FichierExportVue {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(format, "format");
        contenu = contenu.clone();
    }

    @Override
    public byte[] contenu() {
        return contenu.clone();
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof FichierExportVue fichier && nom.equals(fichier.nom) && format == fichier.format
                && Arrays.equals(contenu, fichier.contenu);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, format, Arrays.hashCode(contenu));
    }

    @Override
    public String toString() {
        return "FichierExportVue[" + nom + ", " + format + ", " + contenu.length + " octets]";
    }
}
