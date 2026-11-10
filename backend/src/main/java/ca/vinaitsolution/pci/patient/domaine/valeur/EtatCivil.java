package ca.vinaitsolution.pci.patient.domaine.valeur;

import java.util.Objects;

/** Données d'identité fixes nécessaires au rapprochement ; les autres sont des champs configurables (MCD §0.4). */
public record EtatCivil(NomPatient nom, DateNaissance dateNaissance) {

    public EtatCivil {
        Objects.requireNonNull(nom, "nom");
        Objects.requireNonNull(dateNaissance, "dateNaissance");
    }
}
