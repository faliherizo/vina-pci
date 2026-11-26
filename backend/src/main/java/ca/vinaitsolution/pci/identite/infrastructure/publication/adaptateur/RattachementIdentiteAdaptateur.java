package ca.vinaitsolution.pci.identite.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.application.port.RattachementIdentite;
import ca.vinaitsolution.pci.commun.application.vue.IdentiteExterneVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.application.requete.ResoudreRattachementRequete;
import ca.vinaitsolution.pci.identite.application.requete.gestionnaire.ResoudreRattachementGestionnaire;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Rattachement publié à la chaîne de sécurité commune (ADR 0036). */
@Component
public class RattachementIdentiteAdaptateur implements RattachementIdentite {

    private final ResoudreRattachementGestionnaire resolution;

    public RattachementIdentiteAdaptateur(ResoudreRattachementGestionnaire resolution) {
        this.resolution = resolution;
    }

    @Override
    public Optional<String> sujet(LocataireId locataire, IdentiteExterneVue identite) {
        return resolution.traiter(new ResoudreRattachementRequete(locataire, identite));
    }
}
