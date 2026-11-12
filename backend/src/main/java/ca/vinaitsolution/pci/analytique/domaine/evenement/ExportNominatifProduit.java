package ca.vinaitsolution.pci.analytique.domaine.evenement;

import ca.vinaitsolution.pci.commun.domaine.evenement.EvenementDomaine;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Un export nominatif va être remis (ST-08, CA-3) : publié avant toute divulgation, écouté de façon synchrone par le journal de
 * consultation ; types neutres seulement (aucun nom, aucun contenu exporté).
 */
public record ExportNominatifProduit(LocataireId locataire, String acteur, UUID export, List<UUID> patients, String motif)
        implements EvenementDomaine {

    public ExportNominatifProduit {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(acteur, "acteur");
        Objects.requireNonNull(export, "export");
        Objects.requireNonNull(motif, "motif");
        patients = List.copyOf(patients);
    }
}
