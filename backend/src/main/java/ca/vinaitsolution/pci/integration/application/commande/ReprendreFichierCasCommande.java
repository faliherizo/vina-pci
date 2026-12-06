package ca.vinaitsolution.pci.integration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;

/** Reprise des cas de surveillance du système maison par le pilote (ST-49). Le contenu n'est jamais journalisé ni conservé. */
public record ReprendreFichierCasCommande(LocataireId locataire, String contenu, SaisieRepriseVue saisie, Acteur auteur) {

    @Override
    public String toString() {
        return "ReprendreFichierCasCommande[description=" + saisie.description().isPresent() + ", contenu=***]";
    }
}
