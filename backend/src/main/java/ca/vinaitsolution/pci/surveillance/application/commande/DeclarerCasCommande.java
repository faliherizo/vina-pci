package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.surveillance.application.vue.SaisieCasVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.Optional;
import java.util.UUID;

public record DeclarerCasCommande(LocataireId locataire, Optional<UUID> patient, SaisieCasVue saisie, Acteur auteur) {
}
