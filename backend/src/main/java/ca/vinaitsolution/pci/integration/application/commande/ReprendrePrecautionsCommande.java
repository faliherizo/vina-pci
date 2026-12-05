package ca.vinaitsolution.pci.integration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.SaisieRepriseVue;

/** Reprise des précautions additionnelles du système maison par le pilote (ST-48). Le contenu n'est jamais journalisé ni conservé. */
public record ReprendrePrecautionsCommande(LocataireId locataire, String contenu, SaisieRepriseVue saisie, Acteur auteur) {

    @Override
    public String toString() {
        return "ReprendrePrecautionsCommande[description=" + saisie.description().isPresent() + ", contenu=***]";
    }
}
