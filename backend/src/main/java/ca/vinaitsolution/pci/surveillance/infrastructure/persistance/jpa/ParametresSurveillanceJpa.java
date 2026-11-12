package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.surveillance.domaine.entite.ParametresSurveillance;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CatalogueRef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** Entité JPA de {@code surveillance.parametres} : une ligne par tenant, clé = tenant. */
@Entity
@Table(schema = "surveillance", name = "parametres")
public class ParametresSurveillanceJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Column(name = "catalogue_programmes_id")
    private UUID catalogueProgrammesId;

    protected ParametresSurveillanceJpa() {
    }

    public ParametresSurveillanceJpa(ParametresSurveillance parametres) {
        this.locataireId = parametres.locataire().valeur();
        this.catalogueProgrammesId = parametres.programmes().map(CatalogueRef::valeur).orElse(null);
    }

    public UUID catalogueProgrammesId() {
        return catalogueProgrammesId;
    }
}
