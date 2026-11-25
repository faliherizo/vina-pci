package ca.vinaitsolution.pci.evenement.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Formulaire d'événement du tenant, toutes versions confondues (désignation d'une alerte, ST-23). */
public record FormulaireId(UUID valeur) {

    public FormulaireId {
        Objects.requireNonNull(valeur, "valeur");
    }
}
