package ca.vinaitsolution.pci.transmission.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Déclencheurs désignés par le tenant (ST-07 a, règle 1 ; ST-28) : état de décision et programmes déclarables vers SI-SPIN, et renvoi
 * du statut de porteur au système d'admission ; rien par défaut. Les déclarations SI-SPIN se saisissent à la main si l'interface n'est
 * pas en service (ST-76, réponses E-115 et E-117).
 */
public record Designation(LocataireId locataire, Optional<UUID> etatDeclencheur, Set<UUID> programmes, boolean portagesVersAdmission,
                          boolean declarationsManuelles) {

    public Designation {
        Objects.requireNonNull(locataire, "locataire");
        Objects.requireNonNull(etatDeclencheur, "etatDeclencheur");
        programmes = Set.copyOf(programmes);
    }

    public static Designation aucune(LocataireId locataire) {
        return new Designation(locataire, Optional.empty(), Set.of(), false, false);
    }

    /** Vrai si une décision vers cet état, sur un cas de ce programme, est à transmettre. */
    public boolean declenche(UUID etat, UUID programme) {
        return etatDeclencheur.filter(etat::equals).isPresent() && programmes.contains(programme);
    }

    /** Vrai si une transmission vers cette destination est à saisir à la main plutôt qu'à envoyer (ST-76) : SI-SPIN seulement. */
    public boolean aSaisirALaMain(DestinationTransmission destination) {
        return declarationsManuelles && destination == DestinationTransmission.SI_SPIN;
    }
}
