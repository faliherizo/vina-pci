package ca.vinaitsolution.pci.surveillance.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.laboratoire.application.vue.ResultatHistoriqueVue;

/** Résultat à évaluer (reçu à l'instant, ST-01 bis), en types neutres. */
public record EvaluerResultatCommande(LocataireId locataire, ResultatHistoriqueVue resultat) {
}
