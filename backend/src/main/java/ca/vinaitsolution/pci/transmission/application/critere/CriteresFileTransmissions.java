package ca.vinaitsolution.pci.transmission.application.critere;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;

import java.util.Arrays;
import java.util.Optional;

/** Filtres de la file des transmissions (ST-76) : statut et destination, chacun facultatif. */
public record CriteresFileTransmissions(Optional<StatutTransmission> statut, Optional<DestinationTransmission> destination) {

    static final String STATUT_INVALIDE = "transmission.statut-invalide";
    static final String DESTINATION_INVALIDE = "transmission.destination-invalide";

    /** Filtres reçus en texte ; vide ou absent = sans filtre, valeur inconnue refusée sur son champ. */
    public static CriteresFileTransmissions depuis(Optional<String> statut, Optional<String> destination) {
        return new CriteresFileTransmissions(texte(statut).map(CriteresFileTransmissions::statut),
                texte(destination).map(CriteresFileTransmissions::destination));
    }

    /**
     * Mêmes filtres, limités à une seule destination (refus par défaut, ST-76) ; vide si la destination demandée en est une autre :
     * rien n'est alors à lire.
     */
    public Optional<CriteresFileTransmissions> limitesA(DestinationTransmission permise) {
        if (destination.filter(demandee -> demandee != permise).isPresent()) {
            return Optional.empty();
        }
        return Optional.of(new CriteresFileTransmissions(statut, Optional.of(permise)));
    }

    private static Optional<String> texte(Optional<String> demande) {
        return demande.map(String::strip).filter(valeur -> !valeur.isEmpty());
    }

    private static StatutTransmission statut(String valeur) {
        return Arrays.stream(StatutTransmission.values()).filter(statut -> statut.name().equals(valeur)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("statut", STATUT_INVALIDE));
    }

    private static DestinationTransmission destination(String valeur) {
        return Arrays.stream(DestinationTransmission.values()).filter(destination -> destination.name().equals(valeur)).findFirst()
                .orElseThrow(() -> ValidationEchouee.surLeChamp("destination", DESTINATION_INVALIDE));
    }
}
