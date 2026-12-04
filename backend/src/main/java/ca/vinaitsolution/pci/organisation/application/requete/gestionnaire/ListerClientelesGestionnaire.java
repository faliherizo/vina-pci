package ca.vinaitsolution.pci.organisation.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.application.requete.ListerClientelesRequete;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;

import java.util.List;

/** Clientèles du tenant (catalogue qu'il a désigné, ST-36 b), historique compris ; aucune si rien n'est désigné. */
public class ListerClientelesGestionnaire {

    private final Clienteles clienteles;

    public ListerClientelesGestionnaire(Clienteles clienteles) {
        this.clienteles = clienteles;
    }

    @ReferentielBorne
    public List<ClienteleVue> traiter(ListerClientelesRequete requete) {
        return clienteles.clienteles(requete.locataire());
    }
}
