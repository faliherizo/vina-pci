package ca.vinaitsolution.pci.evenement.domaine.valeur;

import java.util.Objects;
import java.util.UUID;

/** Formulaire et version publiée avec lesquels un événement est saisi (MT-CA-5 : l'événement reste explicable par sa version). */
public record FormulaireRef(UUID id, int version) {

    public FormulaireRef {
        Objects.requireNonNull(id, "id");
        if (version < 1) {
            throw new IllegalArgumentException("version invalide");
        }
    }
}
