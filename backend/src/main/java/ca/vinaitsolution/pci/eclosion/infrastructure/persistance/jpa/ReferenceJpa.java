package ca.vinaitsolution.pci.eclosion.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.UUID;

/** Ligne d'une collection d'éclosion (lieu ou mesure) : le tenant y figure pour la RLS et la clé primaire. */
@Embeddable
public class ReferenceJpa {

    @Column(name = "locataire_id", nullable = false)
    private UUID locataireId;

    @Column(name = "valeur", nullable = false)
    private UUID valeur;

    protected ReferenceJpa() {
    }

    public ReferenceJpa(UUID locataireId, UUID valeur) {
        this.locataireId = locataireId;
        this.valeur = valeur;
    }

    public UUID valeur() {
        return valeur;
    }

    @Override
    public boolean equals(Object autre) {
        return autre instanceof ReferenceJpa reference && locataireId.equals(reference.locataireId) && valeur.equals(reference.valeur);
    }

    @Override
    public int hashCode() {
        return Objects.hash(locataireId, valeur);
    }
}
