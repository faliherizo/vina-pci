package ca.vinaitsolution.pci.soutien.domaine.valeur;

import java.util.Objects;

/** Ce que la personne a signalé : titre, description, page en cours, présence d'une capture. */
public record ContenuBillet(TitreBillet titre, DescriptionBillet description, CheminEcran ecran, boolean aCapture) {

    public ContenuBillet {
        Objects.requireNonNull(titre, "titre");
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(ecran, "ecran");
    }
}
