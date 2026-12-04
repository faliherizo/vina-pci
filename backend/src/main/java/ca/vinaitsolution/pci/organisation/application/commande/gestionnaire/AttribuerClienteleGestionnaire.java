package ca.vinaitsolution.pci.organisation.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ModificationConfiguration;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.organisation.application.commande.AttribuerClienteleCommande;
import ca.vinaitsolution.pci.organisation.application.port.Clienteles;
import ca.vinaitsolution.pci.organisation.domaine.entite.Unite;
import ca.vinaitsolution.pci.organisation.domaine.exception.UniteIntrouvable;
import ca.vinaitsolution.pci.organisation.domaine.port.UniteRepository;
import ca.vinaitsolution.pci.organisation.domaine.valeur.ClienteleId;
import ca.vinaitsolution.pci.organisation.domaine.valeur.PermissionOrganisation;

/**
 * Range une unité dans une clientèle en vigueur du catalogue désigné (ST-36 b, C-68) ou lui retire sa clientèle ; une unité inconnue,
 * d'un autre tenant ou d'une installation hors de la portée d'administration répond 404.
 */
public class AttribuerClienteleGestionnaire {

    static final String CLIENTELE_INCONNUE = "organisation.unite.clientele-inconnue";

    private final UniteRepository unites;
    private final Clienteles clienteles;
    private final PorteeUtilisateur portee;

    public AttribuerClienteleGestionnaire(UniteRepository unites, Clienteles clienteles, PorteeUtilisateur portee) {
        this.unites = unites;
        this.clienteles = clienteles;
        this.portee = portee;
    }

    @ModificationConfiguration(domaine = "organisation.unite.clientele")
    public void traiter(AttribuerClienteleCommande commande) {
        Unite unite = unites.charger(commande.locataire(), commande.installation(), commande.unite())
                .filter(trouvee -> portee.autorise(PermissionOrganisation.ADMINISTRER.code(), trouvee.installation().valeur().toString()))
                .orElseThrow(UniteIntrouvable::new);
        boolean estInconnue = commande.clientele().filter(id -> clienteles.clienteles(commande.locataire()).stream()
                .noneMatch(clientele -> clientele.id().equals(id) && clientele.estEnVigueur())).isPresent();
        if (estInconnue) {
            throw ValidationEchouee.surLeChamp("clienteleId", CLIENTELE_INCONNUE);
        }
        unites.mettreAJour(unite.attribuerClientele(commande.clientele().map(ClienteleId::new)));
    }
}
