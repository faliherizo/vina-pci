package ca.vinaitsolution.pci.analytique.application.commande;

import ca.vinaitsolution.pci.analytique.application.vue.DemandeExportCasVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

public record ExporterCasCommande(LocataireId locataire, DemandeExportCasVue demande, Acteur auteur) {
}
