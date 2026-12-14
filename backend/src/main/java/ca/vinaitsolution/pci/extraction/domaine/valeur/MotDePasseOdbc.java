package ca.vinaitsolution.pci.extraction.domaine.valeur;

import java.util.Objects;

/** Mot de passe d'un compte ODBC, généré par la plateforme et montré une seule fois (ST-74) ; jamais dans un journal. */
public record MotDePasseOdbc(String valeur) {

    public MotDePasseOdbc {
        Objects.requireNonNull(valeur, "valeur");
    }

    @Override
    public String toString() {
        return "MotDePasseOdbc[***]";
    }
}
