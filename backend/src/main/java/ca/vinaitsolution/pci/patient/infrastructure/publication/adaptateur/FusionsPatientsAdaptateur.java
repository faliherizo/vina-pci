package ca.vinaitsolution.pci.patient.infrastructure.publication.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.patient.application.commande.FusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.application.commande.gestionnaire.FusionnerPatientsGestionnaire;
import ca.vinaitsolution.pci.patient.application.port.FusionsPatients;
import ca.vinaitsolution.pci.patient.domaine.valeur.OrigineFusion;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;
import org.springframework.stereotype.Component;

import java.util.UUID;

/** Implémente le port publié des fusions en déléguant au cas d'utilisation du module (ST-38). */
@Component
public class FusionsPatientsAdaptateur implements FusionsPatients {

    private final FusionnerPatientsGestionnaire fusion;

    public FusionsPatientsAdaptateur(FusionnerPatientsGestionnaire fusion) {
        this.fusion = fusion;
    }

    @Override
    public boolean fusionner(LocataireId locataire, String survivant, String absorbe, String origine) {
        return fusion.traiter(new FusionnerPatientsCommande(locataire, new PatientId(UUID.fromString(survivant)),
                new PatientId(UUID.fromString(absorbe)), new OrigineFusion(origine))).isPresent();
    }
}
