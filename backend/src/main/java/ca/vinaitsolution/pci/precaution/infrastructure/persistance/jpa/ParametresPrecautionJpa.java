package ca.vinaitsolution.pci.precaution.infrastructure.persistance.jpa;

import ca.vinaitsolution.pci.precaution.domaine.entite.ParametresPrecaution;
import ca.vinaitsolution.pci.precaution.domaine.valeur.CatalogueRef;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

/** Entité JPA de {@code precaution.parametres} : une ligne par tenant, clé = tenant. */
@Entity
@Table(schema = "precaution", name = "parametres")
public class ParametresPrecautionJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Column(name = "catalogue_types_id")
    private UUID catalogueTypesId;

    @Column(name = "catalogue_motifs_id")
    private UUID catalogueMotifsId;

    @Column(name = "catalogue_motifs_levee_id")
    private UUID catalogueMotifsLeveeId;

    protected ParametresPrecautionJpa() {
    }

    public ParametresPrecautionJpa(ParametresPrecaution parametres) {
        ParametresPrecaution.Designation designation = parametres.designation();
        this.locataireId = parametres.locataire().valeur();
        this.catalogueTypesId = designation.types().map(CatalogueRef::valeur).orElse(null);
        this.catalogueMotifsId = designation.motifs().map(CatalogueRef::valeur).orElse(null);
        this.catalogueMotifsLeveeId = designation.motifsLevee().map(CatalogueRef::valeur).orElse(null);
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID catalogueTypesId() {
        return catalogueTypesId;
    }

    public UUID catalogueMotifsId() {
        return catalogueMotifsId;
    }

    public UUID catalogueMotifsLeveeId() {
        return catalogueMotifsLeveeId;
    }
}
