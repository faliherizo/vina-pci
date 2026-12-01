package ca.vinaitsolution.pci.integration.application.commande;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.integration.application.vue.SaisieCsvVue;

import java.util.Optional;

/**
 * Lot de migration rejoué par le connecteur de ce code : messages HL7 (ST-10) ou, description fournie, CSV d'admissions converti
 * (ST-29). Le contenu n'est jamais journalisé ni conservé.
 */
public record ChargerLotMigrationCommande(LocataireId locataire, String codeConnecteur, String contenu, Optional<SaisieCsvVue> csv) {

    @Override
    public String toString() {
        return "ChargerLotMigrationCommande[codeConnecteur=" + codeConnecteur + ", csv=" + csv.isPresent() + ", contenu=***]";
    }
}
