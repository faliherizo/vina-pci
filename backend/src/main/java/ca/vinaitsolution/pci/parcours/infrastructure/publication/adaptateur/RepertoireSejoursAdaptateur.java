package ca.vinaitsolution.pci.parcours.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.parcours.infrastructure.persistance.depot.SejourDepot;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/** Implémente le port publié dans la portée du tenant (Spring Data JPA, ADR 0009). */
@Component
public class RepertoireSejoursAdaptateur implements RepertoireSejours {

    private final SejourDepot depot;
    private final PorteeLocataire portee;

    public RepertoireSejoursAdaptateur(SejourDepot depot, PorteeLocataire portee) {
        this.depot = depot;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SejourRefVue> parNumero(LocataireId locataire, String installationId, String numeroVisite) {
        portee.appliquer(locataire);
        return depot.findByLocataireIdAndInstallationIdAndNumeroVisite(locataire.valeur(), UUID.fromString(installationId),
                numeroVisite).map(sejour -> new SejourRefVue(sejour.id(), sejour.patientId()));
    }
}
