package ca.vinaitsolution.pci.alerte.application.commande;

import ca.vinaitsolution.pci.alerte.application.vue.SaisiePortageVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

import java.util.List;
import java.util.UUID;

/** Contacts choisis mis sous suivi : un portage par patient avec l'agent et le début saisis (ST-17, règle 3). */
public record MettreContactsSousSuiviCommande(LocataireId locataire, List<UUID> patients, SaisiePortageVue saisie, Acteur auteur) {

    public MettreContactsSousSuiviCommande {
        patients = patients == null ? List.of() : List.copyOf(patients);
    }
}
