package ca.vinaitsolution.pci.analytique.doublure;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;
import ca.vinaitsolution.pci.organisation.doublure.ClientelesContrat;

import java.util.List;

/** Le contrat des clientèles exécuté contre la doublure de l'analytique (ST-36 b, LSP). */
class ClientelesFixesTest implements ClientelesContrat {

    private final ClientelesFixes fixes = new ClientelesFixes();

    @Override
    public Clienteles clienteles() {
        return fixes;
    }

    @Override
    public void designer(LocataireId locataire, List<ClienteleVue> valeurs) {
        valeurs.forEach(valeur -> fixes.clientele(locataire, valeur));
    }
}
