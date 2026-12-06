package ca.vinaitsolution.pci.integration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;

/** Reprise des éclosions du système maison par le pilote (ST-50). Le contenu n'est jamais journalisé ni conservé. */
public record ReprendreFichierEclosionsCommande(LocataireId locataire, String contenu, SaisieRepriseVue saisie, Acteur auteur) {

    @Override
    public String toString() {
        return "ReprendreFichierEclosionsCommande[description=" + saisie.description().isPresent() + ", contenu=***]";
    }
}
