package ca.vinaitsolution.pci.transmission.application.requete.gestionnaire;

import ca.vinaitsolution.pci.transmission.application.requete.LireDesignationRequete;
import ca.vinaitsolution.pci.transmission.application.vue.DesignationVue;
import ca.vinaitsolution.pci.transmission.domaine.entite.Designation;
import ca.vinaitsolution.pci.transmission.domaine.port.DesignationRepository;

import java.util.Optional;
import java.util.UUID;

/** Déclencheur désigné par le tenant (ST-07 a, règle 1). */
public class LireDesignationGestionnaire {

    private final DesignationRepository designations;

    public LireDesignationGestionnaire(DesignationRepository designations) {
        this.designations = designations;
    }

    public Optional<DesignationVue> traiter(LireDesignationRequete requete) {
        Designation designation = designations.charger(requete.locataire());
        return Optional.of(new DesignationVue(designation.etatDeclencheur().map(UUID::toString),
                designation.programmes().stream().map(UUID::toString).sorted().toList(), designation.portagesVersAdmission(),
                designation.declarationsManuelles()));
    }
}
