package ca.vinaitsolution.pci.referentiel.application.requete;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.Optional;

/** Traduction d'un code source ; sans date, au jour de l'horloge. */
public record ResoudreCodeRequete(LocataireId locataire, String systemeSource, String catalogue, String codeSource,
                                  Optional<LocalDate> date) {
}
