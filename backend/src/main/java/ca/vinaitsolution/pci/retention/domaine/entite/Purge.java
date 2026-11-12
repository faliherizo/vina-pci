package ca.vinaitsolution.pci.retention.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.retention.domaine.valeur.CategorieRetention;
import ca.vinaitsolution.pci.retention.domaine.valeur.PurgeId;

import java.time.Instant;
import java.util.Objects;

/** Purge consignée (MT-08 b, règle 3) : catégorie, date limite appliquée, nombre de lignes détruites (au moins une), moment. */
public record Purge(PurgeId id, LocataireId locataire, CategorieRetention categorie, Instant avant, int detruites, Instant executeeLe) {

    public Purge {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(categorie, "categorie");
        Objects.requireNonNull(avant, "avant");
        Objects.requireNonNull(executeeLe, "executeeLe");
        if (detruites < 1) {
            throw new IllegalArgumentException("une purge consignée détruit au moins une ligne");
        }
    }
}
