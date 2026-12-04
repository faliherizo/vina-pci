package ca.vinaitsolution.pci.patient.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.application.port.Horloge;
import ca.vinaitsolution.pci.patient.application.commande.DefusionnerPatientsCommande;
import ca.vinaitsolution.pci.patient.domaine.entite.FusionPatients;
import ca.vinaitsolution.pci.patient.domaine.exception.FusionIntrouvable;
import ca.vinaitsolution.pci.patient.domaine.port.FusionRepository;
import ca.vinaitsolution.pci.patient.domaine.valeur.PatientId;

/** Défusion par le pilote (ST-38) : la fusion doit concerner le patient de la fiche, sinon elle est introuvable (404). */
public class DefusionnerPatientsGestionnaire {

    private final FusionRepository fusions;
    private final Horloge horloge;

    public DefusionnerPatientsGestionnaire(FusionRepository fusions, Horloge horloge) {
        this.fusions = fusions;
        this.horloge = horloge;
    }

    public void traiter(DefusionnerPatientsCommande commande) {
        PatientId patient = commande.cible().patient();
        FusionPatients fusion = fusions.trouver(commande.locataire(), commande.cible().fusion())
                .filter(trouvee -> trouvee.parties().survivant().equals(patient) || trouvee.parties().absorbe().equals(patient))
                .orElseThrow(FusionIntrouvable::new);
        fusion.defaire(new FusionPatients.Defusion(commande.acteur(), horloge.maintenant(), commande.motif()));
        fusions.enregistrer(fusion);
    }
}
