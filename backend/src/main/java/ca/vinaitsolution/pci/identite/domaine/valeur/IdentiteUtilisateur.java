package ca.vinaitsolution.pci.identite.domaine.valeur;

import java.util.Objects;

public record IdentiteUtilisateur(SujetUtilisateur sujet, NomAffiche nom) {

    public IdentiteUtilisateur {
        Objects.requireNonNull(sujet, "sujet");
        Objects.requireNonNull(nom, "nom");
    }
}
