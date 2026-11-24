package ca.vinaitsolution.pci.evenement.application.requete;

import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.time.LocalDate;
import java.util.UUID;

/** Rapport des événements demandé (ST-19) : formulaire, champ, installation, période et page, tels que saisis. */
public record RapporterEvenementsRequete(LocataireId locataire, UUID formulaire, String champ, UUID installation, LocalDate debut, LocalDate fin,
                                         Pagination pagination) {
}
